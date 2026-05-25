import java.io.*;
import java.nio.file.*;
import java.security.MessageDigest;
import java.util.*;

/**
 * UserManager.java
 * Handles user registration, login authentication, and profile data.
 * All user data is saved to the "data/users/" folder as text files.
 */
public class UserManager {

    // File where all user credentials are stored (one per line)
    private static final String USERS_FILE = "data/users/users.txt";

    // In-memory map: username → password hash
    private Map<String, String> users = new HashMap<>();

    // ─── Constructor ────────────────────────────────────────────────────────

    public UserManager() {
        ensureDirectoriesExist();
        loadUsers();
    }

    // ─── Directory / File Setup ─────────────────────────────────────────────

    /** Creates required directories if they don't exist. */
    private void ensureDirectoriesExist() {
        new File("data/users").mkdirs();
        new File("data/chats").mkdirs();
    }

    // ─── Load & Save ────────────────────────────────────────────────────────

    /**
     * Loads all users from the users file into memory.
     * Format per line: username:hashedPassword
     */
    private void loadUsers() {
        File file = new File(USERS_FILE);
        if (!file.exists()) return;

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) continue;
                String[] parts = line.split(":", 2);
                if (parts.length == 2) {
                    users.put(parts[0].trim(), parts[1].trim());
                }
            }
            System.out.println("[UserManager] Loaded " + users.size() + " users.");
        } catch (IOException e) {
            System.err.println("[UserManager] Error loading users: " + e.getMessage());
        }
    }

    /**
     * Saves all in-memory users to the file.
     * Overwrites the existing file completely.
     */
    private void saveUsers() {
        try (PrintWriter writer = new PrintWriter(new FileWriter(USERS_FILE))) {
            for (Map.Entry<String, String> entry : users.entrySet()) {
                writer.println(entry.getKey() + ":" + entry.getValue());
            }
        } catch (IOException e) {
            System.err.println("[UserManager] Error saving users: " + e.getMessage());
        }
    }

    // ─── Authentication ─────────────────────────────────────────────────────

    /**
     * Registers a new user.
     * @return true if successful, false if username already taken
     */
    public synchronized boolean register(String username, String password) {
        // Validate input
        if (username == null || username.trim().isEmpty()) return false;
        if (password == null || password.length() < 4)     return false;

        username = username.trim().toLowerCase();

        // Check if user already exists
        if (users.containsKey(username)) return false;

        // Hash the password and save
        users.put(username, hashPassword(password));
        saveUsers();
        System.out.println("[UserManager] Registered new user: " + username);
        return true;
    }

    /**
     * Authenticates a user login attempt.
     * @return true if username + password match
     */
    public synchronized boolean login(String username, String password) {
        if (username == null || password == null) return false;
        username = username.trim().toLowerCase();

        String storedHash = users.get(username);
        if (storedHash == null) return false;

        return storedHash.equals(hashPassword(password));
    }

    /**
     * Checks if a username is already taken.
     */
    public boolean userExists(String username) {
        if (username == null) return false;
        return users.containsKey(username.trim().toLowerCase());
    }

    /**
     * Returns all registered usernames.
     */
    public Set<String> getAllUsernames() {
        return Collections.unmodifiableSet(users.keySet());
    }

    // ─── Password Hashing ───────────────────────────────────────────────────

    /**
     * Hashes a password using SHA-256.
     * NOT production-grade (no salt), but fine for this project.
     */
    private String hashPassword(String password) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(password.getBytes("UTF-8"));
            StringBuilder hexString = new StringBuilder();
            for (byte b : hash) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) hexString.append('0');
                hexString.append(hex);
            }
            return hexString.toString();
        } catch (Exception e) {
            // Fallback: use plain text (not recommended)
            System.err.println("[UserManager] Hashing failed, using plaintext.");
            return password;
        }
    }
}
