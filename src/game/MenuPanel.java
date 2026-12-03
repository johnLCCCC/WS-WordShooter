package game;

import java.awt.*;
import javax.swing.*;
import java.io.*;
import java.awt.image.*;
import javax.imageio.ImageIO;

public class MenuPanel extends JPanel{
    private BufferedImage background;

    public MenuPanel() {
        setPreferredSize(new Dimension(GamePanel.WIDTH, GamePanel.HEIGHT));
        
        try {
            background = ImageIO.read(new File("src/assets/images/menuBG.png"));
        }   catch (IOException e) {
                System.out.println("Could Not load menuBG.png: " + e.getMessage());
        }
    }
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        g.drawImage(background, 0, 0 , getWidth(), getHeight(), null);
    }
}
