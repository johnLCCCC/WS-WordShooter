package game;

import java.awt.*;

public abstract class Enemy {
    protected String word;
    protected int x, y;
    protected int typed = 0;
    protected double swayOffset = 0;
    protected double swayDirection = 1;

    // Cache font to avoid creating new object every frame
    private static final Font ENEMY_FONT = new Font("Monospaced", Font.BOLD, 22);

    public Enemy(String word, int x) {
        this.word = word;
        this.x = x;
        this.y = 0;
    }

    // Template method - subclasses define speed
    public final void move() {
        y += getSpeed();
        // Sway behavior for HUSH - override in subclass if needed
        updateSway();
    }

    // Sway logic - base does nothing, HUSH overrides
    protected void updateSway() {
        // Base implementation: no sway
    }

    // Template method - subclasses define word
    public final void draw(Graphics g) {
        draw(g, false);
    }

    public final void draw(Graphics g, boolean isActive) {
        if (isDestroyed()) return;

        g.setFont(ENEMY_FONT);
        FontMetrics fm = g.getFontMetrics();

        // Draw typed portion in enemy's color
        if (typed > 0) {
            g.setColor(getColor());
            g.drawString(word.substring(0, typed), x, y);
        }

        // Draw remaining portion in white
        if (typed < word.length()) {
            g.setColor(Color.WHITE);
            int typedWidth = (typed > 0) ? fm.stringWidth(word.substring(0, typed)) : 0;
            g.drawString(word.substring(typed), x + typedWidth, y);
        }

        // Active target highlight: enemy's color underline
        if (isActive) {
            g.setColor(getColor());
            int fullWidth = fm.stringWidth(word);
            g.drawLine(x, y + 3, x + fullWidth, y + 3);
        }
    }

    public final void type(char c) {
        if (typed < word.length() && word.charAt(typed) == c) {
            typed++;
        }
    }

    public final boolean isDestroyed() {
        return typed == word.length();
    }

    public final int getY() { return y; }
    public final int getX() { return x; }
    public final String getWord() { return word; }
    public final int getTypedCount() { return typed; }

    // Abstract methods - subclasses MUST implement
    protected abstract double getSpeed();
    protected abstract Color getColor();
    protected abstract int getScorePerLetter();
    protected abstract String[] getWordPool();
}