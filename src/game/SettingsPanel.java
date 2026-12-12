package game;

import java.awt.*;
import java.awt.image.BufferedImage;
import javax.swing.*;

// The Settings screen: volume sliders and a back button
public class SettingsPanel extends JPanel {
    private JButton backButton;
    private VolumePanel volumePanel;
    private BufferedImage background;

    private static final Font TITLE_FONT = new Font("Monospaced", Font.BOLD, 48);

    public SettingsPanel() {
        setPreferredSize(new Dimension(GamePanel.WIDTH, GamePanel.HEIGHT));
        setLayout(null);

        background = MenuPanel.loadImage("menuBG.png");

        // Volume sliders
        volumePanel = new VolumePanel();
        volumePanel.setBounds(90, 230, volumePanel.getWidth(), volumePanel.getHeight());
        add(volumePanel);

        // Back button (reuses the Main Menu button image)
        backButton = MenuPanel.createButton("mainmenuBTN.png", 220);
        backButton.setBounds((GamePanel.WIDTH - backButton.getWidth()) / 2, 480,
                             backButton.getWidth(), backButton.getHeight());
        backButton.addActionListener(e -> SoundManager.getInstance().playClick());
        add(backButton);
    }

    public JButton getBackButton() { return backButton; }

    // Makes the sliders match the current volume
    public void refreshVolume() { volumePanel.refresh(); }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        g.drawImage(background, 0, 0, getWidth(), getHeight(), null);

        // Semi-transparent overlay
        g.setColor(new Color(0, 0, 0, 180));
        g.fillRect(0, 0, getWidth(), getHeight());

        // "SETTINGS" title
        g.setColor(Color.WHITE);
        g.setFont(TITLE_FONT);
        String msg = "SETTINGS";
        int msgWidth = g.getFontMetrics().stringWidth(msg);
        g.drawString(msg, (getWidth() - msgWidth) / 2, 150);
    }
}