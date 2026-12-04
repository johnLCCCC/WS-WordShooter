package game;

import java.awt.*;
import java.awt.image.BufferedImage;
import javax.swing.*;

public class GameOverPanel extends JPanel {
    private JButton retryButton;
    private JButton mainMenuButton;
    private BufferedImage background;
    private int finalScore = 0;

    // Cache fonts to avoid creating new objects every frame
    private static final Font GAME_OVER_FONT = new Font("Monospaced", Font.BOLD, 48);
    private static final Font SCORE_FONT = new Font("Monospaced", Font.BOLD, 28);

    public GameOverPanel() {
        setPreferredSize(new Dimension(GamePanel.WIDTH, GamePanel.HEIGHT));
        setLayout(null);

        background = MenuPanel.loadImage("menuBG.png");

        // Retry button - retryBTN.png
        retryButton = MenuPanel.createButton("retryBTN.png", 250);
        retryButton.setBounds((GamePanel.WIDTH - retryButton.getWidth()) / 2, 300,
                              retryButton.getWidth(), retryButton.getHeight());
        retryButton.addActionListener(e -> SoundManager.getInstance().playClick());
        add(retryButton);

        // Main Menu button - mainmenuBTN.png
        mainMenuButton = MenuPanel.createButton("mainmenuBTN.png", 250);
        mainMenuButton.setBounds((GamePanel.WIDTH - mainMenuButton.getWidth()) / 2, 380,
                                 mainMenuButton.getWidth(), mainMenuButton.getHeight());
        mainMenuButton.addActionListener(e -> SoundManager.getInstance().playClick());
        add(mainMenuButton);
    }

    public JButton getRetryButton() { return retryButton; }
    public JButton getMainMenuButton() { return mainMenuButton; }

    public void setFinalScore(int score) {
        this.finalScore = score;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        g.drawImage(background, 0, 0, getWidth(), getHeight(), null);

        // Semi-transparent overlay
        g.setColor(new Color(0, 0, 0, 180));
        g.fillRect(0, 0, getWidth(), getHeight());

        // "GAME OVER" text
        g.setColor(Color.RED);
        g.setFont(GAME_OVER_FONT);
        String msg = "GAME OVER";
        int msgWidth = g.getFontMetrics().stringWidth(msg);
        g.drawString(msg, (getWidth() - msgWidth) / 2, 150);

        // Final score
        g.setColor(Color.WHITE);
        g.setFont(SCORE_FONT);
        String scoreText = "Score: " + finalScore;
        int scoreWidth = g.getFontMetrics().stringWidth(scoreText);
        g.drawString(scoreText, (getWidth() - scoreWidth) / 2, 210);
    }
}