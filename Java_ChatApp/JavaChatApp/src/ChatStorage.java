import java.io.*;
import java.util.*;

/**
 * ChatStorage.java
 * Manages saving and loading of chat history.
 * 
 * Each chat room (group or private) gets its own file:
 * - Group chat: data/chats/group.txt
 * - Private chat: data/chats/alice_bob.txt (alphabetically sorted)
 */
public class ChatStorage {

    private static final String CHATS_DIR = "data/chats/";
    private static final String GROUP_FILE = CHATS_DIR + "group.txt";
    private static final int MAX_HISTORY = 200; // Max messages loaded per chat

    // ─── Constructor ────────────────────────────────────────────────────────

    public ChatStorage() {
        new File(CHATS_DIR).mkdirs();
    }

    // ─── Save ────────────────────────────────────────────────────────────────

    /**
     * Appends a single message to the appropriate chat file.
     * Only saves CHAT and PRIVATE message types.
     */
    public synchronized void saveMessage(Message msg) {
        if (msg == null)
            return;
        if (!msg.getType().equals(Message.TYPE_CHAT) &&
                !msg.getType().equals(Message.TYPE_PRIVATE))
            return;

        String filePath = getChatFilePath(msg);
        try (PrintWriter writer = new PrintWriter(new FileWriter(filePath, true))) {
            writer.println(msg.toFileString());
        } catch (IOException e) {
            System.err.println("[ChatStorage] Failed to save message: " + e.getMessage());
        }
    }

    /**
     * Updates a message in the file (for edit/delete operations).
     * Rewrites the entire file — acceptable for this scale.
     */
    public synchronized void updateMessage(Message updated, String chatKey) {
        String filePath = CHATS_DIR + chatKey + ".txt";
        List<Message> messages = loadMessagesFromFile(filePath);

        // Find and replace the message by ID
        for (int i = 0; i < messages.size(); i++) {
            if (messages.get(i).getId().equals(updated.getId())) {
                messages.set(i, updated);
                break;
            }
        }

        // Rewrite the file
        writeAllMessages(filePath, messages);
    }

    /**
     * Clears all messages for a given chat key.
     */
    public synchronized void clearChat(String chatKey) {
        String filePath = CHATS_DIR + chatKey + ".txt";
        try (PrintWriter writer = new PrintWriter(new FileWriter(filePath, false))) {
            // Just open and close to truncate
        } catch (IOException e) {
            System.err.println("[ChatStorage] Failed to clear chat: " + e.getMessage());
        }
    }

    // ─── Load ────────────────────────────────────────────────────────────────

    /**
     * Loads the most recent messages for the group chat.
     */
    public List<Message> loadGroupHistory() {
        return loadMessagesFromFile(GROUP_FILE);
    }

    /**
     * Loads the most recent private messages between two users.
     */
    public List<Message> loadPrivateHistory(String user1, String user2) {
        String filePath = getPrivateChatFilePath(user1, user2);
        return loadMessagesFromFile(filePath);
    }

    /**
     * Reads messages from a file, up to MAX_HISTORY messages.
     */
    private List<Message> loadMessagesFromFile(String filePath) {
        List<Message> messages = new ArrayList<>();
        File file = new File(filePath);
        if (!file.exists())
            return messages;

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty())
                    continue;
                Message msg = Message.fromFileString(line);
                if (msg != null)
                    messages.add(msg);
            }
        } catch (IOException e) {
            System.err.println("[ChatStorage] Failed to load messages: " + e.getMessage());
        }

        // Return only the last MAX_HISTORY messages
        if (messages.size() > MAX_HISTORY) {
            return messages.subList(messages.size() - MAX_HISTORY, messages.size());
        }
        return messages;
    }

    // ─── Helper Methods ──────────────────────────────────────────────────────

    /**
     * Returns the file path for a message based on its type.
     */
    private String getChatFilePath(Message msg) {
        if (msg.getType().equals(Message.TYPE_CHAT)) {
            return GROUP_FILE;
        } else {
            return getPrivateChatFilePath(msg.getSender(), msg.getRecipient());
        }
    }

    /**
     * Private chat files are named alphabetically to ensure
     * alice↔bob and bob↔alice use the same file.
     */
    public String getPrivateChatFilePath(String user1, String user2) {
        String[] names = { user1.toLowerCase(), user2.toLowerCase() };
        Arrays.sort(names); // alphabetical order
        return CHATS_DIR + names[0] + "_" + names[1] + ".txt";
    }

    /**
     * Returns the chat key (filename without extension) for a private chat.
     */
    public String getPrivateChatKey(String user1, String user2) {
        String[] names = { user1.toLowerCase(), user2.toLowerCase() };
        Arrays.sort(names);
        return names[0] + "_" + names[1];
    }

    /**
     * Rewrites all messages to a file (used for edit/delete).
     */
    private void writeAllMessages(String filePath, List<Message> messages) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(filePath, false))) {
            for (Message msg : messages) {
                writer.println(msg.toFileString());
            }
        } catch (IOException e) {
            System.err.println("[ChatStorage] Failed to write messages: " + e.getMessage());
        }
    }
}
