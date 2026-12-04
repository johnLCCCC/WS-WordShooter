package game;

/**
 * Simple callback interface for high score loading.
 * Replaces generic Consumer<Integer> for beginner-friendliness.
 */
public interface ScoreCallback {
    void onScoreLoaded(int score);
}