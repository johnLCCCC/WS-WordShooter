package game;

import java.awt.*;
import java.awt.image.BufferedImage;
import javax.swing.*;

public class PausePanel extends JPanel {
    private JButton continueButton;
    private JButton exitButton;
    private BufferedImage background;

    // Cache font to avoid creating new objects every frame
    private static final Font PAUSED_FONT = new Font("Monospaced", Font.BOLD, 48);

    public PausePanel() {
        setPreferredSize(new Dimension(GamePanel.WIDTH, GamePanel.HEIGHT));
        setLayout(null);

        background = MenuPanel.loadImage("menuBG.png");

        // Continue button
        continueButton = MenuPanel.createButton("continueBTN.png", 200);
        continueButton.setBounds((GamePanel.WIDTH - continueButton.getWidth()) / 2, 300,
                                 continueButton.getWidth(), continueButton.getHeight());
        continueButton.addActionListener(e -> SoundManager.getInstance().playClick());
        add(continueButton);

        // Exit button
        exitButton = MenuPanel.createButton("exitBTN.png", 200);
        exitButton.setBounds((GamePanel.WIDTH - exitButton.getWidth()) / 2, 380,
                             exitButton.getWidth(), exitButton.getHeight());
        exitButton.addActionListener(e -> SoundManager.getInstance().playClick());
        add(exitButton);
    }

    public JButton getContinueButton() { return continueButton; }
    public JButton getExitButton() { return exitButton; }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        g.drawImage(background, 0, 0, getWidth(), getHeight(), null);

        // Semi-transparent overlay
        g.setColor(new Color(0, 0, 0, 180));
        g.fillRect(0, 0, getWidth(), getHeight());

        // "PAUSED" text
        g.setColor(Color.WHITE);
        g.setFont(PAUSED_FONT);
        String msg = "PAUSED";
        int msgWidth = g.getFontMetrics().stringWidth(msg);
        g.drawString(msg, (getWidth() - msgWidth) / 2, 180);
    }
}