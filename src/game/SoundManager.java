package game;

import javax.sound.sampled.*;
import java.net.URL;

/**
 * Centralized sound manager.
 * - Background music: streamed via SourceDataLine (looped, low memory)
 * - Sound effects: played via Clip (low latency, can overlap)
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

    // Sound effect clips (cached for quick replay)
    private Clip clickClip;
    private Clip enemyDestroyClip;
    private Clip gameOverClip;
    private Clip laserClip;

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
        clickClip = loadClip("clickBTN.wav");
        enemyDestroyClip = loadClip("enemyDestroy.wav");
        gameOverClip = loadClip("gameover.wav");
        laserClip = loadClip("laser.wav");
        // Try MP3 fallback for laser if WAV not found
        if (laserClip == null) {
            laserClip = loadClip("laser.mp3");
        }
    }

    private Clip loadClip(String filename) {
        try {
            URL url = getClass().getResource(SOUNDS_PATH + filename);
            if (url == null) {
                return null; // Silent - caller handles fallback
            }
            AudioInputStream ais = AudioSystem.getAudioInputStream(url);
            Clip clip = AudioSystem.getClip();
            clip.open(ais);
            System.out.println("Loaded sound: " + filename);
            return clip;
        } catch (Exception e) {
            System.err.println("Failed to load sound: " + filename + " - " + e.getMessage());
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
                    System.err.println("Background music not found: background.wav or background.mp3");
                    musicPlaying = false;
                    return;
                }
                System.out.println("Playing background music: " + musicFile);

                AudioInputStream ais = AudioSystem.getAudioInputStream(url);
                AudioFormat format = ais.getFormat();

                // Open line for streaming
                DataLine.Info info = new DataLine.Info(SourceDataLine.class, format);
                musicLine = (SourceDataLine) AudioSystem.getLine(info);
                musicLine.open(format);

                // Apply volume
                setLineVolume(musicLine, musicVolume);

                musicLine.start();

                byte[] buffer = new byte[4096];
                int bytesRead;

                while (musicPlaying && (bytesRead = ais.read(buffer)) != -1) {
                    if (!musicPlaying) break;
                    musicLine.write(buffer, 0, bytesRead);

                    // Loop: if we hit end and should loop, reset stream
                    if (bytesRead == -1 && musicShouldLoop) {
                        ais.close();
                        ais = AudioSystem.getAudioInputStream(url);
                    }
                }

                // Drain and close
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
            try {
                musicThread.join(500);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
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
    // SOUND EFFECTS (Clip-based, instant, overlap-friendly)
    // ============================================================

    public void playClick() {
        playClip(clickClip);
    }

    public void playEnemyDestroy() {
        playClip(enemyDestroyClip);
    }

    public void playGameOver() {
        playClip(gameOverClip);
    }

    public void playLaser() {
        playClip(laserClip);
    }

    private void playClip(Clip clip) {
        if (clip == null) return;

        // If already playing, clone for overlap (optional - single instance for now)
        if (clip.isRunning()) {
            clip.setFramePosition(0); // Restart from beginning
        } else {
            clip.setFramePosition(0);
            clip.start();
        }

        // Apply volume
        setLineVolume(clip, sfxVolume);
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

        // Close all clips
        Clip[] clips = {clickClip, enemyDestroyClip, gameOverClip, laserClip};
        for (Clip clip : clips) {
            if (clip != null && clip.isOpen()) {
                clip.close();
            }
        }
    }
}