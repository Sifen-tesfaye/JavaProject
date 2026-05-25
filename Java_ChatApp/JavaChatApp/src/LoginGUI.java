import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;

/**
 * LoginGUI.java
 * The login/register window shown when the app first starts.
 * Features a modern dark design with smooth rounded panels.
 */
public class LoginGUI extends JFrame {

    // ─── Colors (dark theme) ─────────────────────────────────────────────────
    private static final Color BG_DARK = new Color(15, 17, 23);
    private static final Color BG_PANEL = new Color(25, 28, 38);
    private static final Color BG_INPUT = new Color(35, 39, 54);
    private static final Color ACCENT_BLUE = new Color(88, 166, 255);
    private static final Color ACCENT_GREEN = new Color(56, 211, 159);
    private static final Color TEXT_PRIMARY = new Color(230, 237, 243);
    private static final Color TEXT_MUTED = new Color(139, 148, 158);
    private static final Color BORDER_COLOR = new Color(48, 54, 72);

    // ─── UI Components ───────────────────────────────────────────────────────
    private JTextField usernameField;
    private JPasswordField passwordField;
    private JLabel statusLabel;
    private JButton loginBtn;
    private JButton registerBtn;
    private JPanel tabLoginPanel;
    private JPanel tabRegisterPanel;
    private boolean isLoginMode = true;

    // ─── Network ─────────────────────────────────────────────────────────────
    private Client client;

    // ─── Constructor ─────────────────────────────────────────────────────────

    public LoginGUI() {
        setupWindow();
        buildUI();
        connectToServer();
    }

    private void setupWindow() {
        setTitle("RealChat — Sign In");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(420, 580);
        setResizable(false);
        setLocationRelativeTo(null); // Center on screen
        getContentPane().setBackground(BG_DARK);
    }

    // ─── UI Building ─────────────────────────────────────────────────────────

    private void buildUI() {
        setLayout(new BorderLayout());

        // Outer wrapper with padding
        JPanel wrapper = new JPanel(new GridBagLayout());
        wrapper.setBackground(BG_DARK);

        // ── Main card panel ──
        JPanel card = new RoundedPanel(20, BG_PANEL);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(new EmptyBorder(40, 40, 40, 40));
        card.setPreferredSize(new Dimension(360, 500));

        // Logo / App name
        card.add(buildLogoSection());
        card.add(Box.createVerticalStrut(28));

        // Tab selector (Login / Register)
        card.add(buildTabSelector());
        card.add(Box.createVerticalStrut(28));

        // Input fields
        card.add(buildLabel("Username"));
        card.add(Box.createVerticalStrut(8));
        usernameField = buildTextField("Enter your username");
        card.add(usernameField);

        card.add(Box.createVerticalStrut(16));
        card.add(buildLabel("Password"));
        card.add(Box.createVerticalStrut(8));
        passwordField = buildPasswordField("Enter your password");
        card.add(passwordField);

        card.add(Box.createVerticalStrut(24));

        // Action button
        loginBtn = buildPrimaryButton("Sign In", ACCENT_BLUE);
        card.add(loginBtn);

        card.add(Box.createVerticalStrut(12));

        // Status / error label
        statusLabel = new JLabel(" ");
        statusLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        statusLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        statusLabel.setForeground(new Color(255, 100, 100));
        card.add(statusLabel);

        // Add card to wrapper
        wrapper.add(card);
        add(wrapper, BorderLayout.CENTER);

        // Wire up events
        loginBtn.addActionListener(e -> handleAction());
        passwordField.addActionListener(e -> handleAction()); // Enter key submits
        usernameField.addActionListener(e -> passwordField.requestFocus());
    }

    private JPanel buildLogoSection() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setOpaque(false);

        // App icon (emoji-style)
        JLabel icon = new JLabel("💬");
        icon.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 48));
        icon.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel title = new JLabel("RealChat");
        title.setFont(new Font("Segoe UI", Font.BOLD, 26));
        title.setForeground(TEXT_PRIMARY);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel subtitle = new JLabel("Real-time messaging");
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        subtitle.setForeground(TEXT_MUTED);
        subtitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        panel.add(icon);
        panel.add(Box.createVerticalStrut(6));
        panel.add(title);
        panel.add(Box.createVerticalStrut(4));
        panel.add(subtitle);
        return panel;
    }

    private JPanel buildTabSelector() {
        JPanel tabs = new JPanel(new GridLayout(1, 2, 4, 0));
        tabs.setOpaque(false);
        tabs.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));

        tabLoginPanel = createTab("Sign In", true);
        tabRegisterPanel = createTab("Register", false);

        tabLoginPanel.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                switchMode(true);
            }
        });
        tabRegisterPanel.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                switchMode(false);
            }
        });

        tabs.add(tabLoginPanel);
        tabs.add(tabRegisterPanel);
        return tabs;
    }

    private JPanel createTab(String text, boolean active) {
        JPanel tab = new JPanel(new BorderLayout());
        tab.setBackground(active ? ACCENT_BLUE : BG_INPUT);
        tab.setBorder(new EmptyBorder(8, 0, 8, 0));
        tab.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        JLabel label = new JLabel(text, SwingConstants.CENTER);
        label.setFont(new Font("Segoe UI", Font.BOLD, 13));
        label.setForeground(active ? Color.WHITE : TEXT_MUTED);
        tab.add(label, BorderLayout.CENTER);
        return tab;
    }

    private void switchMode(boolean toLogin) {
        isLoginMode = toLogin;
        tabLoginPanel.setBackground(toLogin ? ACCENT_BLUE : BG_INPUT);
        tabRegisterPanel.setBackground(toLogin ? BG_INPUT : ACCENT_BLUE);

        // Update tab label colors
        ((JLabel) tabLoginPanel.getComponent(0)).setForeground(toLogin ? Color.WHITE : TEXT_MUTED);
        ((JLabel) tabRegisterPanel.getComponent(0)).setForeground(toLogin ? TEXT_MUTED : Color.WHITE);

        loginBtn.setText(toLogin ? "Sign In" : "Create Account");
        loginBtn.setBackground(toLogin ? ACCENT_BLUE : ACCENT_GREEN);
        setStatus(" ", false);
        usernameField.setText("");
        passwordField.setText("");
        usernameField.requestFocus();
    }

    private JLabel buildLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Segoe UI", Font.BOLD, 12));
        label.setForeground(TEXT_MUTED);
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        return label;
    }

    private JTextField buildTextField(String placeholder) {
        JTextField field = new JTextField();
        styleInputField(field, placeholder);
        return field;
    }

    private JPasswordField buildPasswordField(String placeholder) {
        JPasswordField field = new JPasswordField();
        styleInputField(field, placeholder);
        return field;
    }

    private void styleInputField(JTextField field, String placeholder) {
        field.setBackground(BG_INPUT);
        field.setForeground(TEXT_PRIMARY);
        field.setCaretColor(ACCENT_BLUE);
        field.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_COLOR, 1),
                new EmptyBorder(10, 14, 10, 14)));
        field.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        field.setAlignmentX(Component.LEFT_ALIGNMENT);
        field.putClientProperty("placeholder", placeholder);

        // Placeholder effect
        field.addFocusListener(new FocusAdapter() {
            public void focusGained(FocusEvent e) {
                field.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(ACCENT_BLUE, 1),
                        new EmptyBorder(10, 14, 10, 14)));
            }

            public void focusLost(FocusEvent e) {
                field.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(BORDER_COLOR, 1),
                        new EmptyBorder(10, 14, 10, 14)));
            }
        });
    }

    private JButton buildPrimaryButton(String text, Color color) {
        JButton btn = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(
                        getModel().isPressed() ? color.darker() : getModel().isRollover() ? color.brighter() : color);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        btn.setText(text);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btn.setForeground(Color.WHITE);
        btn.setBackground(color);
        btn.setOpaque(false);
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
        btn.setAlignmentX(Component.LEFT_ALIGNMENT);
        return btn;
    }

    // ─── Logic ───────────────────────────────────────────────────────────────

    private void connectToServer() {
        // Connect in background so UI doesn't freeze
        new Thread(() -> {
            client = new Client(this::handleServerMessage);
            if (!client.connect()) {
                SwingUtilities.invokeLater(() -> setStatus("⚠ Cannot connect to server. Is it running?", true));
            }
        }).start();
    }

    private void handleAction() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword()).trim();

        // Validation
        if (username.isEmpty()) {
            setStatus("Please enter a username.", true);
            return;
        }
        if (password.length() < 4) {
            setStatus("Password must be ≥ 4 characters.", true);
            return;
        }
        if (client == null || !client.isConnected()) {
            setStatus("Not connected to server!", true);
            return;
        }

        loginBtn.setEnabled(false);
        setStatus("Connecting...", false);

        String action = isLoginMode ? "LOGIN" : "REGISTER";
        client.sendLoginRequest(action, username, password);
    }

    /** Called when server responds to our login/register attempt. */
    private void handleServerMessage(Message msg) {
        if (!msg.getType().equals(Message.TYPE_SYSTEM))
            return;

        String content = msg.getContent();
        SwingUtilities.invokeLater(() -> {
            loginBtn.setEnabled(true);

            if (content.startsWith("LOGIN_OK:")) {
                String uname = content.split(":", 2)[1];
                client.setUsername(uname);
                openChatWindow();

            } else if (content.startsWith("REGISTERED:")) {
                String uname = content.split(":", 2)[1];
                client.setUsername(uname);
                openChatWindow();

            } else if (content.startsWith("LOGIN_FAIL:") || content.startsWith("REGISTER_FAIL:")) {
                String reason = content.split(":", 2)[1];
                setStatus("✗ " + reason, true);

            } else {
                setStatus(content, false);
            }
        });
    }

    private void openChatWindow() {
        dispose(); // Close login window

        // Create ChatGUI — it will register itself as the new message listener
        ChatGUI chatWindow = new ChatGUI(client);

        // Re-wire the client's listener to the newly opened chat window
        client.setMessageListener(chatWindow::handleIncomingMessage);

        chatWindow.setVisible(true);
    }

    private void setStatus(String msg, boolean isError) {
        statusLabel.setText(msg);
        statusLabel.setForeground(isError ? new Color(255, 100, 100) : ACCENT_GREEN);
    }

    // ─── Main Entry ──────────────────────────────────────────────────────────

    public static void main(String[] args) {
        // Set Look & Feel to system default (cleaner on all OS)
        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (Exception ignored) {
        }

        SwingUtilities.invokeLater(() -> new LoginGUI().setVisible(true));
    }
}

// ─── Helper: Rounded Panel ───────────────────────────────────────────────────

/**
 * A JPanel with rounded corners.
 */
class RoundedPanel extends JPanel {
    private int radius;
    private Color background;

    public RoundedPanel(int radius, Color background) {
        this.radius = radius;
        this.background = background;
        setOpaque(false);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(background);
        g2.fillRoundRect(0, 0, getWidth(), getHeight(), radius, radius);
        g2.dispose();
        super.paintComponent(g);
    }
}
