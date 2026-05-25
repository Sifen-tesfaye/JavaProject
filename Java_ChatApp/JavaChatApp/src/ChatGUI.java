import javax.swing.*;
import javax.swing.border.*;
import javax.swing.text.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.datatransfer.*;
import java.util.*;
import java.util.List;
import javax.sound.sampled.*;

/**
 * ChatGUI.java
 * The main chat window. Displays:
 * - Left sidebar: user list, profile, logout
 * - Center: message history panel
 * - Bottom: message input, send button, emoji picker
 * 
 * Handles all incoming messages from the Client and updates the UI accordingly.
 */
public class ChatGUI extends JFrame {

    // ─── Colors ──────────────────────────────────────────────────────────────
    private static final Color BG_DARK = new Color(13, 17, 23);
    private static final Color BG_SIDEBAR = new Color(22, 27, 34);
    private static final Color BG_CHAT = new Color(13, 17, 23);
    private static final Color BG_INPUT = new Color(22, 27, 34);
    private static final Color BG_MSG_OWN = new Color(31, 111, 235);
    private static final Color BG_MSG_OTHER = new Color(33, 38, 45);
    private static final Color BG_MSG_SYSTEM = new Color(22, 27, 34);
    private static final Color ACCENT_BLUE = new Color(88, 166, 255);
    private static final Color ACCENT_GREEN = new Color(56, 211, 159);
    private static final Color TEXT_PRIMARY = new Color(230, 237, 243);
    private static final Color TEXT_SECONDARY = new Color(139, 148, 158);
    private static final Color BORDER_COLOR = new Color(33, 38, 45);
    private static final Color ONLINE_GREEN = new Color(35, 197, 94);
    private static final Color OFFLINE_GRAY = new Color(100, 110, 120);

    // ─── Fonts ───────────────────────────────────────────────────────────────
    private static final Font FONT_BODY = new Font("Segoe UI", Font.PLAIN, 14);
    private static final Font FONT_BOLD = new Font("Segoe UI", Font.BOLD, 14);
    private static final Font FONT_SMALL = new Font("Segoe UI", Font.PLAIN, 11);
    private static final Font FONT_EMOJI = new Font("Segoe UI Emoji", Font.PLAIN, 14);

    // ─── State ───────────────────────────────────────────────────────────────
    private Client client;
    private String myUsername;
    private String currentChat = null; // currently selected contact username
    private List<String> onlineUsers = new ArrayList<>();
    private List<String> allContacts = new ArrayList<>();

    // Message store: chatKey → list of rendered message panels
    private Map<String, List<MessageBubble>> messageStore = new HashMap<>();

    // ─── UI Components ───────────────────────────────────────────────────────
    private JPanel chatPanel; // where messages are displayed
    private JScrollPane chatScroll;
    private JTextArea inputField;
    private JButton sendBtn;
    private JLabel chatTitleLabel;
    private JLabel typingLabel;
    private JPanel userListPanel;
    private JLabel myUsernameLabel;
    private JTextField searchField;

    // Typing indicator timer
    private javax.swing.Timer typingTimer;
    private boolean isTyping = false;

    // ─── Constructor ─────────────────────────────────────────────────────────

    public ChatGUI(Client client) {
        this.client = client;
        this.myUsername = client.getUsername();
        // messageStore initialized per-private-chat on demand
        setupWindow();
        buildUI();
    }

    private void setupWindow() {
        setTitle("RealChat — " + myUsername);
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        setSize(1100, 700);
        setMinimumSize(new Dimension(800, 500));
        setLocationRelativeTo(null);
        getContentPane().setBackground(BG_DARK);

        // Handle window close: logout cleanly
        addWindowListener(new WindowAdapter() {
            public void windowClosing(WindowEvent e) {
                client.logout();
                dispose();
                System.exit(0);
            }
        });
    }

    // ─── UI Construction ─────────────────────────────────────────────────────

    private void buildUI() {
        setLayout(new BorderLayout());

        // Left sidebar
        add(buildSidebar(), BorderLayout.WEST);

        // Center: header + messages + input
        JPanel center = new JPanel(new BorderLayout());
        center.setBackground(BG_CHAT);
        center.add(buildChatHeader(), BorderLayout.NORTH);
        center.add(buildMessageArea(), BorderLayout.CENTER);
        center.add(buildInputArea(), BorderLayout.SOUTH);
        add(center, BorderLayout.CENTER);
    }

    // ── Sidebar ──────────────────────────────────────────────────────────────

    private JPanel buildSidebar() {
        JPanel sidebar = new JPanel(new BorderLayout());
        sidebar.setBackground(BG_SIDEBAR);
        sidebar.setPreferredSize(new Dimension(230, 0));
        sidebar.setBorder(new MatteBorder(0, 0, 0, 1, BORDER_COLOR));

        // Top: profile area
        sidebar.add(buildProfileArea(), BorderLayout.NORTH);

        // Center: user/channel list
        JPanel listWrapper = new JPanel(new BorderLayout());
        listWrapper.setBackground(BG_SIDEBAR);

        // Search bar
        searchField = new JTextField();
        searchField.setBackground(new Color(33, 38, 45));
        searchField.setForeground(TEXT_PRIMARY);
        searchField.setCaretColor(ACCENT_BLUE);
        searchField.setFont(FONT_BODY);
        searchField.setBorder(BorderFactory.createCompoundBorder(
                new MatteBorder(1, 8, 1, 8, BG_SIDEBAR),
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(BORDER_COLOR),
                        new EmptyBorder(6, 10, 6, 10))));
        searchField.putClientProperty("placeholder", "Search users...");
        searchField.addKeyListener(new KeyAdapter() {
            public void keyReleased(KeyEvent e) {
                filterUserList(searchField.getText());
            }
        });

        listWrapper.add(searchField, BorderLayout.NORTH);

        // User list
        userListPanel = new JPanel();
        userListPanel.setLayout(new BoxLayout(userListPanel, BoxLayout.Y_AXIS));
        userListPanel.setBackground(BG_SIDEBAR);

        JScrollPane scroll = new JScrollPane(userListPanel);
        scroll.setBorder(null);
        scroll.setBackground(BG_SIDEBAR);
        scroll.getViewport().setBackground(BG_SIDEBAR);
        scroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        listWrapper.add(scroll, BorderLayout.CENTER);

        sidebar.add(listWrapper, BorderLayout.CENTER);

        // Bottom: logout button
        sidebar.add(buildLogoutArea(), BorderLayout.SOUTH);

        return sidebar;
    }

    private JPanel buildProfileArea() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(BG_SIDEBAR);
        panel.setBorder(new EmptyBorder(20, 14, 14, 14));

        // App title
        JLabel appLabel = new JLabel("💬 RealChat");
        appLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        appLabel.setForeground(TEXT_PRIMARY);
        appLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        // User badge
        JPanel badge = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        badge.setOpaque(false);
        badge.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel dot = new JLabel("● ");
        dot.setFont(FONT_SMALL);
        dot.setForeground(ONLINE_GREEN);

        myUsernameLabel = new JLabel(myUsername);
        myUsernameLabel.setFont(FONT_BODY);
        myUsernameLabel.setForeground(TEXT_SECONDARY);

        badge.add(dot);
        badge.add(myUsernameLabel);

        panel.add(appLabel);
        panel.add(Box.createVerticalStrut(6));
        panel.add(badge);
        panel.add(Box.createVerticalStrut(14));

        panel.add(Box.createVerticalStrut(10));
        JLabel dmLabel = new JLabel("DIRECT MESSAGES");
        dmLabel.setFont(new Font("Segoe UI", Font.BOLD, 10));
        dmLabel.setForeground(TEXT_SECONDARY);
        dmLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.add(dmLabel);

        return panel;
    }

    /** Receives the full contacts list from server (comma-separated). */
    private void updateContacts(String contactListStr) {
        allContacts.clear();
        if (contactListStr != null && !contactListStr.isEmpty()) {
            String[] users = contactListStr.split(",");
            for (String u : users) {
                if (!u.trim().isEmpty())
                    allContacts.add(u.trim());
            }
        }
        renderUserList(allContacts);
        // Auto-select first contact so send button becomes available
        if (currentChat == null && !allContacts.isEmpty()) {
            SwingUtilities.invokeLater(() -> switchToPrivateChat(allContacts.get(0)));
        }
    }

    private JPanel buildSidebarItem(String text, String chatKey, boolean isSelected) {
        JPanel item = new JPanel(new BorderLayout());
        item.setBackground(isSelected ? new Color(33, 38, 45) : BG_SIDEBAR);
        item.setBorder(new EmptyBorder(8, 10, 8, 10));
        item.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        item.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        JLabel label = new JLabel(text);
        label.setFont(FONT_BODY);
        label.setForeground(isSelected ? TEXT_PRIMARY : TEXT_SECONDARY);
        item.add(label, BorderLayout.CENTER);

        item.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                switchToChat(chatKey);
            }

            public void mouseEntered(MouseEvent e) {
                item.setBackground(new Color(33, 38, 45));
                label.setForeground(TEXT_PRIMARY);
            }

            public void mouseExited(MouseEvent e) {
                item.setBackground(chatKey.equals(currentChat) ? new Color(33, 38, 45) : BG_SIDEBAR);
                label.setForeground(chatKey.equals(currentChat) ? TEXT_PRIMARY : TEXT_SECONDARY);
            }
        });

        return item;
    }

    private JPanel buildLogoutArea() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panel.setBackground(BG_SIDEBAR);
        panel.setBorder(new MatteBorder(1, 0, 0, 0, BORDER_COLOR));

        JButton logoutBtn = new JButton("⇠ Logout");
        logoutBtn.setFont(FONT_BODY);
        logoutBtn.setForeground(new Color(255, 100, 100));
        logoutBtn.setBackground(BG_SIDEBAR);
        logoutBtn.setBorderPainted(false);
        logoutBtn.setFocusPainted(false);
        logoutBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        logoutBtn.addActionListener(e -> performLogout());

        panel.add(logoutBtn);
        return panel;
    }

    // ── Chat Header ──────────────────────────────────────────────────────────

    private JPanel buildChatHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(BG_SIDEBAR);
        header.setBorder(new CompoundBorder(
                new MatteBorder(0, 0, 1, 0, BORDER_COLOR),
                new EmptyBorder(14, 20, 14, 20)));

        JPanel left = new JPanel(new BorderLayout());
        left.setOpaque(false);

        chatTitleLabel = new JLabel("Select a contact");
        chatTitleLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        chatTitleLabel.setForeground(TEXT_PRIMARY);

        typingLabel = new JLabel(" ");
        typingLabel.setFont(FONT_SMALL);
        typingLabel.setForeground(ACCENT_GREEN);

        left.add(chatTitleLabel, BorderLayout.CENTER);
        left.add(typingLabel, BorderLayout.SOUTH);
        header.add(left, BorderLayout.WEST);

        return header;
    }

    // ── Message Area ─────────────────────────────────────────────────────────

    private JScrollPane buildMessageArea() {
        chatPanel = new JPanel();
        chatPanel.setLayout(new BoxLayout(chatPanel, BoxLayout.Y_AXIS));
        chatPanel.setBackground(BG_CHAT);
        chatPanel.setBorder(new EmptyBorder(10, 10, 10, 10));

        chatScroll = new JScrollPane(chatPanel);
        chatScroll.setBorder(null);
        chatScroll.setBackground(BG_CHAT);
        chatScroll.getViewport().setBackground(BG_CHAT);
        chatScroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        chatScroll.getVerticalScrollBar().setUnitIncrement(16);

        return chatScroll;
    }

    // ── Input Area ───────────────────────────────────────────────────────────

    private JPanel buildInputArea() {
        JPanel area = new JPanel(new BorderLayout());
        area.setBackground(BG_INPUT);
        area.setBorder(new CompoundBorder(
                new MatteBorder(1, 0, 0, 0, BORDER_COLOR),
                new EmptyBorder(10, 14, 10, 14)));

        // Emoji button
        JButton emojiBtn = buildIconButton("😊", "Pick emoji");
        emojiBtn.addActionListener(e -> showEmojiPicker());

        // Text input (multi-line)
        inputField = new JTextArea(2, 30);
        inputField.setBackground(new Color(33, 38, 45));
        inputField.setForeground(TEXT_PRIMARY);
        inputField.setCaretColor(ACCENT_BLUE);
        inputField.setFont(FONT_BODY);
        inputField.setLineWrap(true);
        inputField.setWrapStyleWord(true);
        inputField.setBorder(new EmptyBorder(8, 12, 8, 12));

        // Enter to send, Shift+Enter for new line
        inputField.addKeyListener(new KeyAdapter() {
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER && !e.isShiftDown()) {
                    e.consume();
                    sendMessage();
                }
            }

            public void keyReleased(KeyEvent e) {
                handleTypingIndicator();
            }
        });

        JScrollPane inputScroll = new JScrollPane(inputField);
        inputScroll.setBorder(BorderFactory.createLineBorder(BORDER_COLOR));
        inputScroll.setBackground(new Color(33, 38, 45));
        inputScroll.getViewport().setBackground(new Color(33, 38, 45));

        // Send button (disabled until a contact is selected)
        sendBtn = buildSendButton();
        sendBtn.addActionListener(e -> sendMessage());
        sendBtn.setEnabled(false);

        // Clear chat button
        JButton clearBtn = buildIconButton("🗑", "Clear chat");
        clearBtn.addActionListener(e -> clearChat());

        JPanel leftButtons = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
        leftButtons.setOpaque(false);
        leftButtons.add(emojiBtn);
        leftButtons.add(clearBtn);

        area.add(leftButtons, BorderLayout.WEST);
        area.add(inputScroll, BorderLayout.CENTER);
        area.add(sendBtn, BorderLayout.EAST);

        return area;
    }

    private JButton buildSendButton() {
        JButton btn = new JButton("Send ➤") {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getModel().isPressed() ? ACCENT_BLUE.darker()
                        : getModel().isRollover() ? ACCENT_BLUE.brighter() : ACCENT_BLUE);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        btn.setFont(FONT_BOLD);
        btn.setForeground(Color.WHITE);
        btn.setOpaque(false);
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setPreferredSize(new Dimension(90, 50));
        btn.setMargin(new Insets(0, 10, 0, 10));
        return btn;
    }

    private JButton buildIconButton(String icon, String tooltip) {
        JButton btn = new JButton(icon);
        btn.setFont(FONT_EMOJI);
        btn.setBackground(BG_INPUT);
        btn.setForeground(TEXT_SECONDARY);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setContentAreaFilled(false);
        btn.setToolTipText(tooltip);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return btn;
    }

    // ─── Message Handling ────────────────────────────────────────────────────

    /**
     * Called by the Client when a message arrives from the server.
     * Must update the UI on the EDT (Event Dispatch Thread).
     */
    public void handleIncomingMessage(Message msg) {
        SwingUtilities.invokeLater(() -> {
            switch (msg.getType()) {
                case Message.TYPE_CHAT:
                    // Group chat not used in private-only mode; ignore
                    break;

                case Message.TYPE_PRIVATE:
                    String chatKey = getPrivateChatKey(msg.getSender(), msg.getRecipient());
                    addMessageBubble(msg, chatKey);
                    if (!chatKey.equals(currentChatKey()))
                        playNotificationSound();
                    break;

                case Message.TYPE_CONTACTS:
                    updateContacts(msg.getContent());
                    break;

                case Message.TYPE_DELIVERED:
                case Message.TYPE_SEEN:
                    updateMessageBubble(msg);
                    break;

                case Message.TYPE_SYSTEM:
                    handleSystemMessage(msg);
                    break;

                case Message.TYPE_USER_LIST:
                    updateUserList(msg.getContent());
                    break;

                case Message.TYPE_TYPING:
                    typingLabel.setText(msg.getSender() + " is typing...");
                    break;

                case Message.TYPE_STOP_TYPE:
                    typingLabel.setText(" ");
                    break;

                case Message.TYPE_EDIT:
                    updateMessageBubble(msg);
                    break;

                case Message.TYPE_DELETE:
                    updateMessageBubble(msg);
                    break;
            }
        });
    }

    private void handleSystemMessage(Message msg) {
        String content = msg.getContent();

        if (content.startsWith("LOGIN_OK:") || content.startsWith("REGISTERED:")) {
            return; // Handled in LoginGUI
        }

        // Display as a centered system note in chat
        addSystemNote(content, "GROUP");
    }

    // ─── Message Bubbles ─────────────────────────────────────────────────────

    /** Creates and displays a message bubble in the correct chat. */
    private void addMessageBubble(Message msg, String chatKey) {
        boolean isOwn = msg.getSender().equals(myUsername);

        MessageBubble bubble = new MessageBubble(msg, isOwn);
        bubble.setContextMenuActions(
                () -> editMessage(msg, bubble),
                () -> deleteMessage(msg, bubble),
                () -> copyMessage(msg));

        // Store bubble
        messageStore.computeIfAbsent(chatKey, k -> new ArrayList<>()).add(bubble);

        // Only show if we're currently viewing this chat
        if (chatKey.equals(currentChatKey())) {
            chatPanel.add(bubble);
            chatPanel.add(Box.createVerticalStrut(4));
            chatPanel.revalidate();
            scrollToBottom();
        }
    }

    private void addSystemNote(String text, String chatKey) {
        JPanel note = new JPanel(new FlowLayout(FlowLayout.CENTER));
        note.setOpaque(false);
        JLabel label = new JLabel(text);
        label.setFont(FONT_SMALL);
        label.setForeground(TEXT_SECONDARY);
        label.setBorder(new EmptyBorder(2, 10, 2, 10));
        note.add(label);

        if (chatKey.equals(currentChatKey())) {
            chatPanel.add(note);
            chatPanel.revalidate();
            scrollToBottom();
        }
    }

    /** Finds and updates an existing message bubble (for edit/delete). */
    private void updateMessageBubble(Message updated) {
        for (List<MessageBubble> bubbles : messageStore.values()) {
            for (MessageBubble bubble : bubbles) {
                if (bubble.getMessageId().equals(updated.getId())) {
                    bubble.updateFromMessage(updated);
                    break;
                }
            }
        }
    }

    // ─── Sending ─────────────────────────────────────────────────────────────

    private void sendMessage() {
        String text = inputField.getText().trim();
        if (text.isEmpty())
            return;

        if (currentChat == null)
            return;
        client.sendPrivateMessage(currentChat, text);

        inputField.setText("");
        stopTyping();
    }

    // ─── Typing Indicator ────────────────────────────────────────────────────

    private void handleTypingIndicator() {
        if (!isTyping && !inputField.getText().isEmpty() && currentChat != null) {
            isTyping = true;
            client.sendTypingIndicator(currentChat, true);
        }
        // Reset timer on each keystroke
        if (typingTimer != null)
            typingTimer.stop();
        typingTimer = new javax.swing.Timer(2000, e -> stopTyping());
        typingTimer.setRepeats(false);
        typingTimer.start();
    }

    private void stopTyping() {
        if (isTyping) {
            isTyping = false;
            if (currentChat != null)
                client.sendTypingIndicator(currentChat, false);
        }
    }

    // ─── Message Actions ─────────────────────────────────────────────────────

    private void editMessage(Message msg, MessageBubble bubble) {
        String newContent = JOptionPane.showInputDialog(this,
                "Edit your message:", msg.getContent());
        if (newContent != null && !newContent.trim().isEmpty()) {
            client.sendEditMessage(msg, newContent.trim());
        }
    }

    private void deleteMessage(Message msg, MessageBubble bubble) {
        int confirm = JOptionPane.showConfirmDialog(this,
                "Delete this message?", "Confirm Delete",
                JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (confirm == JOptionPane.YES_OPTION) {
            client.sendDeleteMessage(msg);
        }
    }

    private void copyMessage(Message msg) {
        StringSelection sel = new StringSelection(msg.getContent());
        Toolkit.getDefaultToolkit().getSystemClipboard().setContents(sel, null);
    }

    private void clearChat() {
        int confirm = JOptionPane.showConfirmDialog(this,
                "Clear all messages in this view?", "Clear Chat",
                JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            chatPanel.removeAll();
            chatPanel.revalidate();
            chatPanel.repaint();
        }
    }

    // ─── Emoji Picker ────────────────────────────────────────────────────────

    private void showEmojiPicker() {
        String[] emojis = {
                "😀", "😂", "😍", "🥺", "😎", "🤔", "👍", "🙌", "❤️", "🔥",
                "✨", "💯", "🎉", "😊", "🤣", "😭", "😅", "🤗", "💪", "👀"
        };
        JPanel pickerPanel = new JPanel(new GridLayout(4, 5, 4, 4));
        pickerPanel.setBackground(BG_SIDEBAR);
        pickerPanel.setBorder(new EmptyBorder(8, 8, 8, 8));

        JPopupMenu popup = new JPopupMenu();
        popup.setBackground(BG_SIDEBAR);
        popup.setBorder(BorderFactory.createLineBorder(BORDER_COLOR));

        for (String emoji : emojis) {
            JButton btn = new JButton(emoji);
            btn.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 18));
            btn.setBackground(BG_SIDEBAR);
            btn.setBorderPainted(false);
            btn.setFocusPainted(false);
            btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            btn.addActionListener(e -> {
                inputField.insert(emoji, inputField.getCaretPosition());
                popup.setVisible(false);
                inputField.requestFocus();
            });
            pickerPanel.add(btn);
        }

        popup.add(pickerPanel);
        popup.show(inputField, 0, -pickerPanel.getPreferredSize().height - 10);
    }

    // ─── User List ───────────────────────────────────────────────────────────

    /** Updates the sidebar user list when online status changes. */
    private void updateUserList(String userListStr) {
        onlineUsers.clear();
        if (userListStr != null && !userListStr.isEmpty()) {
            String[] users = userListStr.split(",");
            for (String u : users) {
                if (!u.trim().isEmpty())
                    onlineUsers.add(u.trim());
            }
        }
        renderUserList(allContacts.isEmpty() ? onlineUsers : allContacts);
    }

    private void renderUserList(List<String> users) {
        userListPanel.removeAll();
        for (String user : users) {
            if (user.equals(myUsername))
                continue; // Skip self

            boolean isOnline = onlineUsers.contains(user);
            String chatKey = getPrivateChatKey(myUsername, user);
            boolean isCurrentChat = chatKey.equals(currentChatKey());
            JPanel item = buildUserListItem(user, isOnline, isCurrentChat);
            userListPanel.add(item);
        }
        userListPanel.revalidate();
        userListPanel.repaint();
    }

    private JPanel buildUserListItem(String username, boolean isOnline, boolean selected) {
        JPanel item = new JPanel(new BorderLayout(8, 0));
        item.setBackground(selected ? new Color(33, 38, 45) : BG_SIDEBAR);
        item.setBorder(new EmptyBorder(8, 10, 8, 10));
        item.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        item.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        // Avatar circle (first letter)
        JLabel avatar = new JLabel(String.valueOf(username.charAt(0)).toUpperCase()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(ACCENT_BLUE);
                g2.fillOval(0, 0, getWidth(), getHeight());
                g2.dispose();
                super.paintComponent(g);
            }
        };
        avatar.setHorizontalAlignment(SwingConstants.CENTER);
        avatar.setFont(new Font("Segoe UI", Font.BOLD, 12));
        avatar.setForeground(Color.WHITE);
        avatar.setPreferredSize(new Dimension(28, 28));

        // Name + status
        JPanel namePanel = new JPanel(new BorderLayout());
        namePanel.setOpaque(false);
        JLabel nameLabel = new JLabel(username);
        nameLabel.setFont(FONT_BODY);
        nameLabel.setForeground(selected ? TEXT_PRIMARY : TEXT_SECONDARY);
        JLabel statusLabel = new JLabel(isOnline ? "● online" : "○ offline");
        statusLabel.setFont(FONT_SMALL);
        statusLabel.setForeground(isOnline ? ONLINE_GREEN : OFFLINE_GRAY);
        namePanel.add(nameLabel, BorderLayout.CENTER);
        namePanel.add(statusLabel, BorderLayout.SOUTH);

        item.add(avatar, BorderLayout.WEST);
        item.add(namePanel, BorderLayout.CENTER);

        String chatKey = getPrivateChatKey(myUsername, username);
        item.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                switchToPrivateChat(username);
            }

            public void mouseEntered(MouseEvent e) {
                item.setBackground(new Color(33, 38, 45));
            }

            public void mouseExited(MouseEvent e) {
                item.setBackground(selected ? new Color(33, 38, 45) : BG_SIDEBAR);
            }
        });

        return item;
    }

    private void filterUserList(String query) {
        List<String> filtered = new ArrayList<>();
        for (String user : onlineUsers) {
            if (user.toLowerCase().contains(query.toLowerCase())) {
                filtered.add(user);
            }
        }
        renderUserList(filtered);
    }

    // ─── Chat Switching ──────────────────────────────────────────────────────

    private void switchToChat(String chatKey) {
        currentChat = chatKey;
        if ("GROUP".equals(chatKey)) {
            chatTitleLabel.setText("👥 Group Chat");
        }
        refreshChatPanel();
    }

    private void switchToPrivateChat(String username) {
        currentChat = username;
        chatTitleLabel.setText("💬 " + username);
        refreshChatPanel();

        // Ensure local store exists
        String chatKey = getPrivateChatKey(myUsername, username);
        messageStore.computeIfAbsent(chatKey, k -> new ArrayList<>());

        // Request history and mark as seen
        if (client != null) {
            client.requestHistory(username);
            client.sendSeen(username);
        }
        if (sendBtn != null)
            sendBtn.setEnabled(true);
    }

    private void refreshChatPanel() {
        chatPanel.removeAll();
        String key = currentChatKey();
        List<MessageBubble> bubbles = messageStore.getOrDefault(key, new ArrayList<>());
        for (MessageBubble bubble : bubbles) {
            chatPanel.add(bubble);
            chatPanel.add(Box.createVerticalStrut(4));
        }
        chatPanel.revalidate();
        chatPanel.repaint();
        scrollToBottom();
    }

    // ─── Helpers ─────────────────────────────────────────────────────────────

    private String currentChatKey() {
        if (currentChat == null)
            return null;
        return getPrivateChatKey(myUsername, currentChat);
    }

    private String getPrivateChatKey(String u1, String u2) {
        String[] names = { u1.toLowerCase(), u2.toLowerCase() };
        Arrays.sort(names);
        return names[0] + "_" + names[1];
    }

    private void scrollToBottom() {
        SwingUtilities.invokeLater(() -> {
            JScrollBar bar = chatScroll.getVerticalScrollBar();
            bar.setValue(bar.getMaximum());
        });
    }

    private void performLogout() {
        client.logout();
        dispose();
        new LoginGUI().setVisible(true);
    }

    private void playNotificationSound() {
        // Simple beep using system sound
        try {
            Toolkit.getDefaultToolkit().beep();
        } catch (Exception ignored) {
        }
    }
}

// ═════════════════════════════════════════════════════════════════════════════
// MessageBubble — A single styled message widget
// ═════════════════════════════════════════════════════════════════════════════

/**
 * MessageBubble
 * Renders a single chat message with sender name, content, timestamp,
 * and a right-click context menu for copy/edit/delete.
 */
class MessageBubble extends JPanel {

    private static final Color OWN_BG = new Color(31, 111, 235);
    private static final Color OTHER_BG = new Color(33, 38, 45);
    private static final Color TEXT_COL = new Color(230, 237, 243);
    private static final Color MUTED = new Color(139, 148, 158);

    private Message msg;
    private boolean isOwn;
    private JLabel contentLabel;
    private JLabel metaLabel;

    // Callbacks for context menu actions
    private Runnable onEdit;
    private Runnable onDelete;
    private Runnable onCopy;

    public MessageBubble(Message msg, boolean isOwn) {
        this.msg = msg;
        this.isOwn = isOwn;
        setOpaque(false);
        setLayout(new FlowLayout(isOwn ? FlowLayout.RIGHT : FlowLayout.LEFT, 0, 0));
        setBorder(new EmptyBorder(2, 6, 2, 6));
        buildBubble();
    }

    private void buildBubble() {
        // Inner bubble panel with rounded background
        JPanel bubble = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(isOwn ? OWN_BG : OTHER_BG);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 16, 16);
                g2.dispose();
            }
        };
        bubble.setOpaque(false);
        bubble.setLayout(new BoxLayout(bubble, BoxLayout.Y_AXIS));
        bubble.setBorder(new EmptyBorder(10, 14, 10, 14));

        // Max width = 65% of typical window
        bubble.setMaximumSize(new Dimension(500, Integer.MAX_VALUE));

        // Sender name (only shown for others in group chat)
        if (!isOwn) {
            JLabel senderLabel = new JLabel(msg.getSender());
            senderLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
            senderLabel.setForeground(new Color(88, 166, 255));
            senderLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
            bubble.add(senderLabel);
            bubble.add(Box.createVerticalStrut(4));
        }

        // Message content (HTML for wrapping)
        contentLabel = new JLabel("<html><body style='width:300px'>"
                + escapeHtml(msg.getContent()) + "</body></html>");
        contentLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        contentLabel.setForeground(TEXT_COL);
        contentLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        bubble.add(contentLabel);

        // Timestamp + edited flag
        String meta = msg.getTimestamp();
        if (msg.isEdited())
            meta += "  (edited)";
        metaLabel = new JLabel(meta);
        metaLabel.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        metaLabel.setForeground(MUTED);
        metaLabel.setAlignmentX(isOwn ? Component.RIGHT_ALIGNMENT : Component.LEFT_ALIGNMENT);
        bubble.add(Box.createVerticalStrut(4));
        bubble.add(metaLabel);

        // Right-click menu
        JPopupMenu popup = new JPopupMenu();
        popup.setBackground(new Color(33, 38, 45));

        JMenuItem copyItem = new JMenuItem("📋 Copy");
        JMenuItem editItem = new JMenuItem("✏  Edit");
        JMenuItem delItem = new JMenuItem("🗑 Delete");

        styleMenuItem(copyItem);
        styleMenuItem(editItem);
        styleMenuItem(delItem);

        copyItem.addActionListener(e -> {
            if (onCopy != null)
                onCopy.run();
        });
        editItem.addActionListener(e -> {
            if (onEdit != null)
                onEdit.run();
        });
        delItem.addActionListener(e -> {
            if (onDelete != null)
                onDelete.run();
        });

        popup.add(copyItem);
        if (isOwn) {
            popup.add(editItem);
            popup.add(delItem);
        }

        bubble.addMouseListener(new MouseAdapter() {
            public void mousePressed(MouseEvent e) {
                checkPopup(e);
            }

            public void mouseReleased(MouseEvent e) {
                checkPopup(e);
            }

            private void checkPopup(MouseEvent e) {
                if (e.isPopupTrigger())
                    popup.show(e.getComponent(), e.getX(), e.getY());
            }
        });

        add(bubble);
    }

    private void styleMenuItem(JMenuItem item) {
        item.setBackground(new Color(33, 38, 45));
        item.setForeground(new Color(230, 237, 243));
        item.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        item.setBorderPainted(false);
    }

    /** Updates the displayed content and status from a fresh Message object. */
    public void updateFromMessage(Message updated) {
        this.msg = updated;
        if (updated.isDeleted()) {
            contentLabel.setForeground(MUTED);
            contentLabel.setText("<html><i>[Message deleted]</i></html>");
        } else {
            contentLabel.setForeground(TEXT_COL);
            contentLabel.setText("<html><body style='width:300px'>"
                    + escapeHtml(updated.getContent()) + "</body></html>");
        }
        String meta = updated.getTimestamp();
        if (updated.isEdited())
            meta += "  (edited)";
        if (updated.isDelivered())
            meta += "  • delivered";
        if (updated.isSeen())
            meta += "  • seen";
        metaLabel.setText(meta);
        revalidate();
        repaint();
    }

    private String escapeHtml(String text) {
        return text.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\n", "<br>");
    }

    public void setContextMenuActions(Runnable edit, Runnable delete, Runnable copy) {
        this.onEdit = edit;
        this.onDelete = delete;
        this.onCopy = copy;
    }

    public String getMessageId() {
        return msg.getId();
    }
}
