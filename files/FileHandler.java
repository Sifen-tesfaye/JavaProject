package utils;

// ============================================================
// FileHandler.java
// Utility class for saving and reading notes from a text file.
// Uses FileWriter, FileReader, and BufferedReader.
// ============================================================

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;

public class FileHandler {

    // Default file path used when no explicit file is selected.
    private static final Path DEFAULT_FILE_PATH = Path.of(System.getProperty("user.dir"), "notes.txt");

    // ------------------------------------------------------------
    // saveToFile(String text)
    // Saves the given text content to notes.txt
    // Overwrites any existing content in the file
    // ------------------------------------------------------------
    public static void saveToFile(String text) throws IOException {
        saveToFile(text, DEFAULT_FILE_PATH);
    }

    public static void saveToFile(String text, Path filePath) throws IOException {
        Path parent = filePath.getParent();
        if (parent != null) {
            Files.createDirectories(parent);
        }
        Files.writeString(
                filePath,
                text,
                StandardCharsets.UTF_8,
                StandardOpenOption.CREATE,
                StandardOpenOption.TRUNCATE_EXISTING);
        System.out.println("[FileHandler] Note saved to " + filePath.toAbsolutePath());
    }

    // ------------------------------------------------------------
    // readFromFile()
    // Reads the content of notes.txt and returns it as a String
    // Returns an empty string if the file is empty or missing
    // ------------------------------------------------------------
    public static String readFromFile() throws IOException {
        return readFromFile(DEFAULT_FILE_PATH);
    }

    public static String readFromFile(Path filePath) throws IOException {
        if (!Files.exists(filePath)) {
            return "";
        }
        String content = Files.readString(filePath, StandardCharsets.UTF_8);
        System.out.println("[FileHandler] Note loaded from " + filePath.toAbsolutePath());
        return content;
    }

    public static Path getDefaultFilePath() {
        return DEFAULT_FILE_PATH;
    }
}
