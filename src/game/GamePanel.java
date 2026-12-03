package game;

import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;

public class GamePanel extends JPanel {
    public static final int WIDTH = 525;
    public static final int HEIGHT = 700;

    private BufferedImage background;
    private BufferedImage plane;
    private JButton settingsButton;

    public GamePanel() {
        setPreferredSize(new Dimension(WIDTH, HEIGHT));
        setBackground(Color.BLACK);
        setLayout(null);

        background = MenuPanel.loadImage("gameBG.png");
        plane = MenuPanel.loadImage("planeModel.png");

        settingsButton = MenuPanel.createButton("settingBTN.png", 60);
        settingsButton.setBounds(WIDTH - settingsButton.getWidth() - 15, 15,
                                 settingsButton.getWidth(), settingsButton.getHeight());
        add(settingsButton);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        g.drawImage(background, 0, 0, WIDTH, HEIGHT, null);

        int planeWidth = 90;
        int planeHeight = plane.getHeight() * planeWidth / plane.getWidth();
        int planeX = (WIDTH - planeHeight) / 2;
        int planeY = HEIGHT - planeHeight - 20;

        g.drawImage(plane, planeX, planeY, planeWidth, planeHeight, null);
    }
}