package game;

/**
 * Configuration for a single wave.
 * Defines enemy composition, spawn rates, and difficulty.
 */
public class WaveConfig {
    public final int waveNumber;
    public final int totalEnemies;      // Total enemies to spawn this wave
    public final int maxConcurrent;     // Max enemies on screen at once
    public final double flashChance;     // 0.0 - 1.0
    public final double slowChance;      // 0.0 - 1.0
    public final double movingChance;    // 0.0 - 1.0
    public final double speedMultiplier; // Enemy speed multiplier
    public final int spawnIntervalMs;   // Milliseconds between spawns

    public WaveConfig(int waveNumber, int totalEnemies, int maxConcurrent,
                      double flashChance, double slowChance, double movingChance,
                      double speedMultiplier, int spawnIntervalMs) {
        this.waveNumber = waveNumber;
        this.totalEnemies = totalEnemies;
        this.maxConcurrent = maxConcurrent;
        this.flashChance = flashChance;
        this.slowChance = slowChance;
        this.movingChance = movingChance;
        this.speedMultiplier = speedMultiplier;
        this.spawnIntervalMs = spawnIntervalMs;
    }

    // Predefined waves (ZType-style progression)
     public static final WaveConfig[] WAVES = {
        // wave, total, max on screen, flash, slow, moving, speed, spawn delay (ms)
        new WaveConfig(1,   5, 2, 1.0,  0.0,  0.0,  0.8, 2000),
        new WaveConfig(2,   8, 2, 0.7,  0.3,  0.0,  0.9, 1800),
        new WaveConfig(3,  10, 3, 0.5,  0.5,  0.0,  1.0, 1600),
        new WaveConfig(4,  12, 3, 0.4,  0.4,  0.2,  1.1, 1400),
        new WaveConfig(5,  15, 4, 0.35, 0.35, 0.3,  1.2, 1200),
        new WaveConfig(6,  18, 4, 0.3,  0.3,  0.4,  1.3, 1000),
        new WaveConfig(7,  20, 5, 0.25, 0.35, 0.4,  1.4,  900),
        new WaveConfig(8,  22, 5, 0.2,  0.3,  0.5,  1.5,  800),
        new WaveConfig(9,  25, 5, 0.15, 0.3,  0.55, 1.6,  700),
        new WaveConfig(10, 30, 5, 0.1,  0.25, 0.65, 1.8,  600),
    };

    /**
     * Get wave config for given wave number.
     * Returns last defined wave for numbers beyond predefined.
     */
    public static WaveConfig get(int waveNumber) {
        if (waveNumber <= WAVES.length) {
            return WAVES[waveNumber - 1];
        }
        // Procedural scaling beyond wave 10
        WaveConfig base = WAVES[WAVES.length - 1];
        int extra = waveNumber - WAVES.length;
        return new WaveConfig(
            waveNumber,
            scale(base.totalEnemies, extra, 2, Integer.MAX_VALUE),
            base.maxConcurrent,
            clamp(base.flashChance - extra * 0.01, 0.05, 1.0),
            clamp(base.slowChance - extra * 0.01, 0.2, 1.0),
            clamp(base.movingChance + extra * 0.02, 0.0, 0.8),
            clamp(base.speedMultiplier + extra * 0.05, 0.0, 2.5),
            (int) clamp(base.spawnIntervalMs - extra * 20.0, 300, Integer.MAX_VALUE)
        );
    }

    // Helper to clamp a value between min and max
    private static double clamp(double value, double min, double max) {
        if (value < min) return min;
        if (value > max) return max;
        return value;
    }

    // Helper to scale integer value with cap
    private static int scale(int base, int extra, int perWave, int max) {
        int result = base + extra * perWave;
        if (result > max) return max;
        return result;
    }
}