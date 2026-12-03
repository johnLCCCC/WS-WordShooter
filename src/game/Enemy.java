package game;

import java.awt.*;

public class Enemy {
    private String word;
    private int x, y;
    private int speed = 1;
    private int typed = 0;

    public Enemy(String word, int x) {
        this.word = word;
        this.x = x;
        this.y = 0;
    }

    public void move() {
        y += speed;
    }

    public void draw(Graphics g) {
        if (isDestroyed()) return;
        g.setColor(Color.WHITE);
        g.setFont(new Font("Monospaced", Font.BOLD, 22));
        g.drawString(word.substring(typed), x, y);
    }

    public int getY() {
        return y;
    }

    public int getX() {
        return x;
    }

    public void type(char c) {
        if (typed < word.length() && word.charAt(typed) == c) {
            typed++;
        }
    }

    public boolean isDestroyed() {
        return typed == word.length();
    }

    public String getWord() {
        return word;
    }
}