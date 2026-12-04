package game;

import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import javax.swing.Timer;

public class GameManager implements WaveManager.EnemySpawner, WaveManager.WaveTransitionListener {
    private static final int INITIAL_LIVES = 3;
    private static final int MIN_ENEMY_SPACING = 100; // minimum horizontal distance between enemies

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
    private GameOverListener gameOverListener;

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

    public void setGameOverListener(GameOverListener listener) {
        this.gameOverListener = listener;
    }

    public GameManager(GamePanel view) {
        this.view = view;
        this.player = new Player();

        // Initialize wave manager
        this.waveManager = new WaveManager(this);
        this.waveManager.setTransitionListener(this);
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

    public void togglePause() {
        if (paused) resume();
        else pause();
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
        List<LaserShot> expiredLasers = new ArrayList<>();
        for (LaserShot laser : laserShots) {
            if (laser.isExpired()) {
                expiredLasers.add(laser);
            }
        }
        laserShots.removeAll(expiredLasers);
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
        List<ScorePopup> expired = new ArrayList<>();
        for (ScorePopup popup : scorePopups) {
            popup.update();
            if (popup.isExpired()) {
                expired.add(popup);
            }
        }
        scorePopups.removeAll(expired);
    }

    private void updateParticles() {
        List<Particle> expired = new ArrayList<>();
        for (Particle p : particles) {
            p.update();
            if (p.isExpired()) {
                expired.add(p);
            }
        }
        particles.removeAll(expired);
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
        int maxAttempts = 30;

        // For MOVING, account for sway range (±40px)
        int swayBuffer = (type.equals("MOVING")) ? 40 : 0;

        // Create temp enemy to get its word width
        Enemy tempEnemy = createEnemyByType(type, 0);
        int enemyWidth = getEnemyWidth(tempEnemy);
        int requiredSpacing = MIN_ENEMY_SPACING + enemyWidth / 2 + swayBuffer;

        // Find a position that doesn't overlap with existing enemies
        int candidateX = -1;
        for (int attempt = 0; attempt < maxAttempts; attempt++) {
            int testX = 20 + random.nextInt(GamePanel.WIDTH - 120);
            boolean overlaps = false;

            for (Enemy existing : enemies) {
                if (existing.isDestroyed()) continue;

                int existingWidth = getEnemyWidth(existing);
                int existingSwayBuffer = (existing instanceof EnemyTypes.MovingEnemy) ? 40 : 0;
                int existingRequiredSpacing = MIN_ENEMY_SPACING + existingWidth / 2 + existingSwayBuffer;

                // Check horizontal overlap with buffer
                int requiredSpace = (requiredSpacing + existingRequiredSpacing) / 2;
                if (Math.abs(existing.getX() - testX) < requiredSpace) {
                    overlaps = true;
                    break;
                }

                // Check vertical overlap (same Y range = potential overlap)
                if (Math.abs(existing.getY() - 0) < 40) { // New enemies start at y=0
                    if (Math.abs(existing.getX() - testX) < requiredSpace) {
                        overlaps = true;
                        break;
                    }
                }
            }

            if (!overlaps) {
                candidateX = testX;
                break;
            }
        }

        // Fallback: find any valid position, or use leftmost valid
        if (candidateX == -1) {
            // Try to find gaps between existing enemies
            candidateX = findGapBetweenEnemies(requiredSpacing);
            if (candidateX == -1) {
                candidateX = 20 + random.nextInt(GamePanel.WIDTH - 120);
            }
        }

        // Create enemy at final position
        Enemy newEnemy = createEnemyByType(type, candidateX);
        enemies.add(newEnemy);

        // If no active target, auto-select this new enemy (or the lowest one)
        if (activeTarget == null) {
            selectNewTarget();
        }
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
    @Override
    public void onWaveStart(int waveNumber) {
        // Wave started - could add visual effect here
    }

    @Override
    public void onWaveComplete(int waveNumber) {
        // Wave completed - could add bonus score here
    }

    @Override
    public void onWaveTransition(int nextWaveNumber) {
        // Start fade-out for wave transition
        transitionFadeStartTime = System.currentTimeMillis();
        transitionFadingOut = true;
    }

    // Helper to get enemy word width in pixels
    private int getEnemyWidth(Enemy enemy) {
        return ENEMY_FM.stringWidth(enemy.getWord());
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

    // Find a gap between existing enemies for new spawn
    private int findGapBetweenEnemies(int requiredSpacing) {
        // Sort enemies by X position
        List<Enemy> sorted = new ArrayList<>(enemies);
        sorted.sort((e1, e2) -> Integer.compare(e1.getX(), e2.getX()));

        // Check gap from left edge
        if (sorted.isEmpty() || sorted.get(0).getX() - requiredSpacing >= 20) {
            return 20;
        }

        // Check gaps between enemies
        for (int i = 0; i < sorted.size() - 1; i++) {
            Enemy left = sorted.get(i);
            Enemy right = sorted.get(i + 1);
            int gap = right.getX() - left.getX() - getEnemyWidth(left) / 2 - getEnemyWidth(right) / 2;
            if (gap >= requiredSpacing) {
                return left.getX() + getEnemyWidth(left) / 2 + requiredSpacing / 2;
            }
        }

        // Check gap from right edge
        if (!sorted.isEmpty()) {
            Enemy last = sorted.get(sorted.size() - 1);
            int lastRight = last.getX() + getEnemyWidth(last) / 2;
            if (GamePanel.WIDTH - 20 - lastRight >= requiredSpacing) {
                return lastRight + requiredSpacing / 2;
            }
        }

        return -1; // No gap found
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
            addScorePopup(activeTarget.getX(), activeTarget.getY(), target.getWord().length() * target.getScorePerLetter());

            // Add explosion particles at enemy position
            Color enemyColor = target.getColor();
            particles.add(new Particle(activeTarget.getX(), activeTarget.getY(), enemyColor));

            // Sound effect
            SoundManager.getInstance().playEnemyDestroy();

            enemies.remove(target);
            waveManager.onEnemyDestroyed();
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
                gameOverListener.onGameOver();
            }
        }
        // Screen shake when losing a life
        triggerScreenShake();
    }

    private void fireLaser() {
        if (activeTarget == null) return;

        // Trigger plane tilt based on enemy horizontal position
        int targetX = activeTarget.getX();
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
        int endX = activeTarget.getX();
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

    public long getWaveTransitionTimeRemaining() {
        return waveManager.getTransitionTimeRemaining();
    }
    // For rendering: indicate which enemy is the active target
    public Enemy getActiveTarget() { return activeTarget; }
}