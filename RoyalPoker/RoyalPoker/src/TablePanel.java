import javax.swing.*;
import java.awt.*;
import java.awt.geom.*;

public class TablePanel extends JPanel {

    private static final Color FELT_CENTER = new Color(13, 99, 56);
    private static final Color FELT_EDGE   = new Color(6, 45, 26);
    private static final Color GOLD_LIGHT  = new Color(245, 200, 66, 60);
    private static final Color GOLD_BORDER = new Color(201, 153, 26);
    private static final Color SHEEN       = new Color(255, 255, 255, 18);

    public TablePanel() {
        setOpaque(false);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int w = getWidth(), h = getHeight();
        RoundRectangle2D shape = new RoundRectangle2D.Float(4, 4, w - 8, h - 8, 28, 28);

        // Felt radial gradient
        RadialGradientPaint felt = new RadialGradientPaint(
            new Point(w / 2, (int)(h * 0.42f)),
            Math.max(w, h) * 0.7f,
            new float[]{0f, 1f},
            new Color[]{FELT_CENTER, FELT_EDGE}
        );
        g2.setPaint(felt);
        g2.fill(shape);

        // Top sheen
        g2.setPaint(new GradientPaint(0, 4, SHEEN, 0, h / 3, new Color(255,255,255,0)));
        g2.fill(shape);

        // Gold outer border
        g2.setColor(GOLD_BORDER);
        g2.setStroke(new BasicStroke(3f));
        g2.draw(shape);

        // Soft inner glow line
        g2.setColor(GOLD_LIGHT);
        g2.setStroke(new BasicStroke(6f));
        g2.draw(shape);

        g2.dispose();
    }
}
