import javax.swing.*;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;

public class RulesPanel extends JPanel {

    private static final Color PANEL_BG   = new Color(30, 5, 5, 210);
    private static final Color GOLD       = new Color(245, 200, 66);
    private static final Color GOLD_DIM   = new Color(201, 153, 26);
    private static final Color TEXT_WHITE = new Color(240, 230, 220);
    private static final Color TEXT_MUTED = new Color(180, 160, 140);
    private static final Color DIVIDER    = new Color(255, 255, 255, 30);
    private static final Color NUM_BG     = new Color(245, 200, 66, 35);
    private static final Color NUM_BORDER = new Color(245, 200, 66, 80);

    private static final String[][] HANDS = {
        {"1", "Royal Flush",      "A K Q J 10 same suit"},
        {"2", "Straight Flush",   "5 in sequence, same suit"},
        {"3", "Four of a Kind",   "4 cards same rank"},
        {"4", "Full House",       "Three of a kind + pair"},
        {"5", "Flush",            "5 cards same suit"},
        {"6", "Straight",         "5 in sequence, any suit"},
        {"7", "Three of a Kind",  "3 cards same rank"},
        {"8", "Two Pair",         "Two different pairs"},
        {"9", "One Pair",         "2 cards same rank"},
        {"10","High Card",        "Highest card wins"},
    };

    private static final String[][] GUIDE = {
        {"1.", "Deal — receive 2 hole cards"},
        {"2.", "Bet: Call, Raise, Check, or Fold"},
        {"3.", "Flop: 3 community cards dealt"},
        {"4.", "Turn: 1 more card revealed"},
        {"5.", "River: final card revealed"},
        {"6.", "Showdown — best 5-card wins"},
    };

    public RulesPanel() {
        setPreferredSize(new Dimension(230, 0));
        setOpaque(false);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,      RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        int w = getWidth(), h = getHeight();
        RoundRectangle2D bg = new RoundRectangle2D.Float(4, 4, w - 8, h - 8, 18, 18);

        // Background
        g2.setColor(PANEL_BG);
        g2.fill(bg);

        // Top gold accent border
        g2.setColor(GOLD_DIM);
        g2.setStroke(new BasicStroke(2f));
        g2.draw(new RoundRectangle2D.Float(4, 4, w - 8, 0, 18, 18));
        g2.setStroke(new BasicStroke(1f));
        g2.setColor(new Color(255, 255, 255, 30));
        g2.draw(bg);

        int y = 22;

        // Title
        g2.setFont(new Font("Serif", Font.BOLD, 15));
        g2.setColor(GOLD);
        String title = "\u2665  Hand Rankings";
        g2.drawString(title, 16, y);
        y += 6;

        // Title underline
        g2.setColor(new Color(245, 200, 66, 60));
        g2.setStroke(new BasicStroke(1f));
        g2.drawLine(14, y, w - 14, y);
        y += 12;

        // Hand rows
        for (String[] hand : HANDS) {
            String num = hand[0], name = hand[1], desc = hand[2];

            // Number badge
            g2.setColor(NUM_BG);
            g2.fillOval(14, y - 10, 18, 18);
            g2.setColor(NUM_BORDER);
            g2.setStroke(new BasicStroke(0.8f));
            g2.drawOval(14, y - 10, 18, 18);
            g2.setFont(new Font("SansSerif", Font.BOLD, 9));
            g2.setColor(GOLD);
            int nx = num.length() > 1 ? 16 : 20;
            g2.drawString(num, nx, y + 2);

            // Hand name
            g2.setFont(new Font("Serif", Font.BOLD, 12));
            g2.setColor(TEXT_WHITE);
            g2.drawString(name, 38, y + 1);

            // Hand desc
            g2.setFont(new Font("SansSerif", Font.ITALIC, 9));
            g2.setColor(TEXT_MUTED);
            g2.drawString(desc, 38, y + 12);

            y += 26;

            // Divider
            g2.setColor(DIVIDER);
            g2.setStroke(new BasicStroke(0.5f));
            g2.drawLine(14, y - 5, w - 14, y - 5);
        }

        y += 4;

        // Section title: How To Play
        g2.setFont(new Font("Serif", Font.BOLD, 13));
        g2.setColor(GOLD);
        g2.drawString("How To Play", 16, y);
        y += 8;
        g2.setColor(new Color(245, 200, 66, 50));
        g2.setStroke(new BasicStroke(1f));
        g2.drawLine(14, y, w - 14, y);
        y += 12;

        for (String[] step : GUIDE) {
            g2.setFont(new Font("SansSerif", Font.BOLD, 9));
            g2.setColor(GOLD_DIM);
            g2.drawString(step[0], 16, y);
            g2.setFont(new Font("SansSerif", Font.PLAIN, 9));
            g2.setColor(TEXT_MUTED);
            g2.drawString(step[1], 30, y);
            y += 14;
        }

        // Ante note
        y += 4;
        g2.setColor(DIVIDER);
        g2.setStroke(new BasicStroke(0.5f));
        g2.drawLine(14, y, w - 14, y);
        y += 12;
        g2.setFont(new Font("SansSerif", Font.BOLD, 9));
        g2.setColor(GOLD_DIM);
        g2.drawString("Ante: $20 per hand", 16, y);
        y += 13;
        g2.setFont(new Font("SansSerif", Font.PLAIN, 9));
        g2.setColor(TEXT_MUTED);
        g2.drawString("Check: free if no raise yet", 16, y);
        y += 13;
        g2.drawString("Raise: use slider to set amount", 16, y);

        g2.dispose();
    }
}
