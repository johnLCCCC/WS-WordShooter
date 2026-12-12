package game;

import java.awt.*;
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
    // Lasers, score popups and particles all live in ONE list (polymorphism)
    private List<Effect> effects = new ArrayList<>();
    private Random random = new Random();

    private int score = 0;
    private int lives = INITIAL_LIVES;
    private boolean gameOver = false;
    private boolean paused = false;

    private Timer gameTimer;

    private GamePanel view; // used to repaint the screen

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
        gameTimer = new Timer(16, e -> {
            if (!paused && !gameOver) {
                update();
                view.repaint();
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
        activeTarget = null;
        score = 0;
        lives = INITIAL_LIVES;
        gameOver = false;
        paused = false;
        effects.clear();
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

        // Update all effects (lasers, popups, particles)
        updateEffects();

        // Update transition fade
        updateTransitionFade();

        // Move enemies
        for (Enemy enemy : enemies) {
            enemy.move();
        }

        // Check if any enemies reached the bottom of the screen
        for (int i = enemies.size() - 1; i >= 0; i--) {
            Enemy current = enemies.get(i);

            boolean reachedBottom = current.getY() > GamePanel.HEIGHT;
            if (reachedBottom) {
                enemies.remove(i);
                loseLife();
            }
        }

        // Clear the active target if it is no longer on screen
        if (activeTarget != null) {
            boolean targetStillExists = enemies.contains(activeTarget);

            if (!targetStillExists) {
                activeTarget = null;
            }
        }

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

    // One loop updates every kind of effect. We don't need to know which kind it is.
    private void updateEffects() {
        for (Effect effect : effects) {
            effect.update();
        }
        effects.removeIf(effect -> effect.isExpired());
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
    public List<Effect> getEffects() { return effects; }
    public boolean isTransitionFading() { return transitionFadeStartTime != 0; }
    public boolean isTransitionFadingOut() { return transitionFadingOut; }
    public long getTransitionFadeStartTime() { return transitionFadeStartTime; }
    public static int getTransitionFadeDurationMs() { return TRANSITION_FADE_DURATION_MS; }

    // WaveManager.EnemySpawner implementation
    @Override
    public void spawnEnemy(WaveConfig config, String type) {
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

    // Starts the fade between waves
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

    // True if c is the next letter this enemy is waiting for (ignores upper/lower case)
    private boolean matchesNextChar(Enemy e, char c) {
        if (e.getTypedCount() >= e.getWord().length()) return false;
        char nextChar = e.getWord().charAt(e.getTypedCount());
        return Character.toLowerCase(nextChar) == Character.toLowerCase(c);
    }

    public void onKeyTyped(char c) {
        if (paused || gameOver) {
            return;
        }

        // 1. Check if we are already locked onto an enemy
        boolean hasActiveTarget = activeTarget != null 
                            && !activeTarget.isDestroyed() 
                            && activeTarget.getTypedCount() > 0;

        if (hasActiveTarget) {
            if (matchesNextChar(activeTarget, c)) {
                processKeystroke(activeTarget, c);
            } else {
                activeTarget.triggerFlash(false); // Wrong key: flash red
            }
            return;
        }

        // 2. If not locked on, find the lowest matching enemy
        Enemy lowest = null;

        for (int i = 0; i < enemies.size(); i++) {
            Enemy current = enemies.get(i);

            // Skip destroyed enemies or ones that don't start with the typed letter
            if (current.isDestroyed() || !matchesNextChar(current, c)) {
                continue;
            }

            // Keep track of the enemy closest to the bottom (highest Y value)
            if (lowest == null || current.getY() > lowest.getY()) {
                lowest = current;
            }
    }

    // 3. Lock onto the enemy and process the hit (if we found one)
    if (lowest != null) {
        activeTarget = lowest;
        processKeystroke(lowest, c);
    }
}
 
    // Types one letter into the target. If that finishes the word, destroy the enemy.
    private void processKeystroke(Enemy target, char c) {
        // 1. Hit the enemy with the typed letter
        target.type(c);
        fireLaser();

        // 2. If the enemy is still alive, stop here
        if (!target.isDestroyed()) {
            return;
        }

        // 3. Calculate and add the points
        int wordLength = target.getWord().length();
        int letterPoints = wordLength * target.getScorePerLetter();
        int totalPoints = letterPoints + target.getBonusPoints();
        score = score + totalPoints;

        // 4. Create the score popup and explosion particles
        int centerX = getEnemyCenterX(target);
        int enemyY = target.getY();

        ScorePopup popup = new ScorePopup(centerX, enemyY, totalPoints);
        effects.add(popup);

        int particleCount = target.getParticleCount();
        for (int i = 0; i < particleCount; i++) {
            Particle p = new Particle(centerX, enemyY, target.getColor());
            effects.add(p);
        }

        // 5. Play sound, remove the enemy, and shake the screen
        SoundManager.getInstance().playEnemyDestroy();
        enemies.remove(target);

        if (activeTarget == target) {
            activeTarget = null;
        }

        triggerScreenShake();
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

        // Tilt the plane toward the enemy, then shoot from the nose of the plane
        int endX = getEnemyCenterX(activeTarget);
        if (endX < player.getCenterX()) {
            player.tiltLeft();
        } else {
            player.tiltRight();
        }

        effects.add(new LaserShot(player.getNoseX(), player.getNoseY(), endX, activeTarget.getY()));
        SoundManager.getInstance().playLaser();
    }

    // Getters for view
    public Player getPlayer() { return player; }

    public List<Enemy> getEnemies() { return enemies; }

    public int getScore() { return score; }

    public int getLives() { return lives; }

    public int getWave() { return waveManager.getCurrentWave(); }

    public boolean isGameOver() { return gameOver; }
    public boolean isPaused() { return paused; }

    public boolean isInWaveTransition() { return waveManager.isInTransition(); }

    public String getWaveTransitionText() { return waveManager.getTransitionText(); }
    // For rendering: indicate which enemy is the active target
    public Enemy getActiveTarget() { return activeTarget; }
}