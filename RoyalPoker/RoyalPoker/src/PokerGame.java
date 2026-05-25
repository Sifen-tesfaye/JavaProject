import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;
import java.util.*;
import java.util.List;
import java.util.Timer;

public class PokerGame extends JFrame {

    // ── Colours ──────────────────────────────────────────────────────────────
    private static final Color BG_A        = new Color(107,  0, 16);
    private static final Color BG_B        = new Color(160,  0, 24);
    private static final Color BG_C        = new Color(200,  0, 30);
    private static final Color GOLD        = new Color(245, 200,  66);
    private static final Color GOLD_DARK   = new Color(180, 130,  10);
    private static final Color WHITE       = new Color(255, 255, 255);
    private static final Color WHITE_DIM   = new Color(255, 255, 255, 180);
    private static final Color FELT_LABEL  = new Color(255, 255, 255,  90);

    private static final Color BTN_DEAL_A  = new Color(245, 200, 66);
    private static final Color BTN_DEAL_B  = new Color(200, 140,  5);
    private static final Color BTN_CALL_A  = new Color( 26, 122, 58);
    private static final Color BTN_CALL_B  = new Color( 15,  72, 35);
    private static final Color BTN_FOLD_A  = new Color( 90, 16,  16);
    private static final Color BTN_FOLD_B  = new Color( 55,  5,   5);
    private static final Color BTN_RAISE_A = new Color( 26, 42, 140);
    private static final Color BTN_RAISE_B = new Color( 15, 25,  85);
    private static final Color BTN_CHECK_A = new Color( 60, 60,  60);
    private static final Color BTN_CHECK_B = new Color( 30, 30,  30);

    // ── Game state ───────────────────────────────────────────────────────────
    private Deck deck;
    private final List<Card> playerHand  = new ArrayList<>();
    private final List<Card> dealerHand  = new ArrayList<>();
    private final List<Card> community   = new ArrayList<>();

    private int pot          = 0;
    private int playerChips  = 1000;
    private int dealerChips  = 1000;

    enum Phase { PREGAME, PREFLOP, FLOP, TURN, RIVER, SHOWDOWN }
    private Phase phase = Phase.PREGAME;

    // ── UI ───────────────────────────────────────────────────────────────────
    private JPanel  dealerCardRow, communityCardRow, playerCardRow;
    private JLabel  potLabel, phaseLabel, chipsLabel, statusLabel;
    private JButton btnDeal, btnCall, btnCheck, btnRaise, btnFold;
    private JSlider raiseSlider;
    private JLabel  raiseValueLabel;

    // card panels for highlighting
    private final List<CardPanel> playerCardPanels  = new ArrayList<>();
    private final List<CardPanel> dealerCardPanels  = new ArrayList<>();
    private final List<CardPanel> communityPanels   = new ArrayList<>();

    // ─────────────────────────────────────────────────────────────────────────
    public PokerGame() {
        setTitle("Royal Poker");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setResizable(false);

        JPanel root = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                paintBackground(g);
            }
        };
        root.setLayout(new BorderLayout(14, 0));
        root.setBorder(BorderFactory.createEmptyBorder(18, 18, 18, 18));
        setContentPane(root);

        root.add(buildTableArea(), BorderLayout.CENTER);
        root.add(new RulesPanel(),  BorderLayout.EAST);

        pack();
        setLocationRelativeTo(null);
        updateButtons();
    }

    // ── Background ───────────────────────────────────────────────────────────
    private void paintBackground(Graphics g) {
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int w = getWidth(), h = getHeight();

        // Base gradient
        GradientPaint gp = new GradientPaint(0, 0, BG_A, w, h, BG_B);
        g2.setPaint(gp);
        g2.fillRect(0, 0, w, h);

        // Diagonal shimmer lines
        g2.setColor(new Color(255, 255, 255, 12));
        g2.setStroke(new BasicStroke(1f));
        for (int x = -h; x < w + h; x += 30) {
            g2.drawLine(x, 0, x + h, h);
        }

        // Top sheen blob
        RadialGradientPaint sheen = new RadialGradientPaint(
            new Point((int)(w * 0.25f), (int)(h * 0.12f)),
            (int)(w * 0.45f),
            new float[]{0f, 1f},
            new Color[]{new Color(255,255,255,25), new Color(255,255,255,0)}
        );
        g2.setPaint(sheen);
        g2.fillRect(0, 0, w, h);
    }

    // ── Table area ───────────────────────────────────────────────────────────
    private JPanel buildTableArea() {
        TablePanel table = new TablePanel();
        table.setLayout(new BorderLayout(0, 0));

        JPanel inner = new JPanel();
        inner.setLayout(new BoxLayout(inner, BoxLayout.Y_AXIS));
        inner.setOpaque(false);
        inner.setBorder(BorderFactory.createEmptyBorder(18, 18, 12, 18));
        table.add(inner, BorderLayout.CENTER);

        // Dealer zone
        inner.add(makeZoneLabel("Opponent"));
        dealerCardRow = makeCardRow();
        inner.add(wrapRow(dealerCardRow, false));
        inner.add(Box.createVerticalStrut(10));

        // Info bar
        inner.add(buildInfoBar());
        inner.add(Box.createVerticalStrut(8));

        // Community zone
        inner.add(makeZoneLabel("Community Cards"));
        communityCardRow = makeCardRow();
        inner.add(wrapCommunityRow(communityCardRow));
        inner.add(Box.createVerticalStrut(6));

        // Status message
        statusLabel = new JLabel("Press Deal to start a new hand!", SwingConstants.CENTER);
        statusLabel.setFont(new Font("Serif", Font.ITALIC, 14));
        statusLabel.setForeground(WHITE_DIM);
        statusLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        statusLabel.setBorder(BorderFactory.createEmptyBorder(4, 0, 4, 0));
        inner.add(statusLabel);

        // Player zone
        inner.add(makeZoneLabel("Your Hand"));
        playerCardRow = makeCardRow();
        inner.add(wrapRow(playerCardRow, true));
        inner.add(Box.createVerticalStrut(12));

        // Buttons
        inner.add(buildActionPanel());

        return table;
    }

    private JLabel makeZoneLabel(String text) {
        JLabel lbl = new JLabel(text.toUpperCase(), SwingConstants.CENTER);
        lbl.setFont(new Font("SansSerif", Font.PLAIN, 9));
        lbl.setForeground(FELT_LABEL);
        lbl.setAlignmentX(Component.CENTER_ALIGNMENT);
        lbl.setBorder(BorderFactory.createEmptyBorder(0, 0, 3, 0));
        return lbl;
    }

    private JPanel makeCardRow() {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 0));
        p.setOpaque(false);
        p.setPreferredSize(new Dimension(500, 115));
        addEmptyPlaceholder(p);
        return p;
    }

    private void addEmptyPlaceholder(JPanel p) {
        JLabel lbl = new JLabel("─", SwingConstants.CENTER);
        lbl.setForeground(new Color(255, 255, 255, 40));
        p.add(lbl);
    }

    private JPanel wrapRow(JPanel row, boolean gold) {
        JPanel wrap = new JPanel(new FlowLayout(FlowLayout.CENTER));
        wrap.setOpaque(false);
        wrap.add(row);
        return wrap;
    }

    private JPanel wrapCommunityRow(JPanel row) {
        JPanel wrap = new JPanel(new FlowLayout(FlowLayout.CENTER));
        wrap.setOpaque(false);
        wrap.setBorder(new RoundedBorder(new Color(255,255,255,30), 10));
        wrap.add(row);
        return wrap;
    }

    // ── Info bar ─────────────────────────────────────────────────────────────
    private JPanel buildInfoBar() {
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.CENTER, 14, 0));
        bar.setOpaque(false);

        potLabel   = makePillLabel("Pot: $0",       GOLD,      new Color(0,0,0,120));
        phaseLabel = makePillLabel("Pre-Game",       WHITE_DIM, new Color(255,255,255,25));
        chipsLabel = makePillLabel("Chips: $1000",   WHITE_DIM, new Color(0,0,0,80));

        bar.add(potLabel);
        bar.add(phaseLabel);
        bar.add(chipsLabel);
        return bar;
    }

    private JLabel makePillLabel(String text, Color fg, Color bg) {
        JLabel lbl = new JLabel(text, SwingConstants.CENTER) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getBackground());
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), getHeight(), getHeight());
                g2.setColor(GOLD_DARK);
                g2.setStroke(new BasicStroke(1f));
                g2.drawRoundRect(0, 0, getWidth()-1, getHeight()-1, getHeight(), getHeight());
                super.paintComponent(g);
            }
        };
        lbl.setFont(new Font("Serif", Font.BOLD, 13));
        lbl.setForeground(fg);
        lbl.setBackground(bg);
        lbl.setOpaque(false);
        lbl.setBorder(BorderFactory.createEmptyBorder(4, 14, 4, 14));
        return lbl;
    }

    // ── Action panel ─────────────────────────────────────────────────────────
    private JPanel buildActionPanel() {
        JPanel wrap = new JPanel();
        wrap.setLayout(new BoxLayout(wrap, BoxLayout.Y_AXIS));
        wrap.setOpaque(false);

        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 0));
        btnRow.setOpaque(false);

        btnDeal  = makeBtn("Deal Hand",  BTN_DEAL_A,  BTN_DEAL_B,  new Color(58,30,0));
        btnCall  = makeBtn("Call $20",   BTN_CALL_A,  BTN_CALL_B,  new Color(160,255,190));
        btnCheck = makeBtn("Check",      BTN_CHECK_A, BTN_CHECK_B, new Color(200,200,200));
        btnRaise = makeBtn("Raise",      BTN_RAISE_A, BTN_RAISE_B, new Color(160,175,255));
        btnFold  = makeBtn("Fold",       BTN_FOLD_A,  BTN_FOLD_B,  new Color(255,160,160));

        btnDeal .addActionListener(e -> startHand());
        btnCall .addActionListener(e -> doCall());
        btnCheck.addActionListener(e -> doCheck());
        btnRaise.addActionListener(e -> doRaise());
        btnFold .addActionListener(e -> doFold());

        btnRow.add(btnDeal);
        btnRow.add(btnCall);
        btnRow.add(btnCheck);
        btnRow.add(btnRaise);
        btnRow.add(btnFold);

        // Raise slider row
        JPanel sliderRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 0));
        sliderRow.setOpaque(false);

        JLabel lbl = new JLabel("Raise:");
        lbl.setFont(new Font("SansSerif", Font.PLAIN, 11));
        lbl.setForeground(new Color(255,255,255,150));

        raiseSlider = new JSlider(20, 200, 40);
        raiseSlider.setMajorTickSpacing(20);
        raiseSlider.setOpaque(false);
        raiseSlider.setForeground(GOLD);
        raiseSlider.setPreferredSize(new Dimension(130, 28));

        raiseValueLabel = new JLabel("$40");
        raiseValueLabel.setFont(new Font("Serif", Font.BOLD, 13));
        raiseValueLabel.setForeground(GOLD);

        raiseSlider.addChangeListener(e ->
            raiseValueLabel.setText("$" + raiseSlider.getValue()));

        sliderRow.add(lbl);
        sliderRow.add(raiseSlider);
        sliderRow.add(raiseValueLabel);

        wrap.add(btnRow);
        wrap.add(Box.createVerticalStrut(6));
        wrap.add(sliderRow);
        return wrap;
    }

    private JButton makeBtn(String text, Color ca, Color cb, Color fg) {
        JButton btn = new JButton(text) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                boolean over = getModel().isRollover();
                boolean pressed = getModel().isPressed();
                GradientPaint gp = new GradientPaint(0, 0,
                    pressed ? cb : (over ? ca.brighter() : ca),
                    0, getHeight(), cb);
                g2.setPaint(gp);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), getHeight(), getHeight());
                // Sheen
                g2.setColor(new Color(255,255,255, over ? 50 : 30));
                g2.fillRoundRect(2, 2, getWidth()-4, getHeight()/2, getHeight()-4, getHeight()-4);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        btn.setFont(new Font("Serif", Font.BOLD, 12));
        btn.setForeground(fg);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setContentAreaFilled(false);
        btn.setOpaque(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setPreferredSize(new Dimension(96, 34));
        btn.setEnabled(false);
        return btn;
    }

    // ── Game Logic ────────────────────────────────────────────────────────────
    private void startHand() {
        if (playerChips < 20) {
            setStatus("Not enough chips! Restart to play again.", false);
            return;
        }
        deck = new Deck();
        playerHand.clear(); dealerHand.clear(); community.clear();
        playerCardPanels.clear(); dealerCardPanels.clear(); communityPanels.clear();

        playerHand.add(deck.deal()); playerHand.add(deck.deal());
        dealerHand.add(deck.deal()); dealerHand.add(deck.deal());

        pot = 40;
        playerChips -= 20;
        dealerChips -= 20;

        phase = Phase.PREFLOP;
        updateInfoBar();
        renderDealer(true);
        renderPlayer();
        renderCommunity();
        setStatus("Your move — Call, Raise, or Fold.", false);
        updateButtons();
        btnCall.setText("Call $20");
    }

    private void advancePhase() {
        SwingUtilities.invokeLater(() -> {
            if (phase == Phase.PREFLOP) {
                community.add(deck.deal());
                community.add(deck.deal());
                community.add(deck.deal());
                phase = Phase.FLOP;
                renderCommunity();
                setStatus("Flop dealt — your move.", false);
            } else if (phase == Phase.FLOP) {
                community.add(deck.deal());
                phase = Phase.TURN;
                renderCommunity();
                setStatus("Turn dealt — your move.", false);
            } else if (phase == Phase.TURN) {
                community.add(deck.deal());
                phase = Phase.RIVER;
                renderCommunity();
                setStatus("River dealt — final move!", false);
            } else if (phase == Phase.RIVER) {
                doShowdown();
                return;
            }
            btnCall.setText("Call $20");
            updateInfoBar();
            updateButtons();
        });
    }

    private void doCall() {
        int amount = 20;
        if (playerChips < amount) { setStatus("Not enough chips to call!", false); return; }
        playerChips -= amount;
        pot += amount * 2;
        updateInfoBar();
        setStatus("You called. Opponent checks.", false);
        disableAllActions();
        schedule(700, this::advancePhase);
    }

    private void doCheck() {
        setStatus("You check. Opponent checks.", false);
        disableAllActions();
        schedule(700, this::advancePhase);
    }

    private void doRaise() {
        int amount = raiseSlider.getValue();
        if (playerChips < amount) { setStatus("Not enough chips to raise!", false); return; }
        playerChips -= amount;
        pot += amount + (int)(amount * 0.55);
        updateInfoBar();
        setStatus("You raised $" + amount + ". Opponent calls.", false);
        disableAllActions();
        schedule(900, this::advancePhase);
    }

    private void doFold() {
        dealerChips += pot;
        pot = 0;
        phase = Phase.PREGAME;
        updateInfoBar();
        renderDealer(false);
        setStatus("You folded. Opponent wins the pot.", false);
        disableAllActions();
        btnDeal.setEnabled(true);
        showResultDialog("Opponent Wins", "You folded — better luck next time!");
    }

    private void doShowdown() {
        phase = Phase.SHOWDOWN;
        renderDealer(false); // reveal

        List<Card> playerAll = new ArrayList<>(playerHand);
        playerAll.addAll(community);
        List<Card> dealerAll = new ArrayList<>(dealerHand);
        dealerAll.addAll(community);

        int pScore = HandEvaluator.score(playerAll);
        int dScore = HandEvaluator.score(dealerAll);
        String pName = HandEvaluator.name(pScore);
        String dName = HandEvaluator.name(dScore);

        schedule(500, () -> SwingUtilities.invokeLater(() -> {
            if (pScore > dScore) {
                playerChips += pot;
                pot = 0;
                highlightCards(playerCardPanels);
                setStatus("You win with " + pName + "!", true);
                showResultDialog("🏆 You Win!", pName);
            } else if (dScore > pScore) {
                dealerChips += pot;
                pot = 0;
                highlightCards(dealerCardPanels);
                setStatus("Opponent wins with " + dName + ".", false);
                showResultDialog("Opponent Wins", dName);
            } else {
                playerChips += pot / 2;
                dealerChips += pot / 2;
                pot = 0;
                setStatus("Split pot — tie with " + pName + "!", false);
                showResultDialog("Split Pot!", "Tie — " + pName);
            }
            updateInfoBar();
            disableAllActions();
            btnDeal.setEnabled(true);
        }));
    }

    // ── Rendering ─────────────────────────────────────────────────────────────
    private void renderPlayer() {
        playerCardRow.removeAll();
        playerCardPanels.clear();
        for (Card c : playerHand) {
            CardPanel cp = new CardPanel(c, false);
            playerCardPanels.add(cp);
            playerCardRow.add(cp);
        }
        playerCardRow.revalidate(); playerCardRow.repaint();
    }

    private void renderDealer(boolean faceDown) {
        dealerCardRow.removeAll();
        dealerCardPanels.clear();
        for (Card c : dealerHand) {
            CardPanel cp = new CardPanel(c, faceDown);
            dealerCardPanels.add(cp);
            dealerCardRow.add(cp);
        }
        dealerCardRow.revalidate(); dealerCardRow.repaint();
    }

    private void renderCommunity() {
        communityCardRow.removeAll();
        communityPanels.clear();
        if (community.isEmpty()) {
            addEmptyPlaceholder(communityCardRow);
        } else {
            for (Card c : community) {
                CardPanel cp = new CardPanel(c, false);
                communityPanels.add(cp);
                communityCardRow.add(cp);
            }
        }
        communityCardRow.revalidate(); communityCardRow.repaint();
    }

    private void highlightCards(List<CardPanel> panels) {
        for (CardPanel cp : panels) cp.setHighlight(true);
    }

    // ── UI helpers ────────────────────────────────────────────────────────────
    private void updateInfoBar() {
        potLabel  .setText("Pot: $" + pot);
        chipsLabel.setText("Chips: $" + playerChips);
        phaseLabel.setText(phase.toString().charAt(0)
            + phase.toString().substring(1).toLowerCase().replace('_', ' '));
    }

    private void setStatus(String msg, boolean winner) {
        statusLabel.setText(msg);
        if (winner) {
            statusLabel.setFont(new Font("Serif", Font.BOLD, 15));
            statusLabel.setForeground(GOLD);
        } else {
            statusLabel.setFont(new Font("Serif", Font.ITALIC, 14));
            statusLabel.setForeground(WHITE_DIM);
        }
    }

    private void updateButtons() {
        boolean inHand = phase != Phase.PREGAME && phase != Phase.SHOWDOWN;
        btnDeal .setEnabled(phase == Phase.PREGAME || phase == Phase.SHOWDOWN);
        btnCall .setEnabled(inHand);
        btnCheck.setEnabled(inHand);
        btnRaise.setEnabled(inHand);
        btnFold .setEnabled(inHand);
    }

    private void disableAllActions() {
        btnDeal.setEnabled(false); btnCall.setEnabled(false);
        btnCheck.setEnabled(false); btnRaise.setEnabled(false);
        btnFold.setEnabled(false);
    }

    private void showResultDialog(String title, String detail) {
        schedule(300, () -> SwingUtilities.invokeLater(() -> {
            JDialog dlg = new JDialog(this, title, true);
            dlg.setUndecorated(true);
            JPanel p = new JPanel() {
                @Override protected void paintComponent(Graphics g) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    g2.setColor(new Color(25, 5, 0, 240));
                    g2.fillRoundRect(0, 0, getWidth(), getHeight(), 20, 20);
                    g2.setColor(GOLD_DARK);
                    g2.setStroke(new BasicStroke(2f));
                    g2.drawRoundRect(1, 1, getWidth()-2, getHeight()-2, 20, 20);
                    g2.dispose();
                }
            };
            p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
            p.setOpaque(false);
            p.setBorder(BorderFactory.createEmptyBorder(22, 36, 22, 36));

            JLabel titleLbl = new JLabel(title, SwingConstants.CENTER);
            titleLbl.setFont(new Font("Serif", Font.BOLD, 22));
            titleLbl.setForeground(GOLD);
            titleLbl.setAlignmentX(Component.CENTER_ALIGNMENT);

            JLabel detailLbl = new JLabel(detail, SwingConstants.CENTER);
            detailLbl.setFont(new Font("Serif", Font.ITALIC, 14));
            detailLbl.setForeground(WHITE_DIM);
            detailLbl.setAlignmentX(Component.CENTER_ALIGNMENT);
            detailLbl.setBorder(BorderFactory.createEmptyBorder(6, 0, 16, 0));

            JButton close = makeBtn("Continue", BTN_DEAL_A, BTN_DEAL_B, new Color(50,30,0));
            close.setAlignmentX(Component.CENTER_ALIGNMENT);
            close.setEnabled(true);
            close.addActionListener(e -> dlg.dispose());

            p.add(titleLbl);
            p.add(detailLbl);
            p.add(close);
            dlg.setContentPane(p);
            dlg.pack();
            dlg.setLocationRelativeTo(this);
            dlg.setVisible(true);
        }));
    }

    private void schedule(long delayMs, Runnable r) {
        new Timer().schedule(new TimerTask() {
            public void run() { r.run(); }
        }, delayMs);
    }

    // ── Rounded border helper ────────────────────────────────────────────────
    static class RoundedBorder extends AbstractBorder {
        private final Color color;
        private final int radius;
        RoundedBorder(Color c, int r) { this.color = c; this.radius = r; }
        @Override public void paintBorder(Component c, Graphics g, int x, int y, int w, int h) {
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(color);
            g2.setStroke(new BasicStroke(1f));
            g2.drawRoundRect(x, y, w-1, h-1, radius, radius);
        }
        @Override public Insets getBorderInsets(Component c) { return new Insets(4,4,4,4); }
    }

    // ── Main ──────────────────────────────────────────────────────────────────
    public static void main(String[] args) {
        // Use system look and feel so Swing renders cleanly
        try { UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName()); }
        catch (Exception ignored) {}

        SwingUtilities.invokeLater(() -> new PokerGame().setVisible(true));
    }
}
