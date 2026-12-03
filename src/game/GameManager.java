package game;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import javax.swing.Timer;

public class GameManager implements WaveManager.EnemySpawner, WaveManager.WaveTransitionListener {
    private static final int INITIAL_LIVES = 3;
    private static final int MIN_ENEMY_SPACING = 100; // minimum horizontal distance between enemies

    private Player player;
    private List<Enemy> enemies = new ArrayList<>();
    private List<LaserShot> laserShots = new ArrayList<>();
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

    // WaveManager.EnemySpawner implementation
    @Override
    public void spawnEnemy(WaveConfig config, int x, String type) {
        int maxAttempts = 20;
        int spawnX = x;

        // Find a position that doesn't overlap with existing enemies
        for (int attempt = 0; attempt < maxAttempts; attempt++) {
            int candidateX = 20 + random.nextInt(GamePanel.WIDTH - 120);
            boolean overlaps = false;

            for (Enemy existing : enemies) {
                if (Math.abs(existing.getX() - candidateX) < MIN_ENEMY_SPACING) {
                    overlaps = true;
                    break;
                }
            }

            if (!overlaps) {
                spawnX = candidateX;
                break;
            }
        }

        // Fallback: if all attempts overlap, just use random position
        if (spawnX == -1) {
            spawnX = 20 + random.nextInt(GamePanel.WIDTH - 120);
        }

        // Create enemy based on type
        Enemy newEnemy;
        switch (type) {
            case "SLOW":
                newEnemy = new EnemyTypes.SlowEnemy(spawnX);
                break;
            case "HUSH":
                newEnemy = new EnemyTypes.HushEnemy(spawnX);
                break;
            case "FLASH":
            default:
                newEnemy = new EnemyTypes.FlashEnemy(spawnX);
                break;
        }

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
        // Wave transition started - UI will show "WAVE X"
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
        int typedBefore = target.getTypedCount();
        target.type(c);
        int typedAfter = target.getTypedCount();

        if (typedAfter > typedBefore) {
            fireLaser();
        }

        if (target.isDestroyed()) {
            score += target.getWord().length() * target.getScorePerLetter();
            enemies.remove(target);
            waveManager.onEnemyDestroyed();
            if (activeTarget == target) {
                activeTarget = null;
            }
            return true; // Target destroyed
        }
        return false;
    }

    private void fireLaser() {
        if (activeTarget == null) return;

        // Plane center (laser origin)
        int startX = player.getCenterX();
        int startY = player.getTopY();  // Top of plane

        // Enemy center (laser target)
        int endX = activeTarget.getX();
        int endY = activeTarget.getY();

        laserShots.add(new LaserShot(startX, startY, endX, endY));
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