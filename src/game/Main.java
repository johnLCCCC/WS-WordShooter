package game;

import java.io.File;
import javax.swing.*;

public class Main {
    // The loading screen stays at least this long (milliseconds), so it never just flashes by
    private static final int MIN_SHOW_MS = 1500;

    public static void main(String[] args) {
        //Create window on Swing's UI Thread
        SwingUtilities.invokeLater(() -> showLoadingScreen());
    }

    private static void showLoadingScreen() {
        LoadingPanel loadingPanel = new LoadingPanel();

        JFrame loadingFrame = new JFrame("WS - WordShooter");
        loadingFrame.setUndecorated(true);   // no title bar
        loadingFrame.add(loadingPanel);
        loadingFrame.pack();
        loadingFrame.setLocationRelativeTo(null);
        loadingFrame.setVisible(true);

        // Do the slow loading on another thread so the loading screen stays responsive
        Thread loader = new Thread(() -> loadEverything(loadingPanel, loadingFrame));
        loader.start();
    }

    // Runs on the loader thread (NOT the Swing thread)
    private static void loadEverything(LoadingPanel panel, JFrame loadingFrame) {
        long startTime = System.currentTimeMillis();

        // Step 1: load every image (0% to 70%)
        String[] imageFiles = new File("src/assets/images").list();
        if (imageFiles == null) {
            imageFiles = new String[0];
        }
        for (int i = 0; i < imageFiles.length; i++) {
            MenuPanel.loadImage(imageFiles[i]);
            int percent = (i + 1) * 70 / imageFiles.length;
            updateScreen(panel, percent, "Loading images...");
        }

        // Step 2: load the sounds (70% to 90%)
        updateScreen(panel, 70, "Loading sounds...");
        SoundManager.getInstance();
        updateScreen(panel, 90, "Building screens...");

        // Step 3: wait if everything was too fast
        long elapsed = System.currentTimeMillis() - startTime;
        if (elapsed < MIN_SHOW_MS) {
            try {
                Thread.sleep(MIN_SHOW_MS - elapsed);
            } catch (InterruptedException e) {
                // nothing to do, just continue
            }
        }

        // Step 4: the game window must be created on the Swing thread
        SwingUtilities.invokeLater(() -> {
            new GameFrame();
            loadingFrame.dispose();   // close the loading screen
        });
    }

    // Safe way to change the loading screen from the loader thread
    private static void updateScreen(LoadingPanel panel, int percent, String message) {
        SwingUtilities.invokeLater(() -> panel.setProgress(percent, message));
    }
}