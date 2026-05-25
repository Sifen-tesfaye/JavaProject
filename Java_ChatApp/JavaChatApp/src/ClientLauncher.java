import javax.swing.*;

/**
 * ClientLauncher.java
 * The true entry point for the chat CLIENT application.
 * 
 * This class cleanly separates the concern of launching the GUI
 * from the Client network class. The LoginGUI handles login,
 * then creates a ChatGUI and passes the client's message listener.
 * 
 * HOW TO RUN:
 *  1. First start Server.java
 *  2. Then run this class (or LoginGUI directly)
 */
public class ClientLauncher {

    public static void main(String[] args) {
        // Ensure all GUI work happens on the Event Dispatch Thread
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
            } catch (Exception ignored) {}

            new LoginGUI().setVisible(true);
        });
    }
}
