package game;

import java.awt.*;
import java.util.Random;

/**
 * Single particle for explosion effects.
 */
public class Particle extends TimedEffect {
    private float x, y;
    private float vx, vy;
    private Color color;
    private static final int DURATION_MS = 600;
    private static final float GRAVITY = 0.15f;
    private static final float DRAG = 0.98f;
    private static final Random random = new Random();

    public Particle(float x, float y, Color color) {
        super(DURATION_MS);
        this.x = x;
        this.y = y;
        this.color = color;

        // Random direction and speed
        float angle = random.nextFloat() * (float) Math.PI * 2;
        float speed = 1.5f + random.nextFloat() * 3.0f; // 1.5 - 4.5 pixels/frame
        this.vx = (float) Math.cos(angle) * speed;
        this.vy = (float) Math.sin(angle) * speed;
    }

    @Override
    public void update() {
        // Apply gravity and drag
        vy += GRAVITY;
        vx *= DRAG;
        vy *= DRAG;

        x += vx;
        y += vy;
    }

    @Override
    public void draw(Graphics g) {
        if (isExpired()) return;

        // Shrink over time
        int size = (int) (4 * (1.0f - getProgress() * 0.5f));
        if (size < 1) size = 1;

        g.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), getAlpha()));
        g.fillOval((int) x - size / 2, (int) y - size / 2, size, size);
    }
}