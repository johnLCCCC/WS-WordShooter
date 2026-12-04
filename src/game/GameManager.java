package game;

import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import javax.swing.Timer;

public class GameManager implements WaveManager.EnemySpawner {
    private static final int INITIAL_LIVES = 3;

    // Screen shake
    private static final int SHAKE_DURATION_MS = 300;
    private static final int SHAKE_INTENSITY = 8; // pixels

    // Wave transition fade
    private static final int TRANSITION_FADE_DURATION_MS = 500;

    // Cache font metrics for enemy word width calculation
    private static final Font ENEMY_FONT = new Font("Monospaced", Font.BOLD, 22);
    private static final FontMetrics ENEMY_FM;
    static {
        java.awt.image.BufferedImage img = new java.awt.image.BufferedImage(1, 1, java.awt.image.BufferedImage.TYPE_INT_ARGB);
        ENEMY_FM = img.getGraphics().getFontMetrics(ENEMY_FONT);
    }

    private Player player;
    private List<Enemy> enemies = new ArrayList<>();
    private List<LaserShot> laserShots = new ArrayList<>();
    private List<ScorePopup> scorePopups = new ArrayList<>();
    private List<Particle> particles = new ArrayList<>();
    private Random random = new Random();

    private int score = 0;
    private int lives = INITIAL_LIVES;
    private boolean gameOver = false;
    private boolean paused = false;

    private Timer gameTimer;

    private GamePanel view; // callback for repaint/requestFocus

    // Wave system
    private WaveManager waveManager;

    // Callback for game over
    private Runnable gameOverListener;

    // Targeting system: only one enemy receives keystrokes at a time
    private Enemy activeTarget = null;

    // Screen shake state
    private long shakeStartTime = 0;
    private int shakeOffsetX = 0;
    private int shakeOffsetY = 0;

    // Wave transition fade state
    private long transitionFadeStartTime = 0;
    private boolean transitionFadingOut = false;

    // Listener interface for game over
    public interface GameOverListener {
        void onGameOver();
    }

    public void setGameOverListener(Runnable listener) {
        this.gameOverListener = listener;
    }

    public GameManager(GamePanel view) {
        this.view = view;
        this.player = new Player();

        // Initialize wave manager
        this.waveManager = new WaveManager(this);
        this.waveManager.setTransitionListener(() -> startTransitionFade());
    }

    public void start() {
        if (gameTimer != null && gameTimer.isRunning()) return;

        // Start wave system
        waveManager.start();

        // Main game loop (~60 FPS)
        gameTimer = new Timer(16, new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (!paused && !gameOver) {
                    update();
                    view.repaint();
                }
            }
        });
        gameTimer.start();
    }

    public void pause() {
        paused = true;
    }

    public void resume() {
        paused = false;
    }

    public void stop() {
        if (gameTimer != null) gameTimer.stop();
    }

    public void reset() {
        stop();
        enemies.clear();
        laserShots.clear();
        activeTarget = null;
        score = 0;
        lives = INITIAL_LIVES;
        gameOver = false;
        paused = false;
        scorePopups.clear();
        particles.clear();
        shakeStartTime = 0;
        shakeOffsetX = 0;
        shakeOffsetY = 0;
        transitionFadeStartTime = 0;
        waveManager.reset();
        // Do NOT call start() here - caller (showGame/retryGame) will start
    }

    private void update() {
        // Update wave manager (handles spawning, wave transitions)
        waveManager.update();

        // Update screen shake
        updateScreenShake();

        // Update score popups
        updateScorePopups();

        // Update particles
        updateParticles();

        // Update transition fade
        updateTransitionFade();

        // Move enemies
        for (Enemy enemy : enemies) {
            enemy.move();
        }

        // Check enemies reaching bottom
        List<Enemy> toRemove = new ArrayList<>();
        for (Enemy enemy : enemies) {
            if (enemy.getY() > GamePanel.HEIGHT) {
                toRemove.add(enemy);
                loseLife();
            }
        }
        enemies.removeAll(toRemove);

        // If active target was removed (reached bottom), clear it
        if (activeTarget != null && !enemies.contains(activeTarget)) {
            activeTarget = null;
        }

        // Update laser shots - remove expired
        laserShots.removeIf(laser -> laser.isExpired());
    }

    // Screen shake helper
    private void triggerScreenShake() {
        shakeStartTime = System.currentTimeMillis();
    }

    private void updateScreenShake() {
        if (shakeStartTime == 0) return;

        long elapsed = System.currentTimeMillis() - shakeStartTime;
        if (elapsed >= SHAKE_DURATION_MS) {
            shakeStartTime = 0;
            shakeOffsetX = 0;
            shakeOffsetY = 0;
            return;
        }

        // Fade out shake intensity over time
        float progress = (float) elapsed / SHAKE_DURATION_MS;
        float currentIntensity = SHAKE_INTENSITY * (1.0f - progress);

        shakeOffsetX = (int) (random.nextFloat() * currentIntensity * 2 - currentIntensity);
        shakeOffsetY = (int) (random.nextFloat() * currentIntensity * 2 - currentIntensity);
    }

    // Score popup helpers
    private void addScorePopup(int x, int y, int points) {
        scorePopups.add(new ScorePopup(x, y, points));
    }

    private void updateScorePopups() {
        for (ScorePopup popup : scorePopups) {
            popup.update();
        }
        scorePopups.removeIf(popup -> popup.isExpired());
    }

    private void updateParticles() {
        for (Particle p : particles) {
            p.update();
        }
        particles.removeIf(p -> p.isExpired());
    }

    private void updateTransitionFade() {
        if (transitionFadeStartTime == 0) return;
        long elapsed = System.currentTimeMillis() - transitionFadeStartTime;
        if (elapsed >= TRANSITION_FADE_DURATION_MS) {
            // Switch direction or end transition
            if (transitionFadingOut) {
                // Fade out complete, start fade in
                transitionFadingOut = false;
                transitionFadeStartTime = System.currentTimeMillis();
            } else {
                // Fade in complete, end transition
                transitionFadeStartTime = 0;
            }
        }
    }

    // Getters for view
    public int getShakeOffsetX() { return shakeOffsetX; }
    public int getShakeOffsetY() { return shakeOffsetY; }
    public List<ScorePopup> getScorePopups() { return scorePopups; }
    public List<Particle> getParticles() { return particles; }
    public boolean isTransitionFading() { return transitionFadeStartTime != 0; }
    public boolean isTransitionFadingOut() { return transitionFadingOut; }
    public long getTransitionFadeStartTime() { return transitionFadeStartTime; }
    public static int getTransitionFadeDurationMs() { return TRANSITION_FADE_DURATION_MS; }

    // WaveManager.EnemySpawner implementation
    @Override
    public void spawnEnemy(WaveConfig config, int x, String type) {
        Enemy newEnemy = createEnemyByType(type, 0);
        newEnemy.setSpeedMultiplier(config.speedMultiplier);

        // Moving enemies need extra room on the right to sway
        int sway = type.equals("MOVING") ? 40 : 0;
        int maxX = GamePanel.WIDTH - getEnemyWidth(newEnemy) - 20 - sway;

        // Try up to 30 random spots and keep the first free one
        for (int attempt = 0; attempt < 30; attempt++) {
            newEnemy.setX(20 + random.nextInt(maxX - 20 + 1));
            if (!overlapsOtherEnemy(newEnemy)) break;
        }

        enemies.add(newEnemy);

        if (activeTarget == null) {
            selectNewTarget();
        }
    }

    // Checks only enemies still near the top, where new ones appear
    private boolean overlapsOtherEnemy(Enemy newEnemy) {
        int left = newEnemy.getX();
        int right = left + getEnemyWidth(newEnemy);

        for (Enemy other : enemies) {
            int otherLeft = other.getX();
            int otherRight = otherLeft + getEnemyWidth(other);

            if (other.getY() < 60 && left < otherRight + 20 && right + 20 > otherLeft) {
                return true;
            }
        }
        return false;
    }

    @Override
    public int getActiveEnemyCount() {
        int count = 0;
        for (Enemy e : enemies) {
            if (!e.isDestroyed()) count++;
        }
        return count;
    }

    // WaveManager.WaveTransitionListener implementation
    private void startTransitionFade() {
    transitionFadeStartTime = System.currentTimeMillis();
    transitionFadingOut = true;
    }

    // Helper to get enemy word width in pixels
    private int getEnemyWidth(Enemy enemy) {
        return ENEMY_FM.stringWidth(enemy.getWord());
    }

    private int getEnemyCenterX(Enemy enemy) {
        return enemy.getX() + getEnemyWidth(enemy) / 2;
    }   

    // Helper to create enemy by type
    private Enemy createEnemyByType(String type, int x) {
        switch (type) {
            case "SLOW":
                return new EnemyTypes.SlowEnemy(x);
            case "MOVING":
                return new EnemyTypes.MovingEnemy(x);
            case "FLASH":
            default:
                return new EnemyTypes.FlashEnemy(x);
        }
    }

    private void selectNewTarget() {
        activeTarget = null;
        int lowestY = -1; // Highest Y value = closest to bottom

        for (Enemy e : enemies) {
            if (!e.isDestroyed() && e.getY() > lowestY) {
                lowestY = e.getY();
                activeTarget = e;
            }
        }
    }

    public void onKeyTyped(char c) {
        if (paused || gameOver) return;

        // If we have an active target with progress, LOCK to it
        if (activeTarget != null && !activeTarget.isDestroyed() && activeTarget.getTypedCount() > 0) {
            // Verify the keystroke matches the locked target's next character
            char nextChar = activeTarget.getWord().charAt(activeTarget.getTypedCount());
            if (Character.toLowerCase(nextChar) != Character.toLowerCase(c)) {
                activeTarget.triggerFlash(false); // Wrong key - red flash on target
                return; // Wrong key for locked target - ignore
            }
            processKeystroke(activeTarget, c);
            return;
        }

        // No locked target - find a new one to start
        List<Enemy> candidates = new ArrayList<>();
        for (Enemy e : enemies) {
            if (!e.isDestroyed() && e.getTypedCount() < e.getWord().length()) {
                char nextChar = e.getWord().charAt(e.getTypedCount());
                if (Character.toLowerCase(nextChar) == Character.toLowerCase(c)) {
                    candidates.add(e);
                }
            }
        }

        if (candidates.isEmpty()) {
            // No matching enemy - could trigger flash on nearest enemy or just ignore
            return; // No matching enemy - ignore keystroke
        }

        // Select the lowest enemy (closest to bottom) among matches
        activeTarget = null;
        int lowestY = -1;
        for (Enemy e : candidates) {
            if (e.getY() > lowestY) {
                lowestY = e.getY();
                activeTarget = e;
            }
        }

        if (activeTarget == null) return;

        // Start typing the new target
        processKeystroke(activeTarget, c);
    }

    private boolean processKeystroke(Enemy target, char c) {
        if (target == null || target.isDestroyed()) return false;

        // Verify the keystroke matches the target's next character
        char nextChar = target.getWord().charAt(target.getTypedCount());
        if (Character.toLowerCase(nextChar) != Character.toLowerCase(c)) {
            return false; // Wrong key
        }

        // Correct key for target
        target.type(c);

        // Fire laser for correct keystroke
        fireLaser();

        if (target.isDestroyed()) {
            score += target.getWord().length() * target.getScorePerLetter();

            // Add score popup at enemy center position
            addScorePopup(getEnemyCenterX(target), target.getY(), target.getWord().length() * target.getScorePerLetter());

            // Add explosion particles at enemy position
            Color enemyColor = target.getColor();
            for (int i = 0; i < 20; i++) {
                particles.add(new Particle(getEnemyCenterX(target), target.getY(), enemyColor));
            }

            // Sound effect
            SoundManager.getInstance().playEnemyDestroy();

            enemies.remove(target);
            if (activeTarget == target) {
                activeTarget = null;
            }
            // Screen shake when enemy destroyed
            triggerScreenShake();
            return true; // Target destroyed
        }
        return false;
    }

    private void loseLife() {
        lives--;
        if (lives <= 0 && !gameOver) {
            gameOver = true;
            stop();
            if (gameOverListener != null) {
                gameOverListener.run();
            }
        }
        // Screen shake when losing a life
        triggerScreenShake();
    }

    private void fireLaser() {
        if (activeTarget == null) return;

        // Trigger plane tilt based on enemy horizontal position
        int targetX = getEnemyCenterX(activeTarget);   // was: activeTarget.getX()
        int planeCenterX = player.getCenterX();
        if (targetX < planeCenterX) {
            player.tiltLeft();
        } else {
            player.tiltRight();
        }

        // Laser from center of plane (inside the model)
        int startX = player.getCenterX();
        int startY = player.getCenterY();

        // Enemy center (laser target)
        int endX = getEnemyCenterX(activeTarget);      // was: activeTarget.getX()
        int endY = activeTarget.getY();

        laserShots.add(new LaserShot(startX, startY, endX, endY));
        // Sound effect
        SoundManager.getInstance().playLaser();
    }

    // Getters for view
    public Player getPlayer() {
        return player;
    }

    public List<Enemy> getEnemies() {
        return enemies;
    }

    public List<LaserShot> getLaserShots() {
        return laserShots;
    }

    public int getScore() {
        return score;
    }

    public int getLives() {
        return lives;
    }

    public int getWave() {
        return waveManager.getCurrentWave();
    }

    public boolean isGameOver() {
        return gameOver;
    }
    public boolean isPaused() {
        return paused;
    }

    public boolean isInWaveTransition() {
        return waveManager.isInTransition();
    }

    public String getWaveTransitionText() {
        return waveManager.getTransitionText();
    }
    // For rendering: indicate which enemy is the active target
    public Enemy getActiveTarget() { return activeTarget; }
}