import javax.swing.*;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;

public class CardPanel extends JPanel {

    private static final int W = 72;
    private static final int H = 104;
    private static final int ARC = 12;

    private final Card card;
    private boolean faceDown;
    private boolean highlight; // gold glow for winner

    // Colours
    private static final Color CARD_BG     = new Color(255, 255, 255);
    private static final Color CARD_SHADOW = new Color(0, 0, 0, 100);
    private static final Color CARD_BORDER = new Color(200, 200, 200);
    private static final Color RED_CLR     = new Color(192, 21, 42);
    private static final Color BLACK_CLR   = new Color(20, 20, 40);
    private static final Color BACK_A      = new Color(139, 0, 0);
    private static final Color BACK_B      = new Color(160, 0, 24);
    private static final Color GOLD_GLOW   = new Color(245, 200, 66, 180);
    private static final Color GOLD_BORDER = new Color(201, 153, 26);

    public CardPanel(Card card, boolean faceDown) {
        this.card = card;
        this.faceDown = faceDown;
        setPreferredSize(new Dimension(W, H));
        setOpaque(false);
    }

    public void setFaceDown(boolean v) { this.faceDown = v; repaint(); }
    public void setHighlight(boolean v) { this.highlight = v; repaint(); }
    public Card getCard() { return card; }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,      RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        // Shadow
        g2.setColor(CARD_SHADOW);
        g2.fill(new RoundRectangle2D.Float(3, 5, W - 4, H - 4, ARC, ARC));

        // Gold glow for winner
        if (highlight) {
            g2.setColor(GOLD_GLOW);
            for (int i = 5; i >= 1; i--) {
                g2.setStroke(new BasicStroke(i * 1.5f));
                g2.draw(new RoundRectangle2D.Float(1, 1, W - 3, H - 3, ARC, ARC));
            }
        }

        RoundRectangle2D shape = new RoundRectangle2D.Float(0, 0, W - 2, H - 2, ARC, ARC);

        if (faceDown) {
            paintBack(g2, shape);
        } else {
            paintFront(g2, shape);
        }
        g2.dispose();
    }

    private void paintBack(Graphics2D g2, RoundRectangle2D shape) {
        // Diagonal stripe pattern (red hatch)
        g2.setClip(shape);
        g2.setColor(BACK_A);
        g2.fill(shape);
        g2.setColor(BACK_B);
        for (int x = -H; x < W + H; x += 12) {
            g2.fillRect(x, 0, 6, H);
        }
        g2.setClip(null);
        // Gold border
        g2.setColor(GOLD_BORDER);
        g2.setStroke(new BasicStroke(2f));
        g2.draw(shape);
        // Inner border
        g2.setColor(new Color(255, 255, 255, 60));
        g2.setStroke(new BasicStroke(1f));
        g2.draw(new RoundRectangle2D.Float(4, 4, W - 10, H - 10, 8, 8));
    }

    private void paintFront(Graphics2D g2, RoundRectangle2D shape) {
        g2.setColor(CARD_BG);
        g2.fill(shape);
        // Subtle top sheen
        GradientPaint sheen = new GradientPaint(0, 0, new Color(255,255,255,80), 0, H/3, new Color(255,255,255,0));
        g2.setPaint(sheen);
        g2.fill(shape);

        g2.setPaint(null);
        g2.setColor(CARD_BORDER);
        g2.setStroke(new BasicStroke(1f));
        g2.draw(shape);

        Color clr = card.isRed() ? RED_CLR : BLACK_CLR;
        String rank = card.rankStr();
        String suit = card.suitStr();

        // Top-left corner
        drawCorner(g2, rank, suit, clr, 5, 5, false);
        // Bottom-right (rotated)
        drawCorner(g2, rank, suit, clr, W - 3, H - 3, true);

        // Centre suit
        g2.setFont(new Font("Serif", Font.BOLD, 28));
        g2.setColor(clr);
        FontMetrics fm = g2.getFontMetrics();
        int sw = fm.stringWidth(suit);
        g2.drawString(suit, (W - 2 - sw) / 2, H / 2 + fm.getAscent() / 2 - 2);
    }

    private void drawCorner(Graphics2D g2, String rank, String suit, Color clr, int x, int y, boolean flip) {
        if (flip) {
            g2.translate(x, y);
            g2.rotate(Math.PI);
            g2.translate(-x, -y);
        }
        g2.setColor(clr);
        g2.setFont(new Font("Serif", Font.BOLD, rank.length() > 1 ? 10 : 12));
        g2.drawString(rank, x, y + 12);
        g2.setFont(new Font("Serif", Font.PLAIN, 11));
        g2.drawString(suit, x, y + 23);
        if (flip) {
            g2.translate(x, y);
            g2.rotate(-Math.PI);
            g2.translate(-x, -y);
        }
    }
}
