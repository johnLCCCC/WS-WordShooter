package game;

// An Effect that lives for a fixed time and then disappears.
// It keeps the timing code in one place, so Particle, ScorePopup and LaserShot don't repeat it.
public abstract class TimedEffect implements Effect {
    private final long spawnTime = System.currentTimeMillis();
    private final int durationMs;

    protected TimedEffect(int durationMs) {
        this.durationMs = durationMs;
    }

    // Default: nothing to update. Subclasses override this if they move.
    @Override
    public void update() {
    }

    @Override
    public boolean isExpired() {
        return System.currentTimeMillis() - spawnTime > durationMs;
    }

    // 0.0 = just appeared, 1.0 = finished
    protected float getProgress() {
        float progress = (float) (System.currentTimeMillis() - spawnTime) / durationMs;
        if (progress > 1.0f) return 1.0f;
        return progress;
    }

    // 255 = fully visible, 0 = invisible (fades out as the effect ages)
    protected int getAlpha() {
        return (int) (255 * (1.0f - getProgress()));
    }
}