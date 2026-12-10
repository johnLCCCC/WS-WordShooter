package game;

import java.awt.*;

public class LaserShot extends TimedEffect {
    private float x1, y1;  // Start (plane center)
    private float x2, y2;  // End (enemy center)
    private static final int DURATION = 180; // ms - travel + fade time
    private static final int WIDTH = 3;      // 2-4px range

    public LaserShot(float startX, float startY, float endX, float endY) {
        super(DURATION);
        this.x1 = startX;
        this.y1 = startY;
        this.x2 = endX;
        this.y2 = endY;
    }

    @Override
    public void draw(Graphics g) {
        if (isExpired()) return;

        Graphics2D g2d = (Graphics2D) g.create();

        // Calculate progress (0.0 to 1.0)
        float progress = getProgress();

        // Interpolate end point for traveling effect
        float currentX = x1 + (x2 - x1) * progress;
        float currentY = y1 + (y2 - y1) * progress;

        int alpha = getAlpha();

        // Cyan color with alpha
        g2d.setColor(new Color(0, 255, 255, alpha));
        g2d.setStroke(new BasicStroke(WIDTH, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

        // Draw laser line from plane to current position
        g2d.drawLine((int)x1, (int)y1, (int)currentX, (int)currentY);

        // Optional: small glow at tip
        if (progress > 0.3f) {
            g2d.setColor(new Color(200, 255, 255, alpha));
            g2d.fillOval((int)currentX - 4, (int)currentY - 4, 8, 8);
        }

        g2d.dispose();
    }
}