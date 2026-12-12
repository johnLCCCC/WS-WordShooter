package game;

import java.awt.*;

/**
 * Floating score popup that appears when an enemy is destroyed.
 * Fades out and moves upward over time.
 */
public class ScorePopup extends TimedEffect {
    private float x, y;
    private int points;
    private static final int DURATION_MS = 800; // How long popup stays visible
    private static final float RISE_SPEED = 0.8f; // Pixels per frame upward
    private static final Font POPUP_FONT = new Font("Monospaced", Font.BOLD, 20);

    public ScorePopup(float x, float y, int points) {
        super(DURATION_MS);
        this.x = x;
        this.y = y;
        this.points = points;
    }

    @Override
    public void update() {
        // Move upward
        y -= RISE_SPEED;
    }

    @Override
    public void draw(Graphics g) {
        if (isExpired()) return;

        int alpha = getAlpha();   // fades out over time

        g.setFont(POPUP_FONT);
        FontMetrics fm = g.getFontMetrics();

        String text = "+" + points;
        int textWidth = fm.stringWidth(text);

        // White text with black outline for visibility
        Graphics2D g2d = (Graphics2D) g.create();
        g2d.setColor(new Color(0, 0, 0, alpha));
        g2d.drawString(text, (int) x - textWidth / 2 + 1, (int) y + 1);
        g2d.drawString(text, (int) x - textWidth / 2 - 1, (int) y - 1);
        g2d.drawString(text, (int) x - textWidth / 2 + 1, (int) y - 1);
        g2d.drawString(text, (int) x - textWidth / 2 - 1, (int) y + 1);

        g2d.setColor(new Color(255, 255, 100, alpha)); // Gold/yellow color
        g2d.drawString(text, (int) x - textWidth / 2, (int) y);
        g2d.dispose();
    }
}