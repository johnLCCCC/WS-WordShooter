package game;

import java.io.File;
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

    // Base volumes in decibels (0 = original, negative = quieter)
    private static final float MUSIC_BASE = -20;
    private static final float CLICK_BASE = -3;
    private static final float DESTROY_BASE = -3;
    private static final float GAME_OVER_BASE = -3;
    private static final float LASER_BASE = -5;

    // Player volume settings, 0 to 100
    private int musicVolume = 100;
    private int sfxVolume = 100;

    private SoundManager() {
        music = load("background.wav", MUSIC_BASE);
        click = load("clickBTN.wav", CLICK_BASE);
        destroy = load("enemyDestroy.wav", DESTROY_BASE);
        gameOver = load("gameover.wav", GAME_OVER_BASE);
        for (int i = 0; i < lasers.length; i++) {
            lasers[i] = load("laser.wav", LASER_BASE);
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
            AudioInputStream audio = openAudio(fileName);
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

    // Finds the sound file. First tries the classpath (works inside a JAR),
    // then the src/assets/sounds folder (works when running from VS Code).
    private AudioInputStream openAudio(String fileName) throws Exception {
        URL url = getClass().getResource("/assets/sounds/" + fileName);
        if (url != null) {
            return AudioSystem.getAudioInputStream(url);
        }
        File file = new File("src/assets/sounds/" + fileName);
        return AudioSystem.getAudioInputStream(file);
    }

    // Changes one clip's volume. base is its normal decibel level,
    // percent is the player's setting (0 = silent, 100 = normal)
    private void setClipVolume(Clip clip, float base, int percent) {
        if (clip == null) return;
        FloatControl gain = (FloatControl) clip.getControl(FloatControl.Type.MASTER_GAIN);
        float decibels = base - (100 - percent) * 0.4f;   // 100% = base, 0% = 40 dB quieter
        if (percent == 0 || decibels < gain.getMinimum()) {
            decibels = gain.getMinimum();
        }
        gain.setValue(decibels);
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


    // percent: 0 to 100
    public void setMusicVolume(int percent) {
        musicVolume = percent;
        setClipVolume(music, MUSIC_BASE, percent);
    }

    // percent: 0 to 100
    public void setSfxVolume(int percent) {
        sfxVolume = percent;
        setClipVolume(click, CLICK_BASE, percent);
        setClipVolume(destroy, DESTROY_BASE, percent);
        setClipVolume(gameOver, GAME_OVER_BASE, percent);
        for (int i = 0; i < lasers.length; i++) {
            setClipVolume(lasers[i], LASER_BASE, percent);
        }
    }

    public int getMusicVolume() { return musicVolume; }
    public int getSfxVolume() { return sfxVolume; }

    public void shutdown() {
        if (music != null) music.close();
    }
}