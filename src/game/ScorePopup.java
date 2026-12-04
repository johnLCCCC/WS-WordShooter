package game;

import java.awt.*;

/**
 * Floating score popup that appears when an enemy is destroyed.
 * Fades out and moves upward over time.
 */
public class ScorePopup {
    private float x, y;
    private int points;
    private long spawnTime;
    private static final int DURATION_MS = 800; // How long popup stays visible
    private static final float RISE_SPEED = 0.8f; // Pixels per frame upward
    private static final Font POPUP_FONT = new Font("Monospaced", Font.BOLD, 20);

    public ScorePopup(float x, float y, int points) {
        this.x = x;
        this.y = y;
        this.points = points;
        this.spawnTime = System.currentTimeMillis();
    }

    public void update() {
        // Move upward
        y -= RISE_SPEED;
    }

    public boolean isExpired() {
        return System.currentTimeMillis() - spawnTime > DURATION_MS;
    }

    public void draw(Graphics g) {
        if (isExpired()) return;

        long elapsed = System.currentTimeMillis() - spawnTime;
        float progress = (float) elapsed / DURATION_MS;

        // Fade out
        int alpha = (int) (255 * (1.0f - progress));
        if (alpha < 0) alpha = 0;
        if (alpha > 255) alpha = 255;

        // Scale up slightly then down (pop effect)
        float scale = 1.0f + 0.3f * (1.0f - progress);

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