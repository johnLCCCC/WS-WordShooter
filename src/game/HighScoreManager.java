package game;

import java.io.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.Consumer;

public class HighScoreManager {
    private final ExecutorService io = Executors.newSingleThreadExecutor();
    private final File file = new File("highscore.dat");

    public void saveAsync(int score) {
        io.submit(() -> {
            int currentHigh = readHighScore();
            if (score > currentHigh) {
                writeHighScore(score);
            }
        });
    }

    public void loadAsync(Consumer<Integer> onLoaded) {
        io.submit(() -> {
            int result = readHighScore();
            javax.swing.SwingUtilities.invokeLater(() -> onLoaded.accept(result));
        });
    }

    private int readHighScore() {
        try (ObjectInputStream in = new ObjectInputStream(new FileInputStream(file))) {
            return in.readInt();
        } catch (IOException e) {
            return 0; // File doesn't exist or corrupt
        }
    }

    private void writeHighScore(int score) {
        try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(file))) {
            out.writeInt(score);
        } catch (IOException e) {
            // Log if needed, but don't crash the game
        }
    }

    public void shutdown() {
        io.shutdown();
    }
}