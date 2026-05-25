package client;

// ============================================================
// NotepadClientGUI.java
// The main GUI client for the Java Notepad application.
//
// Features:
//   - Write and edit notes in a text area
//   - Save notes to a local file (notes.txt)
//   - Open previously saved notes
//   - Send notes to the server over a socket connection
//   - Menu bar with File menu options
// ============================================================

import utils.FileHandler;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.net.Socket;
import java.nio.file.Files;
import java.nio.file.Path;

public class NotepadClientGUI extends JFrame {

    // ---- Network settings ----
    private static final String SERVER_HOST = "localhost";
    private static final int SERVER_PORT = 5000;

    // ---- GUI Components ----
    private JTextArea textArea; // Main writing area
    private JLabel statusLabel; // Status bar at bottom
    private boolean isModified = false; // Tracks unsaved changes
    private Path currentFilePath = null; // Currently opened/saved file path

    // ---- Colors & Fonts (for clean modern look) ----
    private final Color BG_DARK = new Color(30, 30, 35);
    private final Color BG_EDITOR = new Color(22, 22, 28);
    private final Color BG_TOOLBAR = new Color(38, 38, 45);
    private final Color ACCENT = new Color(100, 160, 255);
    private final Color ACCENT_SEND = new Color(80, 200, 140);
    private final Color TEXT_PRIMARY = new Color(220, 220, 230);
    private final Color TEXT_DIM = new Color(130, 130, 150);
    private final Color BTN_HOVER = new Color(55, 55, 65);
    private static final String APP_NAME = "Java Notepad";

    // ============================================================
    // Constructor — builds the entire GUI
    // ============================================================
    public NotepadClientGUI() {
        setupWindow();
        setupMenuBar();
        setupLayout();
        setVisible(true);
    }

    // ------------------------------------------------------------
    // setupWindow()
    // Configures the main JFrame properties
    // ------------------------------------------------------------
    private void setupWindow() {
        updateTitle();
        setSize(820, 620);
        setMinimumSize(new Dimension(600, 450));
        setLocationRelativeTo(null); // Center on screen
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        getContentPane().setBackground(BG_DARK);

        // Ask user to confirm before closing if there are unsaved changes
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                handleExit();
            }
        });
    }

    // ------------------------------------------------------------
    // setupMenuBar()
    // Creates the top menu bar with File menu options
    // ------------------------------------------------------------
    private void setupMenuBar() {
        JMenuBar menuBar = new JMenuBar();
        menuBar.setBackground(BG_TOOLBAR);
        menuBar.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(55, 55, 65)));

        // ---- File Menu ----
        JMenu fileMenu = new JMenu("File");
        fileMenu.setForeground(TEXT_PRIMARY);
        fileMenu.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        // New — clears the text area
        JMenuItem newItem = createMenuItem("New", "Ctrl+N");
        newItem.addActionListener(e -> handleNew());

        // Open — loads notes.txt into the text area
        JMenuItem openItem = createMenuItem("Open", "Ctrl+O");
        openItem.addActionListener(e -> handleOpen());

        // Save — saves text area content to notes.txt
        JMenuItem saveItem = createMenuItem("Save", "Ctrl+S");
        saveItem.addActionListener(e -> handleSave());

        // Save As — saves to a chosen file path
        JMenuItem saveAsItem = createMenuItem("Save As...", "Ctrl+Shift+S");
        saveAsItem.addActionListener(e -> handleSaveAs());

        // Remove — deletes the current file from disk
        JMenuItem removeItem = createMenuItem("Remove", "Del");
        removeItem.addActionListener(e -> handleRemove());

        // Exit — closes the application
        JMenuItem exitItem = createMenuItem("Exit", "Alt+F4");
        exitItem.addActionListener(e -> handleExit());

        fileMenu.add(newItem);
        fileMenu.add(openItem);
        fileMenu.add(saveItem);
        fileMenu.add(saveAsItem);
        fileMenu.add(removeItem);
        fileMenu.addSeparator();
        fileMenu.add(exitItem);

        // ---- Help Menu ----
        JMenu helpMenu = new JMenu("Help");
        helpMenu.setForeground(TEXT_PRIMARY);
        helpMenu.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        JMenuItem aboutItem = createMenuItem("About", null);
        aboutItem.addActionListener(e -> JOptionPane.showMessageDialog(this,
                "Java Notepad Application\n" +
                        "Built with Java Swing + Socket Programming\n\n" +
                        "Server: " + SERVER_HOST + ":" + SERVER_PORT,
                "About",
                JOptionPane.INFORMATION_MESSAGE));
        helpMenu.add(aboutItem);

        menuBar.add(fileMenu);
        menuBar.add(helpMenu);

        // Keyboard shortcuts
        newItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_N, InputEvent.CTRL_DOWN_MASK));
        openItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_O, InputEvent.CTRL_DOWN_MASK));
        saveItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_S, InputEvent.CTRL_DOWN_MASK));
        saveAsItem.setAccelerator(
                KeyStroke.getKeyStroke(KeyEvent.VK_S, InputEvent.CTRL_DOWN_MASK | InputEvent.SHIFT_DOWN_MASK));

        setJMenuBar(menuBar);
    }

    // Helper to create styled menu items
    private JMenuItem createMenuItem(String text, String shortcutHint) {
        JMenuItem item = new JMenuItem(text);
        item.setBackground(BG_TOOLBAR);
        item.setForeground(TEXT_PRIMARY);
        item.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        item.setBorder(new EmptyBorder(6, 12, 6, 12));
        return item;
    }

    // ------------------------------------------------------------
    // setupLayout()
    // Builds the main panel: header, text area, toolbar, status bar
    // ------------------------------------------------------------
    private void setupLayout() {
        JPanel mainPanel = new JPanel(new BorderLayout(0, 0));
        mainPanel.setBackground(BG_DARK);

        // -- TOP: Header bar --
        mainPanel.add(buildHeaderPanel(), BorderLayout.NORTH);

        // -- CENTER: Scrollable text area --
        mainPanel.add(buildEditorPanel(), BorderLayout.CENTER);

        // -- SOUTH: Toolbar buttons + Status bar --
        mainPanel.add(buildSouthPanel(), BorderLayout.SOUTH);

        add(mainPanel);
    }

    // Builds the top title/header bar
    private JPanel buildHeaderPanel() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(BG_TOOLBAR);
        header.setBorder(new EmptyBorder(12, 20, 12, 20));

        JLabel title = new JLabel("📝  Java Notepad");
        title.setFont(new Font("Segoe UI", Font.BOLD, 17));
        title.setForeground(TEXT_PRIMARY);

        JLabel subtitle = new JLabel("Client Application  —  Port " + SERVER_PORT);
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        subtitle.setForeground(TEXT_DIM);

        header.add(title, BorderLayout.WEST);
        header.add(subtitle, BorderLayout.EAST);
        return header;
    }

    // Builds the main scrollable text editor
    private JScrollPane buildEditorPanel() {
        textArea = new JTextArea();
        textArea.setFont(new Font("JetBrains Mono", Font.PLAIN, 14));
        textArea.setBackground(BG_EDITOR);
        textArea.setForeground(TEXT_PRIMARY);
        textArea.setCaretColor(ACCENT);
        textArea.setSelectionColor(new Color(100, 160, 255, 60));
        textArea.setLineWrap(true);
        textArea.setWrapStyleWord(true);
        textArea.setMargin(new Insets(16, 20, 16, 20));
        textArea.setBorder(null);

        // Mark as modified whenever the user types
        textArea.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void insertUpdate(javax.swing.event.DocumentEvent e) {
                markModified();
            }

            public void removeUpdate(javax.swing.event.DocumentEvent e) {
                markModified();
            }

            public void changedUpdate(javax.swing.event.DocumentEvent e) {
                markModified();
            }
        });

        JScrollPane scrollPane = new JScrollPane(textArea);
        scrollPane.setBorder(BorderFactory.createMatteBorder(1, 0, 1, 0, new Color(50, 50, 60)));
        scrollPane.setBackground(BG_EDITOR);
        scrollPane.getViewport().setBackground(BG_EDITOR);

        // Style the scrollbar
        scrollPane.getVerticalScrollBar().setUI(new javax.swing.plaf.basic.BasicScrollBarUI() {
            protected void configureScrollBarColors() {
                this.thumbColor = new Color(70, 70, 85);
                this.trackColor = BG_EDITOR;
            }
        });

        return scrollPane;
    }

    // Builds the bottom toolbar + status bar
    private JPanel buildSouthPanel() {
        JPanel southWrapper = new JPanel(new BorderLayout());
        southWrapper.setBackground(BG_DARK);

        // ---- Button toolbar ----
        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        toolbar.setBackground(BG_TOOLBAR);
        toolbar.setBorder(new EmptyBorder(4, 10, 4, 10));

        JButton btnNew = createToolButton("New", "Clear editor", false);
        JButton btnOpen = createToolButton("Open", "Open a text file", false);
        JButton btnSave = createToolButton("Save", "Save current file", false);
        JButton btnSaveAs = createToolButton("Save As", "Save with file name", false);
        JButton btnRemove = createToolButton("Remove", "Delete current file", false);
        JButton btnSend = createToolButton("Send to Server", "Send note to server", true);

        btnNew.addActionListener(e -> handleNew());
        btnOpen.addActionListener(e -> handleOpen());
        btnSave.addActionListener(e -> handleSave());
        btnSaveAs.addActionListener(e -> handleSaveAs());
        btnRemove.addActionListener(e -> handleRemove());
        btnSend.addActionListener(e -> handleSendToServer());

        toolbar.add(btnNew);
        toolbar.add(btnOpen);
        toolbar.add(btnSave);
        toolbar.add(btnSaveAs);
        toolbar.add(btnRemove);
        toolbar.add(Box.createHorizontalStrut(20)); // spacer
        toolbar.add(btnSend);

        // ---- Status bar ----
        statusLabel = new JLabel("  Ready");
        statusLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        statusLabel.setForeground(TEXT_DIM);
        statusLabel.setBorder(new EmptyBorder(5, 15, 5, 15));

        JPanel statusBar = new JPanel(new BorderLayout());
        statusBar.setBackground(BG_DARK);
        statusBar.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(50, 50, 60)));
        statusBar.add(statusLabel, BorderLayout.WEST);

        southWrapper.add(toolbar, BorderLayout.NORTH);
        southWrapper.add(statusBar, BorderLayout.SOUTH);
        return southWrapper;
    }

    // Helper to create styled toolbar buttons
    private JButton createToolButton(String label, String tooltip, boolean isAccent) {
        JButton btn = new JButton(label);
        btn.setToolTipText(tooltip);
        btn.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        btn.setForeground(TEXT_PRIMARY);
        btn.setBackground(isAccent ? ACCENT_SEND : BTN_HOVER);
        btn.setFocusPainted(false);
        btn.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(isAccent ? ACCENT_SEND.darker() : new Color(60, 60, 75), 1),
                new EmptyBorder(7, 16, 7, 16)));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        // Hover effect
        Color base = isAccent ? ACCENT_SEND : BTN_HOVER;
        Color hover = isAccent ? ACCENT_SEND.brighter() : new Color(70, 70, 85);
        btn.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
                btn.setBackground(hover);
            }

            public void mouseExited(MouseEvent e) {
                btn.setBackground(base);
            }
        });
        return btn;
    }

    // ============================================================
    // ACTION HANDLERS
    // Each method handles one user action
    // ============================================================

    // ---- NEW: Clear the editor ----
    private void handleNew() {
        if (!confirmSaveIfNeeded("create a new note")) {
            return;
        }
        textArea.setText("");
        currentFilePath = null;
        isModified = false;
        setStatus("New note created.", TEXT_DIM);
        updateTitle();
    }

    // ---- OPEN: Load notes.txt into the editor ----
    private void handleOpen() {
        if (!confirmSaveIfNeeded("open another file")) {
            return;
        }

        JFileChooser chooser = buildFileChooser();
        if (chooser.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }

        Path selectedPath = chooser.getSelectedFile().toPath();
        try {
            String content = FileHandler.readFromFile(selectedPath);
            textArea.setText(content);
            currentFilePath = selectedPath;
            isModified = false;
            setStatus("Opened: " + selectedPath.toAbsolutePath(), ACCENT);
            updateTitle();
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this,
                    "Could not open file:\n" + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
            setStatus("Error opening file.", Color.RED);
        }
    }

    // ---- SAVE: Write editor content to notes.txt ----
    private void handleSave() {
        if (currentFilePath == null) {
            handleSaveAs();
            return;
        }

        String content = textArea.getText();
        try {
            FileHandler.saveToFile(content, currentFilePath);
            isModified = false;
            setStatus("Saved: " + currentFilePath.toAbsolutePath() + " ✓", ACCENT_SEND);
            updateTitle();
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this,
                    "Could not save file:\n" + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
            setStatus("Error saving file.", Color.RED);
        }
    }

    // ---- SAVE AS: Choose a file path and save there ----
    private void handleSaveAs() {
        JFileChooser chooser = buildFileChooser();
        if (currentFilePath != null) {
            chooser.setSelectedFile(currentFilePath.toFile());
        }

        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }

        Path selectedPath = chooser.getSelectedFile().toPath();
        if (!selectedPath.getFileName().toString().contains(".")) {
            selectedPath = selectedPath.resolveSibling(selectedPath.getFileName() + ".txt");
        }

        if (selectedPath.toFile().exists()) {
            int overwrite = JOptionPane.showConfirmDialog(
                    this,
                    "File already exists. Overwrite?\n" + selectedPath.toAbsolutePath(),
                    "Confirm Save As",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.WARNING_MESSAGE);
            if (overwrite != JOptionPane.YES_OPTION) {
                return;
            }
        }

        try {
            FileHandler.saveToFile(textArea.getText(), selectedPath);
            currentFilePath = selectedPath;
            isModified = false;
            setStatus("Saved: " + selectedPath.toAbsolutePath() + " ✓", ACCENT_SEND);
            updateTitle();
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this,
                    "Could not save file:\n" + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
            setStatus("Error saving file.", Color.RED);
        }
    }

    // ---- REMOVE: Delete current file from disk ----
    private void handleRemove() {
        if (currentFilePath == null) {
            JOptionPane.showMessageDialog(
                    this,
                    "No file is currently selected. Use Open or Save As first.",
                    "Remove",
                    JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Delete this file from disk?\n" + currentFilePath.toAbsolutePath(),
                "Confirm Remove",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            Files.deleteIfExists(currentFilePath);
            textArea.setText("");
            currentFilePath = null;
            isModified = false;
            setStatus("File removed.", ACCENT_SEND);
            updateTitle();
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(
                    this,
                    "Could not remove file:\n" + ex.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
            setStatus("Error removing file.", Color.RED);
        }
    }

    // ---- SEND TO SERVER: Send note over socket to server ----
    private void handleSendToServer() {
        String noteContent = textArea.getText();

        // Validate: don't send empty notes
        if (noteContent.trim().isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Please write a note before sending.",
                    "Send to Server", JOptionPane.WARNING_MESSAGE);
            return;
        }

        setStatus("Connecting to server...", ACCENT);

        // Run networking in background thread (keeps UI responsive)
        SwingWorker<String, Void> worker = new SwingWorker<>() {

            @Override
            protected String doInBackground() throws Exception {
                // ---- STEP 1: Connect to server ----
                Socket socket = new Socket(SERVER_HOST, SERVER_PORT);
                System.out.println("[Client] Connected to server at " + SERVER_HOST + ":" + SERVER_PORT);

                // ---- STEP 2: Send the note line by line ----
                PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
                BufferedReader in = new BufferedReader(
                        new InputStreamReader(socket.getInputStream()));

                // Split note into lines and send each line
                String[] lines = noteContent.split("\n");
                for (String line : lines) {
                    out.println(line);
                }
                // Send end-of-note marker so server knows we're done
                out.println("END_OF_NOTE");
                System.out.println("[Client] Note sent to server.");

                // ---- STEP 3: Wait for server's response ----
                String serverResponse = in.readLine();
                System.out.println("[Client] Server says: " + serverResponse);

                // Cleanup
                in.close();
                out.close();
                socket.close();

                return serverResponse;
            }

            @Override
            protected void done() {
                try {
                    String response = get(); // Get result from doInBackground()
                    // Show success dialog to the user
                    JOptionPane.showMessageDialog(
                            NotepadClientGUI.this,
                            "Server Response:\n" + response,
                            "Sent Successfully ✓",
                            JOptionPane.INFORMATION_MESSAGE);
                    setStatus("Note sent to server ✓", ACCENT_SEND);
                } catch (Exception ex) {
                    // Could not connect — server might not be running
                    JOptionPane.showMessageDialog(
                            NotepadClientGUI.this,
                            "Failed to connect to server.\n\n" +
                                    "Make sure Server.java is running first!\n\n" +
                                    "Error: " + ex.getCause().getMessage(),
                            "Connection Error",
                            JOptionPane.ERROR_MESSAGE);
                    setStatus("Connection failed. Is the server running?", Color.RED);
                }
            }
        };

        worker.execute(); // Start background task
    }

    // ---- EXIT: Close the application ----
    private void handleExit() {
        if (!confirmSaveIfNeeded("exit")) {
            return;
        }
        System.exit(0);
    }

    // ============================================================
    // UTILITY METHODS
    // ============================================================

    // Updates the status bar text and color
    private void setStatus(String message, Color color) {
        statusLabel.setText("  " + message);
        statusLabel.setForeground(color);
    }

    // Called when user edits the text area
    private void markModified() {
        if (!isModified) {
            isModified = true;
            updateTitle();
        }
    }

    private JFileChooser buildFileChooser() {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle(APP_NAME);
        chooser.setFileFilter(new FileNameExtensionFilter("Text Files (*.txt)", "txt"));
        chooser.setAcceptAllFileFilterUsed(true);

        Path startPath = currentFilePath != null
                ? currentFilePath
                : FileHandler.getDefaultFilePath();
        chooser.setCurrentDirectory(startPath.toAbsolutePath().getParent().toFile());
        chooser.setSelectedFile(startPath.toFile());
        return chooser;
    }

    private boolean confirmSaveIfNeeded(String actionText) {
        if (!isModified) {
            return true;
        }

        String fileName = getDisplayName();
        int choice = JOptionPane.showConfirmDialog(
                this,
                "Do you want to save changes to " + fileName + " before you " + actionText + "?",
                "Unsaved Changes",
                JOptionPane.YES_NO_CANCEL_OPTION,
                JOptionPane.WARNING_MESSAGE);

        if (choice == JOptionPane.CANCEL_OPTION || choice == JOptionPane.CLOSED_OPTION) {
            return false;
        }
        if (choice == JOptionPane.YES_OPTION) {
            if (currentFilePath == null) {
                handleSaveAs();
            } else {
                handleSave();
            }
            return !isModified;
        }
        return true;
    }

    private String getDisplayName() {
        return currentFilePath == null ? "Untitled" : currentFilePath.getFileName().toString();
    }

    private void updateTitle() {
        String modifiedMark = isModified ? "* " : "";
        setTitle(modifiedMark + getDisplayName() + " - " + APP_NAME);
    }

    // ============================================================
    // MAIN METHOD — Entry point to launch the application
    // ============================================================
    public static void main(String[] args) {
        // Use system look and feel for native OS widgets
        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (Exception e) {
            // Fall back to default if it fails
        }

        // Always create GUI on the Event Dispatch Thread (EDT)
        SwingUtilities.invokeLater(() -> {
            System.out.println("[Client] Starting Java Notepad Client...");
            new NotepadClientGUI();
        });
    }
}
