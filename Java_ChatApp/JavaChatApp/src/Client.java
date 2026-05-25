import java.io.*;
import java.net.*;
import java.util.function.Consumer;

/**
 * Client.java
 * Handles the network connection from a chat client to the server.
 * 
 * Responsibilities:
 * - Connect to the server via a TCP socket
 * - Send Message objects to the server
 * - Listen for incoming messages in a background thread
 * - Call a callback (listener) whenever a message arrives, so the GUI can
 * update
 */
public class Client {

    // ─── Configuration ───────────────────────────────────────────────────────
    private static final String HOST = "localhost"; // Change to server IP for LAN play
    private static final int PORT = 5000;

    // ─── Connection State ────────────────────────────────────────────────────
    private Socket socket;
    private ObjectOutputStream output;
    private ObjectInputStream input;
    private boolean connected = false;

    // Callback: called on the receiving thread whenever a message arrives
    private Consumer<Message> messageListener;

    // The logged-in username (set after successful login)
    private String username;

    // ─── Constructor ─────────────────────────────────────────────────────────

    /**
     * Creates a Client but does NOT connect yet.
     * 
     * @param listener A callback function that receives incoming messages.
     *                 Typically this updates the GUI.
     */
    public Client(Consumer<Message> listener) {
        this.messageListener = listener;
    }

    // ─── Connection ──────────────────────────────────────────────────────────

    /**
     * Connects to the server and starts the background listener thread.
     * 
     * @return true if the connection was successful
     */
    public boolean connect() {
        try {
            socket = new Socket(HOST, PORT);

            // ObjectOutputStream MUST come before ObjectInputStream (server mirrors this)
            output = new ObjectOutputStream(socket.getOutputStream());
            input = new ObjectInputStream(socket.getInputStream());

            connected = true;
            System.out.println("[Client] Connected to server at " + HOST + ":" + PORT);

            // Start a background thread to listen for incoming messages
            startListenerThread();
            return true;

        } catch (ConnectException e) {
            System.err.println("[Client] Cannot connect: Is the server running?");
            return false;
        } catch (IOException e) {
            System.err.println("[Client] Connection error: " + e.getMessage());
            return false;
        }
    }

    /**
     * Starts a daemon thread that continuously reads messages from the server.
     * A daemon thread is automatically killed when the JVM exits.
     */
    private void startListenerThread() {
        Thread listenerThread = new Thread(() -> {
            try {
                while (connected) {
                    // This blocks until a message arrives
                    Message msg = (Message) input.readObject();
                    if (msg != null && messageListener != null) {
                        // Deliver message to the GUI (listener handles UI updates)
                        messageListener.accept(msg);
                    }
                }
            } catch (EOFException | SocketException e) {
                // Server closed the connection
                System.out.println("[Client] Disconnected from server.");
                connected = false;
                // Notify GUI of disconnection
                if (messageListener != null) {
                    messageListener.accept(
                            new Message(Message.TYPE_SYSTEM, "Disconnected from server."));
                }
            } catch (ClassNotFoundException | IOException e) {
                if (connected) {
                    System.err.println("[Client] Listener error: " + e.getMessage());
                }
            }
        });
        listenerThread.setDaemon(true); // Dies with the app
        listenerThread.setName("MessageListener");
        listenerThread.start();
    }

    // ─── Sending Messages ────────────────────────────────────────────────────

    /**
     * Sends any Message object to the server.
     * Thread-safe: synchronized to prevent concurrent writes.
     */
    public synchronized void sendMessage(Message msg) {
        if (!connected || output == null) {
            System.err.println("[Client] Not connected. Cannot send message.");
            return;
        }
        try {
            output.writeObject(msg);
            output.flush();
            output.reset(); // Clears cache so server sees updated objects
        } catch (IOException e) {
            System.err.println("[Client] Failed to send message: " + e.getMessage());
        }
    }

    // ─── Convenience Send Methods ─────────────────────────────────────────────

    /** Sends a login or register request. */
    public void sendLoginRequest(String action, String username, String password) {
        // Format: "LOGIN:username:password" or "REGISTER:username:password"
        String content = action + ":" + username + ":" + password;
        sendMessage(new Message(Message.TYPE_LOGIN, "SYSTEM", "SERVER", content));
    }

    /** Sends a group chat message. */
    public void sendGroupMessage(String content) {
        sendMessage(new Message(Message.TYPE_CHAT, username, "GROUP", content));
    }

    /** Sends a private message to a specific user. */
    public void sendPrivateMessage(String recipient, String content) {
        sendMessage(new Message(Message.TYPE_PRIVATE, username, recipient, content));
    }

    /** Sends a typing indicator. */
    public void sendTypingIndicator(String recipient, boolean isTyping) {
        String type = isTyping ? Message.TYPE_TYPING : Message.TYPE_STOP_TYPE;
        sendMessage(new Message(type, username, recipient, ""));
    }

    /** Requests chat history for a private conversation. */
    public void requestHistory(String recipient) {
        sendMessage(new Message(Message.TYPE_HISTORY, username, recipient, ""));
    }

    /** Notifies server that the current user has seen messages in a chat. */
    public void sendSeen(String recipient) {
        sendMessage(new Message(Message.TYPE_SEEN, username, recipient, ""));
    }

    /** Sends an edit request for a message. */
    public void sendEditMessage(Message original, String newContent) {
        original.setContent(newContent);
        original.setEdited(true);
        Message editMsg = new Message(Message.TYPE_EDIT,
                original.getSender(), original.getRecipient(), original.getContent());
        editMsg.setId(original.getId());
        editMsg.setEdited(true);
        sendMessage(editMsg);
    }

    /** Sends a delete request for a message. */
    public void sendDeleteMessage(Message original) {
        original.setDeleted(true);
        original.setContent("[Message deleted]");
        Message delMsg = new Message(Message.TYPE_DELETE,
                original.getSender(), original.getRecipient(), "[Message deleted]");
        delMsg.setId(original.getId());
        delMsg.setDeleted(true);
        sendMessage(delMsg);
    }

    /** Sends a logout notification and closes the connection. */
    public void logout() {
        if (connected) {
            sendMessage(new Message(Message.TYPE_LOGOUT, username, "SERVER", ""));
            disconnect();
        }
    }

    // ─── Disconnect ──────────────────────────────────────────────────────────

    /** Closes the socket and cleans up. */
    public void disconnect() {
        connected = false;
        try {
            if (socket != null && !socket.isClosed()) {
                socket.close();
            }
        } catch (IOException e) {
            System.err.println("[Client] Error closing socket: " + e.getMessage());
        }
    }

    // ─── Getters / Setters ───────────────────────────────────────────────────

    public boolean isConnected() {
        return connected;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    /**
     * Updates the message listener (e.g., after login screen transitions to chat
     * screen).
     */
    public void setMessageListener(java.util.function.Consumer<Message> listener) {
        this.messageListener = listener;
    }
}
