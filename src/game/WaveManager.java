package game;

import java.util.Random;

/**
 * Manages wave progression, spawning, and transitions.
 * Handles wave completion detection and wave transition UI.
 */
public class WaveManager {
    private int currentWave = 1;
    private WaveConfig currentConfig;
    private int enemiesSpawnedThisWave = 0;
    private boolean waveTransitionActive = false;
    private long waveTransitionStartTime = 0;
    private static final int TRANSITION_DURATION_MS = 2000; // 2 seconds

    // Callbacks
    private WaveTransitionListener transitionListener;
    private EnemySpawner enemySpawner;
    private Random random = new Random();

    public interface WaveTransitionListener {
        void onWaveStart(int waveNumber);
        void onWaveComplete(int waveNumber);
        void onWaveTransition(int nextWaveNumber);
    }

    public interface EnemySpawner {
        void spawnEnemy(WaveConfig config, int x, String type);
        int getActiveEnemyCount();
    }

    public WaveManager(EnemySpawner spawner) {
        this.enemySpawner = spawner;
        this.currentConfig = WaveConfig.get(1);
    }

    public void setTransitionListener(WaveTransitionListener listener) {
        this.transitionListener = listener;
    }

    public void start() {
        currentWave = 1;
        enemiesSpawnedThisWave = 0;
        currentConfig = WaveConfig.get(currentWave);
        waveTransitionActive = false;

        if (transitionListener != null) {
            transitionListener.onWaveStart(currentWave);
        }
    }

    public void reset() {
        currentWave = 1;
        enemiesSpawnedThisWave = 0;
        currentConfig = WaveConfig.get(currentWave);
        waveTransitionActive = false;
        waveTransitionStartTime = 0;
    }

    public void update() {
        if (waveTransitionActive) {
            // Check if transition duration elapsed
            if (System.currentTimeMillis() - waveTransitionStartTime >= TRANSITION_DURATION_MS) {
                waveTransitionActive = false;
                // Start the next wave after transition
                currentConfig = WaveConfig.get(currentWave);
                enemiesSpawnedThisWave = 0;

                if (transitionListener != null) {
                    transitionListener.onWaveStart(currentWave);
                }
            }
            return;
        }

        // Check if wave is complete
        if (isWaveComplete()) {
            completeWave();
            return;
        }

        // Spawn enemies if needed
        if (enemiesSpawnedThisWave < currentConfig.totalEnemies) {
            if (enemySpawner.getActiveEnemyCount() < currentConfig.maxConcurrent) {
                spawnEnemy();
            }
        }
    }

    private void spawnEnemy() {
        // Determine enemy type based on wave config probabilities
        double r = random.nextDouble();
        int x = 20 + random.nextInt(GamePanel.WIDTH - 120);

        if (r < currentConfig.flashChance) {
            enemySpawner.spawnEnemy(currentConfig, x, "FLASH");
        } else if (r < currentConfig.flashChance + currentConfig.slowChance) {
            enemySpawner.spawnEnemy(currentConfig, x, "SLOW");
        } else {
            enemySpawner.spawnEnemy(currentConfig, x, "MOVING");
        }

        enemiesSpawnedThisWave++;
    }

    private boolean isWaveComplete() {
        return enemiesSpawnedThisWave >= currentConfig.totalEnemies
            && enemySpawner.getActiveEnemyCount() == 0;
    }

    private void completeWave() {
        if (transitionListener != null) {
            transitionListener.onWaveComplete(currentWave);
        }

        // Check if there's a next wave
        currentWave++;
        currentConfig = WaveConfig.get(currentWave);
        enemiesSpawnedThisWave = 0;

        // Start transition
        waveTransitionActive = true;
        waveTransitionStartTime = System.currentTimeMillis();

        if (transitionListener != null) {
            transitionListener.onWaveTransition(currentWave);
        }
    }

    public void onEnemyDestroyed() {
        // Enemy destroyed - wave completion is tracked via active enemy count
    }

    public boolean isInTransition() {
        return waveTransitionActive;
    }

    public int getCurrentWave() {
        return currentWave;
    }

    public String getTransitionText() {
        return "WAVE " + currentWave;
    }

    public long getTransitionTimeRemaining() {
        if (!waveTransitionActive) return 0;
        long elapsed = System.currentTimeMillis() - waveTransitionStartTime;
        return Math.max(0, TRANSITION_DURATION_MS - elapsed);
    }

    public WaveConfig getCurrentConfig() {
        return currentConfig;
    }
}