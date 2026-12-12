package game;

import java.awt.*;
import javax.swing.*;

// Two volume sliders (music and sound effects).
// Used by both the Settings screen and the Pause screen, so the code is written once.
public class VolumePanel extends JPanel {
    private JSlider musicSlider;
    private JSlider sfxSlider;
    private JLabel musicValueLabel;
    private JLabel sfxValueLabel;

    // true while we set the sliders from code (so it does not play a sample sound)
    private boolean refreshing = false;

    private static final Font LABEL_FONT = new Font("Monospaced", Font.BOLD, 22);

    public VolumePanel() {
        setLayout(null);
        setOpaque(false);   // see-through, so the screen background shows
        setSize(400, 190);
        setPreferredSize(new Dimension(400, 190));

        // Music volume
        add(makeLabel("Music", 0, 0));
        musicSlider = makeSlider(0, 35);
        add(musicSlider);
        musicValueLabel = makeLabel("100", 320, 35);
        add(musicValueLabel);

        // Sound effects volume
        add(makeLabel("Sound Effects", 0, 110));
        sfxSlider = makeSlider(0, 145);
        add(sfxSlider);
        sfxValueLabel = makeLabel("100", 320, 145);
        add(sfxValueLabel);

        // When a slider moves, change the real volume
        musicSlider.addChangeListener(e -> {
            if (refreshing) return;
            int value = musicSlider.getValue();
            musicValueLabel.setText("" + value);
            SoundManager.getInstance().setMusicVolume(value);
        });

        sfxSlider.addChangeListener(e -> {
            if (refreshing) return;
            int value = sfxSlider.getValue();
            sfxValueLabel.setText("" + value);
            SoundManager.getInstance().setSfxVolume(value);
            // Play a sample shot when the player lets go of the slider
            if (!sfxSlider.getValueIsAdjusting()) {
                SoundManager.getInstance().playLaser();
            }
        });
    }

    // Call this when the screen is shown, so the sliders match the current volume
    public void refresh() {
        refreshing = true;
        int music = SoundManager.getInstance().getMusicVolume();
        int sfx = SoundManager.getInstance().getSfxVolume();
        musicSlider.setValue(music);
        sfxSlider.setValue(sfx);
        musicValueLabel.setText("" + music);
        sfxValueLabel.setText("" + sfx);
        refreshing = false;
    }

    private JLabel makeLabel(String text, int x, int y) {
        JLabel label = new JLabel(text);
        label.setFont(LABEL_FONT);
        label.setForeground(Color.WHITE);
        label.setBounds(x, y, 300, 30);
        return label;
    }

    private JSlider makeSlider(int x, int y) {
        JSlider slider = new JSlider(0, 100, 100);
        slider.setOpaque(false);
        slider.setBounds(x, y, 300, 40);
        slider.setFocusable(false);   // so ESC and typing keys are not captured
        return slider;
    }
}