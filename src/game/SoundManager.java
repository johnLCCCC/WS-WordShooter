package game;

import javax.sound.sampled.*;
import java.io.*;
import java.net.URL;

/**
 * Centralized sound manager.
 * - Background music: streamed via SourceDataLine (looped, low memory)
 * - Sound effects: created fresh each play (overlap-friendly, GC cheap for short clips)
 */
public class SoundManager {
    private static final String SOUNDS_PATH = "/assets/sounds/";

    // Volume levels (0.0 to 1.0)
    private float musicVolume = 0.5f;
    private float sfxVolume = 0.7f;

    // Background music
    private SourceDataLine musicLine;
    private Thread musicThread;
    private volatile boolean musicPlaying = false;
    private volatile boolean musicShouldLoop = true;

    // Cached audio format & byte data for quick Clip creation
    private AudioFormat sfxFormat;
    private byte[] clickData;
    private byte[] enemyDestroyData;
    private byte[] gameOverData;
    private byte[] laserData;

    private static SoundManager instance;

    private SoundManager() {
        loadSoundEffects();
    }

    public static SoundManager getInstance() {
        if (instance == null) {
            instance = new SoundManager();
        }
        return instance;
    }

    // ============================================================
    // INITIALIZATION
    // ============================================================

    private void loadSoundEffects() {
        clickData = loadAudioData("clickBTN.wav");
        enemyDestroyData = loadAudioData("enemyDestroy.wav");
        gameOverData = loadAudioData("gameover.wav");
        laserData = loadAudioData("laser.wav");

        // Try MP3 fallback
        if (laserData == null) {
            laserData = loadAudioData("laser.mp3");
        }
        // Also load format from first successful clip
        findSfxFormat();
    }

    private void findSfxFormat() {
        // Get format from any loaded sound
        String[] candidates = {"clickBTN.wav", "enemyDestroy.wav", "gameover.wav", "laser.wav", "laser.mp3"};
        for (String candidate : candidates) {
            URL url = getClass().getResource(SOUNDS_PATH + candidate);
            if (url != null) {
                try {
                    AudioInputStream ais = AudioSystem.getAudioInputStream(url);
                    sfxFormat = ais.getFormat();
                    ais.close();
                    break;
                } catch (Exception e) {
                    continue;
                }
            }
        }
        if (sfxFormat == null) {
            System.err.println("Could not determine SFX format");
        }
    }

    private byte[] loadAudioData(String filename) {
        try {
            URL url = getClass().getResource(SOUNDS_PATH + filename);
            if (url == null) {
                return null;
            }
            AudioInputStream ais = AudioSystem.getAudioInputStream(url);
            AudioFormat format = ais.getFormat();

            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            byte[] buffer = new byte[4096];
            int bytesRead;
            while ((bytesRead = ais.read(buffer)) != -1) {
                baos.write(buffer, 0, bytesRead);
            }
            byte[] data = baos.toByteArray();
            ais.close();
            return data;
        } catch (Exception e) {
            System.err.println("Failed to load: " + filename + " - " + e.getMessage());
            return null;
        }
    }

    // ============================================================
    // BACKGROUND MUSIC (streamed, looped)
    // ============================================================

    public void playBackgroundMusic() {
        if (musicPlaying) return;

        musicPlaying = true;
        musicShouldLoop = true;

        musicThread = new Thread(() -> {
            try {
                // Try WAV first, then MP3
                URL url = getClass().getResource(SOUNDS_PATH + "background.wav");
                String musicFile = "background.wav";
                if (url == null) {
                    url = getClass().getResource(SOUNDS_PATH + "background.mp3");
                    musicFile = "background.mp3";
                }
                if (url == null) {
                    System.err.println("Background music not found");
                    musicPlaying = false;
                    return;
                }
                System.out.println("Playing background music: " + musicFile);

                AudioInputStream ais = AudioSystem.getAudioInputStream(url);
                AudioFormat format = ais.getFormat();

                DataLine.Info info = new DataLine.Info(SourceDataLine.class, format);
                musicLine = (SourceDataLine) AudioSystem.getLine(info);
                musicLine.open(format);
                setLineVolume(musicLine, musicVolume);

                musicLine.start();

                byte[] buffer = new byte[8192];
                int bytesRead;

                while (musicPlaying && (bytesRead = ais.read(buffer)) != -1) {
                    musicLine.write(buffer, 0, bytesRead);

                    if (!musicPlaying) break;
                    if (bytesRead == -1 && musicShouldLoop) {
                        ais.close();
                        ais = AudioSystem.getAudioInputStream(url);
                    }
                }

                if (musicLine != null) {
                    musicLine.drain();
                    musicLine.stop();
                    musicLine.close();
                }
                ais.close();

            } catch (Exception e) {
                System.err.println("Background music error: " + e.getMessage());
            } finally {
                musicPlaying = false;
            }
        }, "BackgroundMusic");

        musicThread.start();
    }

    public void stopBackgroundMusic() {
        musicPlaying = false;
        musicShouldLoop = false;
        if (musicLine != null) {
            musicLine.stop();
            musicLine.close();
            musicLine = null;
        }
        if (musicThread != null) {
            try { musicThread.join(500); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
            musicThread = null;
        }
    }

    public void pauseBackgroundMusic() {
        if (musicLine != null && musicLine.isRunning()) {
            musicLine.stop();
        }
    }

    public void resumeBackgroundMusic() {
        if (musicLine != null && !musicLine.isRunning()) {
            musicLine.start();
        }
    }

    public boolean isBackgroundMusicPlaying() {
        return musicPlaying;
    }

    // ============================================================
    // SOUND EFFECTS (new Clip each play = overlap-friendly)
    // ============================================================

    public void playClick() {
        playSfx("click");
    }

    public void playEnemyDestroy() {
        playSfx("enemyDestroy");
    }

    public void playGameOver() {
        playSfx("gameOver");
    }

    public void playLaser() {
        playSfx("laser");
    }

    private void playSfx(String key) {
        byte[] data = switch (key) {
            case "click" -> clickData;
            case "enemyDestroy" -> enemyDestroyData;
            case "gameOver" -> gameOverData;
            case "laser" -> laserData;
            default -> null;
        };

        if (data == null || sfxFormat == null) {
            System.err.println("SFX data not found: " + key);
            return;
        }

        // Create a fresh Clip each time = overlap-friendly, no restart issues
        try {
            ByteArrayInputStream bais = new ByteArrayInputStream(data);
            AudioInputStream ais = new AudioInputStream(bais, sfxFormat, data.length / sfxFormat.getFrameSize());
            Clip clip = AudioSystem.getClip();
            clip.open(ais);

            // Set volume
            setLineVolume(clip, sfxVolume);

            // Start immediately (no toggle logic needed)
            clip.start();
        } catch (Exception e) {
            System.err.println("Failed to play SFX: " + key + " - " + e.getMessage());
        }
    }

    // ============================================================
    // VOLUME CONTROL
    // ============================================================

    public void setMusicVolume(float volume) {
        musicVolume = Math.max(0.0f, Math.min(1.0f, volume));
        if (musicLine != null) {
            setLineVolume(musicLine, musicVolume);
        }
    }

    public void setSfxVolume(float volume) {
        sfxVolume = Math.max(0.0f, Math.min(1.0f, volume));
    }

    public float getMusicVolume() { return musicVolume; }
    public float getSfxVolume() { return sfxVolume; }

    private void setLineVolume(Line line, float volume) {
        if (line.isControlSupported(FloatControl.Type.MASTER_GAIN)) {
            FloatControl gainControl = (FloatControl) line.getControl(FloatControl.Type.MASTER_GAIN);
            float dB = (float) (Math.log(volume) / Math.log(10.0) * 20.0);
            float min = gainControl.getMinimum();
            float max = gainControl.getMaximum();
            gainControl.setValue(Math.max(min, Math.min(max, dB)));
        }
    }

    // ============================================================
    // SHUTDOWN
    // ============================================================

    public void shutdown() {
        stopBackgroundMusic();

        if (musicThread != null) {
            try { musicThread.join(500); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
            musicThread = null;
        }
    }
}