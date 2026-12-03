package game;

import javax.swing.*;
import java.awt.*;

public class GamePanel extends JPanel {
    public static final int WIDTH = 525;
    public static final int HEIGHT = 700;

    public GamePanel() {
        setPreferredSize(new Dimension(WIDTH, HEIGHT));
        setBackground(Color.BLACK);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        int[] x = {WIDTH / 2, WIDTH / 2 - 20, WIDTH / 2 + 20};
        int[] y = {HEIGHT - 70, HEIGHT - 30, HEIGHT - 30};

        g.setColor(Color.CYAN);
        g.fillPolygon(x, y, 3);
    }
}