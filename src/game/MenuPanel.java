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
    private BufferedImage planeRight;
    private BufferedImage planeLeft;
    private int planeX = 0;
    private int planeSpeed = 2;   // positive = right, negative = left
    private int planeY = 2;
    private int planeSpeedY = 1;   // positive = down, negative = up

    // Cache font to avoid creating new objects every frame
    private static final Font HIGH_SCORE_FONT = new Font("Monospaced", Font.BOLD, 24);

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
        highScoreLabel.setFont(HIGH_SCORE_FONT);
        highScoreLabel.setForeground(Color.WHITE);
        highScoreLabel.setBounds(15, 15, 300, 40);
        add(highScoreLabel);

        // Button click sound effects
        playButton.addActionListener(e -> {
            SoundManager.getInstance().playClick();
        });
        settingsButton.addActionListener(e -> {
            SoundManager.getInstance().playClick();
        });

        planeRight = loadImage("planeModel_right.png");
        planeLeft = loadImage("planeModel_left.png");

        new Timer(16, e -> {
            planeX += planeSpeed;
            planeY += planeSpeedY;

            int planeHeight = planeRight.getHeight() * 90 / planeRight.getWidth();

            // Left or right edge: reverse horizontal direction
            if (planeX <= 0 || planeX >= GamePanel.WIDTH - 90) {
                planeSpeed = -planeSpeed;
            }
            // Top or bottom edge: reverse vertical direction
            if (planeY <= 0 || planeY >= GamePanel.HEIGHT - planeHeight) {
                planeSpeedY = -planeSpeedY;
            }
            repaint();
        }).start();
    }

    public void setHighScore(int score) {
        highScoreLabel.setText("High Score: " + score);
    }

     public JButton getPlayButton() {
        return playButton;
    }

    public JButton getSettingsButton() {
        return settingsButton;
    }

    // Images already loaded are kept here, so each file is only read from disk once
    private static final java.util.HashMap<String, BufferedImage> imageCache = new java.util.HashMap<>();

    // synchronized: the loading screen loads images on a background thread
    static synchronized BufferedImage loadImage(String fileName) {
        if (imageCache.containsKey(fileName)) {
            return imageCache.get(fileName);
        }
        try {
            BufferedImage image = ImageIO.read(new File("src/assets/images/" + fileName));
            imageCache.put(fileName, image);
            return image;
        }   catch (IOException e) {
                System.out.println("Could Not load "+ fileName + e.getMessage());
                return null;
        }
    }

    // Makes a button that shows only the image (with pressed & hover state support)
    static JButton createButton(String fileName, int width) {
        BufferedImage normalImg = loadImage(fileName);
        if (normalImg == null) {
            return new JButton(); // Fallback empty button
        }

        // Keep the image's shape so it doesn't look stretched
        int height = normalImg.getHeight() * width / normalImg.getWidth();

        // Normal icon
        Image normalScaled = normalImg.getScaledInstance(width, height, Image.SCALE_SMOOTH);
        ImageIcon normalIcon = new ImageIcon(normalScaled);

        // Pressed icon (looks for fileName with _pressed suffix, e.g. playBTN_pressed.png)
        String pressedFileName = fileName.replace(".png", "_pressed.png");
        BufferedImage pressedImg = loadImage(pressedFileName);
        ImageIcon pressedIcon = null;
        if (pressedImg != null) {
            Image pressedScaled = pressedImg.getScaledInstance(width, height, Image.SCALE_SMOOTH);
            pressedIcon = new ImageIcon(pressedScaled);
        }

        // Hover icon (looks for fileName with _hover suffix, e.g. playBTN_hover.png)
        String hoverFileName = fileName.replace(".png", "_hover.png");
        BufferedImage hoverImg = loadImage(hoverFileName);
        ImageIcon hoverIcon = null;
        if (hoverImg != null) {
            Image hoverScaled = hoverImg.getScaledInstance(width, height, Image.SCALE_SMOOTH);
            hoverIcon = new ImageIcon(hoverScaled);
        }

        JButton button = new JButton(normalIcon);
        if (pressedIcon != null) {
            button.setPressedIcon(pressedIcon);  // Swing handles pressed state automatically
        }
        if (hoverIcon != null) {
            button.setRolloverIcon(hoverIcon);   // Swing handles hover state automatically
            button.setRolloverEnabled(true);     // Enable rollover
        }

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

        BufferedImage plane = (planeSpeed > 0) ? planeRight : planeLeft;
        int height = plane.getHeight() * 90 / plane.getWidth();
        g.drawImage(plane, planeX, planeY, 90, height, null);
    }

}