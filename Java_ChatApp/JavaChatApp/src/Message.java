import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Message.java
 * Represents a single chat message with all metadata.
 * Implements Serializable so it can be sent over sockets and saved to files.
 */
public class Message implements Serializable {

    // Required for Serializable — keeps version compatibility
    private static final long serialVersionUID = 1L;

    // --- Message Types ---
    public static final String TYPE_CHAT = "CHAT"; // Normal chat message
    public static final String TYPE_PRIVATE = "PRIVATE"; // Private/DM message
    public static final String TYPE_SYSTEM = "SYSTEM"; // Server system message
    public static final String TYPE_TYPING = "TYPING"; // Typing indicator
    public static final String TYPE_STOP_TYPE = "STOP_TYPE"; // Stopped typing
    public static final String TYPE_USER_LIST = "USER_LIST"; // Online user list
    public static final String TYPE_LOGIN = "LOGIN"; // User logged in
    public static final String TYPE_LOGOUT = "LOGOUT"; // User logged out
    public static final String TYPE_EDIT = "EDIT"; // Edit a message
    public static final String TYPE_DELETE = "DELETE"; // Delete a message
    public static final String TYPE_HISTORY = "HISTORY"; // Chat history
    public static final String TYPE_CONTACTS = "CONTACTS"; // Contact list
    public static final String TYPE_DELIVERED = "DELIVERED"; // Delivery notification
    public static final String TYPE_SEEN = "SEEN"; // Read/seen notification

    // --- Fields ---
    private String id; // Unique message ID
    private String type; // One of the TYPE_ constants above
    private String sender; // Username who sent the message
    private String recipient; // For private messages: target username; for group: "GROUP"
    private String content; // The actual message text
    private String timestamp; // When the message was sent
    private boolean edited; // Was the message edited?
    private boolean deleted; // Was the message deleted?
    private boolean delivered; // Has the message been delivered to recipient?
    private boolean seen; // Has the recipient seen the message?

    // Formatter for timestamps
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("MMM dd, yyyy  hh:mm a");

    /**
     * Full constructor — used when creating a complete message.
     */
    public Message(String type, String sender, String recipient, String content) {
        this.id = generateId();
        this.type = type;
        this.sender = sender;
        this.recipient = recipient;
        this.content = content;
        this.timestamp = LocalDateTime.now().format(FORMATTER);
        this.edited = false;
        this.deleted = false;
        this.delivered = false;
        this.seen = false;
    }

    /**
     * Convenience constructor for simple system/broadcast messages.
     */
    public Message(String type, String content) {
        this(type, "SYSTEM", "ALL", content);
    }

    /**
     * Generates a simple unique ID using current time + random suffix.
     */
    private String generateId() {
        return System.currentTimeMillis() + "-" + (int) (Math.random() * 9999);
    }

    // ─── Getters ────────────────────────────────────────────────────────────

    public String getId() {
        return id;
    }

    public String getType() {
        return type;
    }

    public String getSender() {
        return sender;
    }

    public String getRecipient() {
        return recipient;
    }

    public String getContent() {
        return content;
    }

    public String getTimestamp() {
        return timestamp;
    }

    public boolean isEdited() {
        return edited;
    }

    public boolean isDeleted() {
        return deleted;
    }

    public boolean isDelivered() {
        return delivered;
    }

    public boolean isSeen() {
        return seen;
    }

    // ─── Setters ────────────────────────────────────────────────────────────

    public void setContent(String content) {
        this.content = content;
    }

    public void setEdited(boolean edited) {
        this.edited = edited;
    }

    public void setDeleted(boolean deleted) {
        this.deleted = deleted;
    }

    public void setId(String id) {
        this.id = id;
    }

    public void setDelivered(boolean d) {
        this.delivered = d;
    }

    public void setSeen(boolean s) {
        this.seen = s;
    }

    /**
     * Serializes message to a pipe-delimited string for file storage.
     * Format:
     * id|type|sender|recipient|content|timestamp|edited|deleted|delivered|seen
     */
    public String toFileString() {
        return String.join("|",
                id, type, sender, recipient,
                content.replace("|", "<<PIPE>>"), // escape pipes in content
                timestamp,
                String.valueOf(edited),
                String.valueOf(deleted),
                String.valueOf(delivered),
                String.valueOf(seen));
    }

    /**
     * Reconstructs a Message from a file string.
     */
    public static Message fromFileString(String line) {
        try {
            String[] parts = line.split("\\|", 10);
            if (parts.length < 10)
                return null;

            Message msg = new Message(parts[1], parts[2], parts[3],
                    parts[4].replace("<<PIPE>>", "|"));
            msg.setId(parts[0]);
            // timestamp and flags
            msg.timestamp = parts[5];
            msg.edited = Boolean.parseBoolean(parts[6]);
            msg.deleted = Boolean.parseBoolean(parts[7]);
            msg.delivered = Boolean.parseBoolean(parts[8]);
            msg.seen = Boolean.parseBoolean(parts[9]);
            return msg;
        } catch (Exception e) {
            return null; // skip malformed lines
        }
    }

    @Override
    public String toString() {
        return "[" + type + "] " + sender + " → " + recipient + ": " + content;
    }
}
