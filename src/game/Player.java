package game;

import java.awt.*;
import java.awt.image.*;

public class Player {
    private BufferedImage image;
    private int x, y, width, height;

    public Player() {
        image = MenuPanel.loadImage("planeModel.png");
        width = 90;
        height = image.getHeight() * width / image.getWidth();
        x = (GamePanel.WIDTH - width) / 2;
        y = GamePanel.HEIGHT - height - 20;
    }

    public void draw(Graphics g) {
        g.drawImage(image, x, y, width, height, null);
    }

    // Center of plane (where laser originates)
    public int getCenterX() { return x + width / 2; }
    public int getCenterY() { return y + height / 2; }
    public int getTopY() { return y; }
}