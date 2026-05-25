package server;

// ============================================================
// Server.java
// A simple TCP server that:
//   1. Listens for incoming connections on port 5000
//   2. Receives a note from the client
//   3. Saves the note to a file (received_note.txt)
//   4. Sends a success message back to the client
// ============================================================

import java.io.BufferedReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;

public class Server {

    // The port the server listens on
    private static final int PORT = 5000;

    // Save received_note.txt in the user's home directory (avoids permission errors on Windows)
    private static final String SERVER_FILE =
            System.getProperty("user.home") + java.io.File.separator + "received_note.txt";

    public static void main(String[] args) {

        System.out.println("======================================");
        System.out.println("  Java Notepad Server");
        System.out.println("  Listening on port " + PORT + "...");
        System.out.println("======================================");

        // ServerSocket keeps listening for new client connections
        try (ServerSocket serverSocket = new ServerSocket(PORT)) {

            // The server runs in an infinite loop to handle multiple clients
            while (true) {
                System.out.println("\n[Server] Waiting for a client to connect...");

                // .accept() BLOCKS here until a client connects
                // Once connected, it returns a Socket for that client
                Socket clientSocket = serverSocket.accept();
                System.out.println("[Server] Client connected: " + clientSocket.getInetAddress());

                // Handle this client in a separate method
                handleClient(clientSocket);
            }

        } catch (IOException e) {
            System.out.println("[Server] Error starting server: " + e.getMessage());
        }
    }

    // ------------------------------------------------------------
    // handleClient(Socket clientSocket)
    // Reads the note sent by the client, saves it, and replies.
    // ------------------------------------------------------------
    private static void handleClient(Socket clientSocket) {

        try (
            // BufferedReader reads text sent by the client
            BufferedReader in = new BufferedReader(
                new InputStreamReader(clientSocket.getInputStream())
            );

            // PrintWriter sends text back to the client
            PrintWriter out = new PrintWriter(clientSocket.getOutputStream(), true)
        ) {

            // ----- STEP 1: Read the note from the client -----
            StringBuilder receivedNote = new StringBuilder();
            String line;

            // Read lines until client sends "END_OF_NOTE" signal
            while ((line = in.readLine()) != null) {
                if (line.equals("END_OF_NOTE")) {
                    break; // Stop reading when we see the end marker
                }
                receivedNote.append(line).append("\n");
            }

            System.out.println("[Server] Note received:");
            System.out.println("-------------------------------");
            System.out.println(receivedNote.toString());
            System.out.println("-------------------------------");

            // ----- STEP 2: Save the note to a file -----
            saveNoteToFile(receivedNote.toString());

            // ----- STEP 3: Send success message back to client -----
            out.println("SUCCESS: Note received and saved by server!");
            System.out.println("[Server] Success message sent to client.");

        } catch (IOException e) {
            System.out.println("[Server] Error handling client: " + e.getMessage());
        } finally {
            // Always close the client socket when done
            try {
                clientSocket.close();
                System.out.println("[Server] Client connection closed.");
            } catch (IOException e) {
                System.out.println("[Server] Error closing socket: " + e.getMessage());
            }
        }
    }

    // ------------------------------------------------------------
    // saveNoteToFile(String note)
    // Saves the received note into received_note.txt on the server
    // ------------------------------------------------------------
    private static void saveNoteToFile(String note) {
        try (FileWriter writer = new FileWriter(SERVER_FILE, false)) {
            writer.write(note);
            System.out.println("[Server] Note saved to " + SERVER_FILE);
        } catch (IOException e) {
            System.out.println("[Server] Failed to save note: " + e.getMessage());
        }
    }
}
