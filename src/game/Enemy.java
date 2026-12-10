package game;

import java.awt.*;

public abstract class Enemy {
    private String word;
    private double x, y;
    private int typed = 0;

    protected double swayOffset = 0;
    protected double swayDirection = 1;
    private double speedMultiplier = 1.0;

    // Keystroke flash feedback (per-enemy)
    private long flashStartTime = 0;
    private boolean flashCorrect = false;
    private static final int FLASH_DURATION_MS = 100;

    // Cache font to avoid creating new object every frame
    private static final Font ENEMY_FONT = new Font("Monospaced", Font.BOLD, 22);

    public Enemy(String word, int x) {
        this.word = word;
        this.x = x;
        this.y = 0;
    }

    protected final void moveHorizontally(double amount) {
    x += amount;

    if (x < 20) {
        x = 20;
    }

    if (x > GamePanel.WIDTH - 20) {
        x = GamePanel.WIDTH - 20;
    }
}

    // Template method - subclasses define speed
    public final void move() {
        y += getSpeed() * speedMultiplier;
        // Sway behavior for MOVING - override in subclass if needed
        updateSway();
    }

    // Sway logic - base does nothing, MOVING overrides
    protected void updateSway() {
        // Base implementation: no sway
    }

    public final void draw(Graphics g, boolean isActive) {
        if (isDestroyed()) return;

        int x = getX();
        int y = getY();

        g.setFont(ENEMY_FONT);
        FontMetrics fm = g.getFontMetrics();

        // Check if flash is active
        boolean flashActive = flashStartTime != 0;
        if (flashActive) {
            long elapsed = System.currentTimeMillis() - flashStartTime;
            if (elapsed >= FLASH_DURATION_MS) {
                flashStartTime = 0; // Expire flash
                flashActive = false;
            }
        }

        // Draw typed portion in enemy's color
        if (typed > 0) {
            Color typedColor = getColor();
            if (flashActive) {
                typedColor = flashCorrect ? new Color(0, 255, 0) : new Color(255, 0, 0);
            }
            g.setColor(typedColor);
            g.drawString(word.substring(0, typed), x, y);
        }

        // Draw remaining portion in white (or flash color for next letter)
        if (typed < word.length()) {
            if (flashActive && typed < word.length()) {
                // Flash the next character
                g.setColor(flashCorrect ? new Color(0, 255, 0) : new Color(255, 0, 0));
                g.drawString(word.substring(typed, typed + 1), x + (typed > 0 ? fm.stringWidth(word.substring(0, typed)) : 0), y);

                // Rest of word in white
                g.setColor(Color.WHITE);
                int nextCharWidth = fm.stringWidth(word.substring(typed, typed + 1));
                int typedWidth = (typed > 0) ? fm.stringWidth(word.substring(0, typed)) : 0;
                if (typed + 1 < word.length()) {
                    g.drawString(word.substring(typed + 1), x + typedWidth + nextCharWidth, y);
                }
            } else {
                g.setColor(Color.WHITE);
                int typedWidth = (typed > 0) ? fm.stringWidth(word.substring(0, typed)) : 0;
                g.drawString(word.substring(typed), x + typedWidth, y);
            }
        }

        // Active target highlight: enemy's color underline
        if (isActive) {
            g.setColor(getColor());
            int fullWidth = fm.stringWidth(word);
            g.drawLine(x, y + 3, x + fullWidth, y + 3);
        }
    }

    // Trigger keystroke flash feedback
    public void triggerFlash(boolean correct) {
        flashStartTime = System.currentTimeMillis();
        flashCorrect = correct;
    }

    public final void type(char c) {
        if (typed < word.length()
                && Character.toLowerCase(word.charAt(typed)) == Character.toLowerCase(c)) {
            typed++;
        }
    }

    public final boolean isDestroyed() {
        return typed == word.length();
    }


    //getters
    public final int getY() { 
        return (int) y; 
    }

    public final int getX() { 
        return (int) x; 
    }
    public final String getWord() { 
        return word; 
    }

    public final int getTypedCount() { 
        return typed; 
    }

    public final void setX(int newX) { 
        x = newX; 
    }

    public final void setSpeedMultiplier(double value) { 
        speedMultiplier = value; 
    }

    // Abstract methods - subclasses MUST implement
    protected abstract double getSpeed();
    protected abstract Color getColor();
    protected abstract int getScorePerLetter();

    // Methods with a default. Subclasses CAN override them to behave differently.
    protected int getParticleCount() { return 20; }   // size of the explosion
    protected int getBonusPoints() { return 0; }      // extra points when destroyed
}