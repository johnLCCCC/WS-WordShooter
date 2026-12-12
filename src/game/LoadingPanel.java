package game;

import java.awt.*;
import java.awt.image.BufferedImage;
import javax.swing.*;

// The loading screen shown while the game loads its images and sounds
public class LoadingPanel extends JPanel {
    private BufferedImage background;
    private JProgressBar progressBar;
    private JLabel statusLabel;

    private static final Font TITLE_FONT = new Font("Monospaced", Font.BOLD, 44);
    private static final Font STATUS_FONT = new Font("Monospaced", Font.BOLD, 16);

    public LoadingPanel() {
        setPreferredSize(new Dimension(GamePanel.WIDTH, GamePanel.HEIGHT));
        setLayout(null);

        background = MenuPanel.loadImage("menuBG.png");

        // Text that says what is being loaded
        statusLabel = new JLabel("Starting...", SwingConstants.CENTER);
        statusLabel.setFont(STATUS_FONT);
        statusLabel.setForeground(Color.WHITE);
        statusLabel.setBounds(0, 520, GamePanel.WIDTH, 25);
        add(statusLabel);

        // Progress bar (0 to 100)
        progressBar = new JProgressBar(0, 100);
        progressBar.setBounds(82, 555, 360, 22);
        progressBar.setForeground(new Color(0, 220, 255));
        progressBar.setBackground(new Color(20, 20, 40));
        add(progressBar);
    }

    // Call this to move the bar and change the text
    public void setProgress(int percent, String message) {
        progressBar.setValue(percent);
        statusLabel.setText(message);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        g.drawImage(background, 0, 0, getWidth(), getHeight(), null);

        // Semi-transparent overlay
        g.setColor(new Color(0, 0, 0, 160));
        g.fillRect(0, 0, getWidth(), getHeight());

        // Game title
        g.setColor(Color.WHITE);
        g.setFont(TITLE_FONT);
        String title = "WORDSHOOTER";
        int titleWidth = g.getFontMetrics().stringWidth(title);
        g.drawString(title, (getWidth() - titleWidth) / 2, 300);
    }
}