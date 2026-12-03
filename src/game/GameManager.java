package game;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import javax.swing.Timer;

public class GameManager {
    private static final int INITIAL_LIVES = 3;
    private static final int BASE_SPAWN_INTERVAL = 2000; // ms
    private static final int MIN_SPAWN_INTERVAL = 500;
    private static final int MAX_ENEMIES = 5;
    private static final int MIN_ENEMY_SPACING = 100; // minimum horizontal distance between enemies

    private Player player;
    private WordManager wordManager;
    private List<Enemy> enemies = new ArrayList<>();
    private Random random = new Random();

    private int score = 0;
    private int lives = INITIAL_LIVES;
    private int level = 1;
    private boolean gameOver = false;
    private boolean paused = false;

    private Timer gameTimer;
    private Timer spawnTimer;
    private int spawnInterval = BASE_SPAWN_INTERVAL;

    private GamePanel view; // callback for repaint/requestFocus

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
        this.wordManager = new WordManager();
        this.player = new Player();
    }

    public void start() {
        if (gameTimer != null && gameTimer.isRunning()) return;

        // Main game loop (~60 FPS)
        gameTimer = new Timer(16, e -> {
            if (!paused && !gameOver) {
                update();
                view.repaint();
            }
        });
        gameTimer.start();

        // Enemy spawning
        spawnTimer = new Timer(spawnInterval, e -> {
            if (!paused && !gameOver && enemies.size() < MAX_ENEMIES) {
                spawnEnemy();
            }
        });
        spawnTimer.start();

        // Initial enemy
        spawnEnemy();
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
        if (spawnTimer != null) spawnTimer.stop();
    }

    public void reset() {
        stop();
        enemies.clear();
        activeTarget = null;
        score = 0;
        lives = INITIAL_LIVES;
        level = 1;
        gameOver = false;
        paused = false;
        spawnInterval = BASE_SPAWN_INTERVAL;
        if (spawnTimer != null) spawnTimer.setDelay(spawnInterval);
        start();
    }

    private void update() {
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

        // Increase difficulty over time
        if (score > 0 && score % 500 == 0 && spawnInterval > MIN_SPAWN_INTERVAL) {
            spawnInterval -= 100;
            if (spawnTimer != null) spawnTimer.setDelay(spawnInterval);
            level = (BASE_SPAWN_INTERVAL - spawnInterval) / 100 + 1;
        }
    }

    private void spawnEnemy() {
        int maxAttempts = 20;
        int x = -1;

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
                x = candidateX;
                break;
            }
        }

        // Fallback: if all attempts overlap, just use random position
        if (x == -1) {
            x = 20 + random.nextInt(GamePanel.WIDTH - 120);
        }

        Enemy newEnemy = new Enemy(wordManager.getRandomWord(), x);
        enemies.add(newEnemy);

        // If no active target, auto-select this new enemy (or the lowest one)
        if (activeTarget == null) {
            selectNewTarget();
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

        // If no active target, select one
        if (activeTarget == null || activeTarget.isDestroyed()) {
            selectNewTarget();
            if (activeTarget == null) return;
        }

        // Only the active target receives keystrokes
        activeTarget.type(c);

        if (activeTarget.isDestroyed()) {
            score += activeTarget.getWord().length() * 10;
            enemies.remove(activeTarget);
            spawnEnemy(); // Replace with new enemy
            activeTarget = null; // Will auto-select next on next keystroke or now
            selectNewTarget();
        }
    }

    private void loseLife() {
        lives--;
        if (lives <= 0) {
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

    public int getScore() { 
        return score; 
    }

    public int getLives() { 
        return lives; 
    }

    public int getLevel() { 
        return level; 
    }

    public boolean isGameOver() { 
        return gameOver; 
    }
    public boolean isPaused() { 
        return paused; 
    }
    // For rendering: indicate which enemy is the active target
    public Enemy getActiveTarget() { return activeTarget; }
}