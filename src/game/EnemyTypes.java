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
            "int", "char", "new", "try", "map" ,
            "get", "run", "add", "obj", "oop",
            "key", "str", "num", "arr", "for",
            "if", "else", "do", "int", "var", "sum", "while"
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

        // Small, quick pop
        @Override
        protected int getParticleCount() { return 12; }
    }

    // ============================================================
    // SLOW ENEMY - Slow, long aviation words, Orange
    // ============================================================
    public static class SlowEnemy extends Enemy {
        private static final String[] WORDS = {
            "encapsulation", "polymorphism", "inheritance", "abstraction",
            "constructor", "instantiation", "overloading",
            "overriding",
            "interface", "abstract", "superclass", "subclass",
            "accessmodifier", "methodbinding", "implementation",
            "initialization", "declaration", "inheritance",
            "hierarchy"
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

        // Big explosion and a bonus, because it is hard to type
        @Override
        protected int getParticleCount() { return 35; }

        @Override
        protected int getBonusPoints() { return 50; }
    }

    // ============================================================
    // MOVING ENEMY - Medium, sways side-to-side, tech words, Magenta
    // ============================================================
    public static class MovingEnemy extends Enemy {
        private static final String[] WORDS = {
            "object", "class", "method", "field", "attribute",
            "instance", "package", "private", "public", "protected",
            "static", "final", "extends", "implements", "override",
            "overload", "getter", "setter", "this", "super",
            "return", "void", "parameter", "argument", "reference",
            "modifier", "accessor", "variable"
        };
        private static final Random random = new Random();
        private static final double SWAY_SPEED = 1.2;
        private static final double SWAY_AMPLITUDE = 40;

        public MovingEnemy(int x) {
            super(getRandomWord(), x);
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

        // Small bonus for catching a moving target
        @Override
        protected int getBonusPoints() { return 20; }

        @Override
        protected void updateSway() {
            // 1. Update how far we have swayed from the center
            swayOffset = swayOffset + (SWAY_SPEED * swayDirection);

            // 2. If we drifted too far right, clamp to the edge and reverse left
            if (swayOffset >= SWAY_AMPLITUDE) {
                swayOffset = SWAY_AMPLITUDE;
                swayDirection = -1;
            }

            // 3. If we drifted too far left, clamp to the edge and reverse right
            if (swayOffset <= -SWAY_AMPLITUDE) {
                swayOffset = -SWAY_AMPLITUDE;
                swayDirection = 1;
            }

            // 4. Move the enemy sideways
            double moveAmount = swayDirection * SWAY_SPEED;
            moveHorizontally(moveAmount);
        }
    
    }
}