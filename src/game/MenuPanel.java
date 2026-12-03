package game;

import java.awt.*;
import javax.swing.*;
import java.io.*;
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;

public class MenuPanel extends JPanel{
    private BufferedImage background;
    private JButton playButton;
    private JButton settingsButton;
    private JLabel highScoreLabel;
    private int highScore = 0;

    public MenuPanel() {
        setPreferredSize(new Dimension(GamePanel.WIDTH, GamePanel.HEIGHT));
        setLayout(null); //custom button placements

        background = loadImage("menuBG.png");

        //play button
        playButton = createButton("playBTN.png", 250);
        playButton.setBounds((GamePanel.WIDTH - playButton.getWidth()) / 2, 500,
                             playButton.getWidth(), playButton.getHeight());
        add(playButton);

        //settings button
        settingsButton = createButton("settingBTN.png", 60);
        settingsButton.setBounds(GamePanel.WIDTH - settingsButton.getWidth() - 15, 15,
                                 settingsButton.getWidth(), settingsButton.getHeight());
        add(settingsButton);

        // High Score label
        highScoreLabel = new JLabel("High Score: 0");
        highScoreLabel.setFont(new Font("Monospaced", Font.BOLD, 24));
        highScoreLabel.setForeground(Color.WHITE);
        highScoreLabel.setBounds(15, 15, 300, 40);
        add(highScoreLabel);

        //temporary button click effect of each buttons
        playButton.addActionListener(e -> System.out.println("Play clicked"));
        settingsButton.addActionListener(e -> System.out.println("Settings clicked"));

    }

    public void setHighScore(int score) {
        this.highScore = score;
        highScoreLabel.setText("High Score: " + score);
    }

     public JButton getPlayButton() {
        return playButton;
    }

    public JButton getSettingsButton() {
        return settingsButton;
    }

    static BufferedImage loadImage(String fileName) {
        try {
            return ImageIO.read(new File("src/assets/images/" + fileName));
        }   catch (IOException e) {
                System.out.println("Could Not load "+ fileName + e.getMessage());
                return null;
        }
    }

    // Makes a button that shows only the image
    static JButton createButton(String fileName, int width) {
        BufferedImage image = loadImage(fileName);

         // Keep the image's shape so it doesn't look stretched
        int height = image.getHeight() * width / image.getWidth();
        Image scaled = image.getScaledInstance(width, height, Image.SCALE_SMOOTH);

        JButton button = new JButton(new ImageIcon(scaled));
        button.setBounds(0, 0, width, height);
        button.setBorderPainted(false);
        button.setContentAreaFilled(false);
        button.setFocusPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return button;
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        g.drawImage(background, 0, 0, getWidth(), getHeight(), null);
    }

}
