package game;

import java.awt.*;
import java.awt.image.*;

public class Player {
    private BufferedImage imgNeutral;
    private BufferedImage imgLeft;
    private BufferedImage imgRight;
    private BufferedImage currentImg;

    private int x, y, width, height;

    // Tilt state
    private long tiltEndTime = 0;

    public Player() {
        imgNeutral = MenuPanel.loadImage("planeModel.png");
        imgLeft = MenuPanel.loadImage("planeModel_left.png");
        imgRight = MenuPanel.loadImage("planeModel_right.png");

        // Fallback to neutral if tilt images not found
        if (imgLeft == null) imgLeft = imgNeutral;
        if (imgRight == null) imgRight = imgNeutral;

        currentImg = imgNeutral;

        width = 90;
        height = imgNeutral.getHeight() * width / imgNeutral.getWidth();
        x = (GamePanel.WIDTH - width) / 2;
        y = GamePanel.HEIGHT - height - 20;
    }

    public void draw(Graphics g) {
        // Auto-return to neutral after tilt duration
        if (tiltEndTime > 0 && System.currentTimeMillis() > tiltEndTime) {
            currentImg = imgNeutral;
            tiltEndTime = 0;
        }
        g.drawImage(currentImg, x, y, width, height, null);
    }

    // Call when firing at enemy on the left
    public void tiltLeft() {
        currentImg = imgLeft;
        tiltEndTime = System.currentTimeMillis() + 150;
    }

    // Call when firing at enemy on the right
    public void tiltRight() {
        currentImg = imgRight;
        tiltEndTime = System.currentTimeMillis() + 150;
    }

    // Laser originates from center of plane (inside the model)
    public int getCenterX() { return x + width / 2; }
    public int getCenterY() { return y + height / 2; }
}