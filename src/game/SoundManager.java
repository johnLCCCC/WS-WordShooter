package game;

import java.net.URL;
import javax.sound.sampled.*;

public class SoundManager {
    private static SoundManager instance;

    private final Clip music;
    private final Clip click;
    private final Clip destroy;
    private final Clip gameOver;
    private final Clip[] lasers = new Clip[5];  // copies, so shots can overlap
    private int nextLaser = 0;

    private SoundManager() {
        music = load("background.wav", -20);
        click = load("clickBTN.wav", -3);
        destroy = load("enemyDestroy.wav", -3);
        gameOver = load("gameover.wav", -3);
        for (int i = 0; i < lasers.length; i++) {
            lasers[i] = load("laser.wav", -5);
        }
    }

    public static SoundManager getInstance() {
        if (instance == null) {
            instance = new SoundManager();
        }
        return instance;
    }

    // Loads a sound once. volume is in decibels: 0 = original, negative = quieter
    private Clip load(String fileName, float volume) {
        try {
            URL url = getClass().getResource("/assets/sounds/" + fileName);
            AudioInputStream audio = AudioSystem.getAudioInputStream(url);
            Clip clip = AudioSystem.getClip();
            clip.open(audio);
            audio.close();

            FloatControl gain = (FloatControl) clip.getControl(FloatControl.Type.MASTER_GAIN);
            gain.setValue(volume);
            return clip;
        } catch (Exception e) {
            System.out.println("Could not load sound: " + fileName);
            return null;
        }
    }

    // Plays a sound from the beginning
    private void play(Clip clip) {
        if (clip == null) return;
        clip.stop();
        clip.setFramePosition(0);
        clip.start();
    }

    public void playBackgroundMusic() {
        if (music != null) {
            music.loop(Clip.LOOP_CONTINUOUSLY);
        }
    }

    public void playClick()        { play(click); }
    public void playEnemyDestroy() { play(destroy); }
    public void playGameOver()     { play(gameOver); }

    // Uses the next copy each shot, going back to the first after the last
    public void playLaser() {
        play(lasers[nextLaser]);
        nextLaser = (nextLaser + 1) % lasers.length;
    }


    public void shutdown() {
        if (music != null) music.close();
    }
}