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
         drawFlames(g);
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

// Positions are measured from the plane's top-left corner
    private void drawFlames(Graphics g) {
        int flicker = (int) (3 * Math.sin(System.currentTimeMillis() / 40.0));

        if (currentImg == imgLeft) {
            drawJet(g, 48, 54, 18 + flicker, 0.4);   // middle
            drawJet(g, 53, 48, 10 + flicker, 0.4);
            drawJet(g, 42, 62, 10 + flicker, 0.4);
        } else if (currentImg == imgRight) {
            drawJet(g, 43, 61, 18 + flicker, -0.4);  // middle
            drawJet(g, 36, 53, 10 + flicker, -0.4);
            drawJet(g, 49, 65, 10 + flicker, -0.4);
        } else {
            drawJet(g, 45, 63, 18 + flicker, 0);     // middle
            drawJet(g, 33, 60, 10 + flicker, 0);
            drawJet(g, 57, 60, 10 + flicker, 0);
        }
    }


    // slant: how far the tip leans sideways (0 = straight down)
    private void drawJet(Graphics g, int jetX, int jetY, int length, double slant) {
        int startX = x + jetX;
        int startY = y + jetY;
        int tipX = startX + (int) (length * slant);

        g.setColor(new Color(0, 150, 255, 180));
        g.fillPolygon(new int[] {startX - 3, startX + 3, tipX},
                    new int[] {startY, startY, startY + length}, 3);
    }
    // Laser originates from center of plane (inside the model)
    public int getCenterX() { return x + width / 2; }

    // Tip of the plane, which shifts when it tilts
    public int getNoseX() {
        if (currentImg == imgLeft)  return x + 27;
        if (currentImg == imgRight) return x + 61;
        return x + 45;
    }

    public int getNoseY() { return y + 6; }
    public int getCenterY() { return y + height / 2; }
}