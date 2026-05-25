import java.io.*;
import java.net.*;
import java.util.*;
import java.util.concurrent.*;

/**
 * Server.java
 * Simple multithreaded server handling private chats, history, delivery/read
 * status.
 */
public class Server {

    public static final int PORT = 5000;

    // username -> handler
    static final Map<String, ClientHandler> connectedClients = new ConcurrentHashMap<>();
    static final UserManager userManager = new UserManager();
    static final ChatStorage chatStorage = new ChatStorage();

    public static void main(String[] args) {
        System.out.println("RealChat Server starting on port " + PORT + "...");
        try (ServerSocket serverSocket = new ServerSocket(PORT)) {
            while (true) {
                Socket s = serverSocket.accept();
                ClientHandler h = new ClientHandler(s, userManager, chatStorage);
                new Thread(h).start();
            }
        } catch (IOException e) {
            System.err.println("Server error: " + e.getMessage());
        }
    }

    public static synchronized void broadcastUserList() {
        String userList = String.join(",", connectedClients.keySet());
        Message msg = new Message(Message.TYPE_USER_LIST, userList);
        for (ClientHandler ch : connectedClients.values())
            ch.sendMessage(msg);
    }

    public static synchronized void addClient(String username, ClientHandler handler) {
        connectedClients.put(username, handler);
        System.out.println("[Server] User online: " + username + " (" + connectedClients.size() + ")");
    }

    /** Sends the full registered contacts list to every connected client. */
    public static synchronized void broadcastContactsList() {
        Set<String> allUsers = userManager.getAllUsernames();
        for (ClientHandler client : connectedClients.values()) {
            StringBuilder contacts = new StringBuilder();
            for (String user : allUsers) {
                if (user.equals(client.getUsername()))
                    continue;
                if (contacts.length() > 0)
                    contacts.append(",");
                contacts.append(user);
            }
            client.sendMessage(new Message(Message.TYPE_CONTACTS, contacts.toString()));
        }
    }

    public static synchronized void removeClient(String username) {
        connectedClients.remove(username);
        System.out.println("[Server] User offline: " + username + " (" + connectedClients.size() + ")");
    }

    public static boolean isOnline(String username) {
        return connectedClients.containsKey(username);
    }

    public static UserManager getUserManager() {
        return userManager;
    }

    public static ChatStorage getChatStorage() {
        return chatStorage;
    }

    /**
     * Send a private message: persist, mark delivered if recipient online, forward
     * message.
     */
    public static synchronized void sendPrivate(Message msg) {
        String sender = msg.getSender();
        String recipient = msg.getRecipient();
        // persist initial state
        chatStorage.saveMessage(msg);
        String chatKey = chatStorage.getPrivateChatKey(sender, recipient);

        ClientHandler recipientHandler = connectedClients.get(recipient);
        if (recipientHandler != null) {
            msg.setDelivered(true);
            chatStorage.updateMessage(msg, chatKey);
            recipientHandler.sendMessage(msg);
        }
        ClientHandler senderHandler = connectedClients.get(sender);
        if (senderHandler != null)
            senderHandler.sendMessage(msg);
    }
}

// ClientHandler runs in its own thread per connection
class ClientHandler implements Runnable {
    private Socket socket;
    private ObjectOutputStream output;
    private ObjectInputStream input;
    private String username;
    private UserManager userManager;
    private ChatStorage chatStorage;

    public ClientHandler(Socket socket, UserManager userManager, ChatStorage chatStorage) {
        this.socket = socket;
        this.userManager = userManager;
        this.chatStorage = chatStorage;
    }

    public String getUsername() {
        return username;
    }

    @Override
    public void run() {
        try {
            output = new ObjectOutputStream(socket.getOutputStream());
            input = new ObjectInputStream(socket.getInputStream());

            Message m;
            while ((m = (Message) input.readObject()) != null) {
                handleMessage(m);
            }
        } catch (EOFException | SocketException e) {
            // disconnect
        } catch (Exception e) {
            System.err.println("[ClientHandler] " + e.getMessage());
        } finally {
            disconnect();
        }
    }

    private void handleMessage(Message msg) {
        System.out.println("[ClientHandler] Got: " + msg);
        try {
            switch (msg.getType()) {
                case Message.TYPE_LOGIN:
                    handleLogin(msg);
                    break;
                case Message.TYPE_PRIVATE:
                    Server.sendPrivate(msg);
                    break;
                case Message.TYPE_TYPING:
                case Message.TYPE_STOP_TYPE:
                    forwardTypingIndicator(msg);
                    break;
                case Message.TYPE_HISTORY:
                    // send private history to this client
                    List<Message> history = chatStorage.loadPrivateHistory(msg.getSender(), msg.getRecipient());
                    for (Message h : history)
                        sendMessage(h);
                    break;
                case Message.TYPE_SEEN:
                    handleSeenNotification(msg);
                    break;
                case Message.TYPE_EDIT:
                    handleEdit(msg);
                    break;
                case Message.TYPE_DELETE:
                    handleDelete(msg);
                    break;
                case Message.TYPE_LOGOUT:
                    disconnect();
                    break;
                default:
                    System.out.println("Unknown type: " + msg.getType());
            }
        } catch (Exception e) {
            System.err.println("[ClientHandler] handleMessage error: " + e.getMessage());
        }
    }

    private void handleLogin(Message msg) {
        String[] parts = msg.getContent().split(":", 3);
        if (parts.length < 3) {
            sendMessage(new Message(Message.TYPE_SYSTEM, "Invalid login format."));
            return;
        }
        String action = parts[0];
        String uname = parts[1].trim().toLowerCase();
        String password = parts[2].trim();

        if ("REGISTER".equals(action)) {
            if (userManager.register(uname, password)) {
                this.username = uname;
                Server.addClient(uname, this);
                sendMessage(new Message(Message.TYPE_SYSTEM, "REGISTERED:" + uname));
                sendContactsList();
                deliverPendingMessages(uname);
                Server.broadcastContactsList();
                Server.broadcastUserList();
            } else {
                sendMessage(new Message(Message.TYPE_SYSTEM, "REGISTER_FAIL:Username taken."));
            }

        } else if ("LOGIN".equals(action)) {
            if (userManager.login(uname, password)) {
                if (Server.isOnline(uname)) {
                    sendMessage(new Message(Message.TYPE_SYSTEM, "LOGIN_FAIL:Already logged in elsewhere."));
                    return;
                }
                this.username = uname;
                Server.addClient(uname, this);
                sendMessage(new Message(Message.TYPE_SYSTEM, "LOGIN_OK:" + uname));
                sendContactsList();
                deliverPendingMessages(uname);
                Server.broadcastUserList();
            } else {
                sendMessage(new Message(Message.TYPE_SYSTEM, "LOGIN_FAIL:Invalid username or password."));
            }
        } else {
            sendMessage(new Message(Message.TYPE_SYSTEM, "LOGIN_FAIL:Invalid action."));
        }
    }

    private void sendContactsList() {
        Set<String> all = Server.getUserManager().getAllUsernames();
        StringBuilder contacts = new StringBuilder();
        for (String u : all)
            if (!u.equals(this.username)) {
                if (contacts.length() > 0)
                    contacts.append(",");
                contacts.append(u);
            }
        sendMessage(new Message(Message.TYPE_CONTACTS, contacts.toString()));
    }

    private void deliverPendingMessages(String username) {
        for (String other : userManager.getAllUsernames()) {
            if (other.equals(username))
                continue;
            List<Message> history = chatStorage.loadPrivateHistory(username, other);
            for (Message m : history) {
                if (m.getRecipient().equals(username) && !m.isDelivered()) {
                    m.setDelivered(true);
                    String chatKey = chatStorage.getPrivateChatKey(m.getSender(), m.getRecipient());
                    chatStorage.updateMessage(m, chatKey);
                    // send to recipient (this handler) and notify sender if online
                    sendMessage(m);
                    ClientHandler sh = Server.connectedClients.get(m.getSender());
                    if (sh != null)
                        sh.sendMessage(m);
                }
            }
        }
    }

    private void handleSeenNotification(Message msg) {
        String viewer = msg.getSender();
        String partner = msg.getRecipient();
        List<Message> hist = chatStorage.loadPrivateHistory(viewer, partner);
        for (Message m : hist) {
            if (m.getRecipient().equals(viewer) && !m.isSeen()) {
                m.setSeen(true);
                String chatKey = chatStorage.getPrivateChatKey(m.getSender(), m.getRecipient());
                chatStorage.updateMessage(m, chatKey);
                // notify both
                ClientHandler v = Server.connectedClients.get(viewer);
                ClientHandler p = Server.connectedClients.get(m.getSender());
                if (v != null)
                    v.sendMessage(m);
                if (p != null)
                    p.sendMessage(m);
            }
        }
    }

    private void handleEdit(Message msg) {
        // Update storage for private chat
        String chatKey = chatStorage.getPrivateChatKey(msg.getSender(), msg.getRecipient());
        chatStorage.updateMessage(msg, chatKey);
        // notify both
        ClientHandler a = Server.connectedClients.get(msg.getSender());
        ClientHandler b = Server.connectedClients.get(msg.getRecipient());
        if (a != null)
            a.sendMessage(msg);
        if (b != null)
            b.sendMessage(msg);
    }

    private void handleDelete(Message msg) {
        String chatKey = chatStorage.getPrivateChatKey(msg.getSender(), msg.getRecipient());
        chatStorage.updateMessage(msg, chatKey);
        ClientHandler a = Server.connectedClients.get(msg.getSender());
        ClientHandler b = Server.connectedClients.get(msg.getRecipient());
        if (a != null)
            a.sendMessage(msg);
        if (b != null)
            b.sendMessage(msg);
    }

    private void forwardTypingIndicator(Message msg) {
        String recipient = msg.getRecipient();
        ClientHandler h = Server.connectedClients.get(recipient);
        if (h != null)
            h.sendMessage(msg);
    }

    public synchronized void sendMessage(Message msg) {
        try {
            output.writeObject(msg);
            output.flush();
            output.reset();
        } catch (IOException e) {
            System.err.println("[ClientHandler] sendMessage failed: " + e.getMessage());
        }
    }

    private void disconnect() {
        if (username != null) {
            Server.removeClient(username);
            Server.broadcastUserList();
            Server.connectedClients.values()
                    .forEach(ch -> ch.sendMessage(new Message(Message.TYPE_SYSTEM, username + " went offline.")));
            username = null;
        }
        try {
            socket.close();
        } catch (IOException ignored) {
        }
    }
}
