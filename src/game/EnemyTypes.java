package game;

import java.awt.*;
import java.util.Random;

/**
 * Concrete enemy implementations.
 * All extend the abstract Enemy base class.
 */
public final class EnemyTypes {

    private EnemyTypes() {} // Prevent instantiation

    // ============================================================
    // FLASH ENEMY - Fast, short words, Cyan
    // ============================================================
    public static class FlashEnemy extends Enemy {
        private static final String[] WORDS = {
            "run", "fly", "zip", "dash", "rush", "bolt", "dart", "snap",
            "jet", "zip", "whoosh", "vroom", "swift", "quick", "speed",
            "race", "blast", "rocket", "laser", "beam", "pulse", "ray"
        };
        private static final Random random = new Random();

        public FlashEnemy(int x) {
            super(getRandomWord(), x);
        }

        public static String getRandomWord() {
            return WORDS[random.nextInt(WORDS.length)];
        }

        @Override
        protected double getSpeed() { return 2.5; }

        @Override
        protected Color getColor() { return new Color(0, 255, 255); } // Cyan

        @Override
        protected int getScorePerLetter() { return 10; }

        @Override
        protected String[] getWordPool() { return WORDS; }
    }

    // ============================================================
    // SLOW ENEMY - Slow, long aviation words, Orange
    // ============================================================
    public static class SlowEnemy extends Enemy {
        private static final String[] WORDS = {
            "turbulence", "interceptor", "navigation", "altitude", "avionics",
            "afterburner", "stall", "maneuver", "throttle", "airspeed",
            "heading", "pitch", "yaw", "roll", "climb", "descent",
            "approach", "departure", "holding", "vector", "radar",
            "transponder", "squawk", "clearance", "taxiway", "runway"
        };
        private static final Random random = new Random();

        public SlowEnemy(int x) {
            super(getRandomWord(), x);
        }

        public static String getRandomWord() {
            return WORDS[random.nextInt(WORDS.length)];
        }

        @Override
        protected double getSpeed() { return 1.0; }

        @Override
        protected Color getColor() { return new Color(255, 165, 0); } // Orange

        @Override
        protected int getScorePerLetter() { return 20; }

        @Override
        protected String[] getWordPool() { return WORDS; }
    }

    // ============================================================
    // MOVING ENEMY - Medium, sways side-to-side, tech words, Magenta
    // ============================================================
    public static class MovingEnemy extends Enemy {
        private static final String[] WORDS = {
            "compile", "debug", "kernel", "syntax", "binary", "recursive",
            "iterate", "pointer", "buffer", "cache", "thread", "mutex",
            "socket", "packet", "protocol", "router", "firewall", "encrypt",
            "decrypt", "hash", "array", "queue", "stack", "graph", "tree",
            "pixel", "shader", "render", "frame", "vertex", "shader"
        };
        private static final Random random = new Random();
        private static final double SWAY_SPEED = 1.2;
        private static final double SWAY_AMPLITUDE = 40;

        public MovingEnemy(int x) {
            super(getRandomWord(), x);
            // Reset sway state for new enemy
            swayOffset = 0;
            swayDirection = 1;
        }

        public static String getRandomWord() {
            return WORDS[random.nextInt(WORDS.length)];
        }

        @Override
        protected double getSpeed() { return 1.5; }

        @Override
        protected Color getColor() { return new Color(255, 0, 255); } // Magenta

        @Override
        protected int getScorePerLetter() { return 15; }

        @Override
        protected String[] getWordPool() { return WORDS; }

        @Override
        protected void updateSway() {
            swayOffset += SWAY_SPEED * swayDirection;
            if (Math.abs(swayOffset) >= SWAY_AMPLITUDE) {
                swayDirection *= -1;
                swayOffset = Math.copySign(SWAY_AMPLITUDE, swayOffset);
            }
            // Apply sway with screen bounds checking
            int newX = (int) (x + swayDirection * SWAY_SPEED);
            // Keep within screen bounds (with margin for word width)
            int minX = 20;
            int maxX = GamePanel.WIDTH - 20;
            if (newX < minX) {
                x = minX;
            } else if (newX > maxX) {
                x = maxX;
            } else {
                x = newX;
            }
        }
    }
}