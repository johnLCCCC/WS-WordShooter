package game;

import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.awt.event.*;

public class GamePanel extends JPanel {
    public static final int WIDTH = 525;
    public static final int HEIGHT = 700;

    // Cache fonts to avoid creating new objects every frame
    private static final Font HUD_FONT = new Font("Monospaced", Font.BOLD, 18);
    private static final Font BIG_FONT = new Font("Monospaced", Font.BOLD, 48);
    private static final Font SMALL_FONT = new Font("Monospaced", Font.PLAIN, 18);

    // Keystroke flash duration (matches GameManager)
    private static final int KEY_FLASH_DURATION_MS = 100;

    private BufferedImage background;
    private BufferedImage heartsImage;
    private GameManager gameManager;
    private JButton settingsButton;

    // Callback for GameFrame to handle game over
    private GameOverCallback gameOverCallback;

    public interface GameOverCallback {
        void onGameOver();
    }

    public void setGameOverCallback(GameOverCallback callback) {
        this.gameOverCallback = callback;
    }

    // Callback for pause
    private PauseCallback pauseCallback;

    public interface PauseCallback {
        void onPause();
    }

    public void setPauseCallback(PauseCallback callback) {
        this.pauseCallback = callback;
    }

    public GamePanel() {
        setPreferredSize(new Dimension(WIDTH, HEIGHT));
        setBackground(Color.BLACK);
        setLayout(null);

        background = MenuPanel.loadImage("gameBG.png");
        heartsImage = MenuPanel.loadImage("threeHearts.png");
        gameManager = new GameManager(this);

        // Set game over listener
        gameManager.setGameOverListener(() -> {
            if (gameOverCallback != null) {
                gameOverCallback.onGameOver();
            }
        });

        settingsButton = MenuPanel.createButton("settingBTN.png", 60);
        settingsButton.setBounds(WIDTH - settingsButton.getWidth() - 15, 15,
                                 settingsButton.getWidth(), settingsButton.getHeight());

        // Settings button pauses the game
        settingsButton.addActionListener(e -> {
            SoundManager.getInstance().playClick();
            if (!gameManager.isPaused() && !gameManager.isGameOver()) {
                gameManager.pause();
                if (pauseCallback != null) {
                    pauseCallback.onPause();
                }
            }
        });
        add(settingsButton);

        setFocusable(true);
        settingsButton.setFocusable(false);

        addKeyListener(new KeyAdapter() {
            @Override
            public void keyTyped(KeyEvent e) {
                gameManager.onKeyTyped(e.getKeyChar());
                repaint();
            }
        });

        addComponentListener(new ComponentAdapter() {
            @Override
            public void componentShown(ComponentEvent e) {
                requestFocusInWindow();
                if (!gameManager.isPaused() && !gameManager.isGameOver()) {
                    gameManager.start();
                }
            }
        });
    }

    public void startGame() {
        gameManager.start();
    }

    public void stopGame() {
        gameManager.stop();
    }

    public void pauseGame() {
        gameManager.pause();
    }

    public void resumeGame() {
        gameManager.resume();
    }

    public void resetGame() {
        gameManager.reset();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        // Apply screen shake by translating graphics
        Graphics2D g2d = (Graphics2D) g;
        int shakeX = gameManager.getShakeOffsetX();
        int shakeY = gameManager.getShakeOffsetY();
        if (shakeX != 0 || shakeY != 0) {
            g2d.translate(shakeX, shakeY);
        }

        g.drawImage(background, 0, 0, WIDTH, HEIGHT, null);

        // Draw player
        gameManager.getPlayer().draw(g);

        // Draw all enemies
        Enemy activeTarget = gameManager.getActiveTarget();
        for (Enemy enemy : gameManager.getEnemies()) {
            enemy.draw(g, enemy == activeTarget);
        }

        // Draw laser shots
        for (LaserShot laser : gameManager.getLaserShots()) {
            laser.draw(g);
        }

        // Draw score popups
        for (ScorePopup popup : gameManager.getScorePopups()) {
            popup.draw(g);
        }

        // Draw explosion particles
        for (Particle p : gameManager.getParticles()) {
            p.draw(g);
        }

        // Reset translation for HUD (so HUD doesn't shake)
        if (shakeX != 0 || shakeY != 0) {
            g2d.translate(-shakeX, -shakeY);
        }

        // Draw HUD
        drawHUD(g);
    }

    private void drawHUD(Graphics g) {
        g.setColor(Color.WHITE);

        // HUD info - using cached font
        g.setFont(HUD_FONT);
        g.drawString("Score: " + gameManager.getScore(), 15, 30);
        g.drawString("Wave: " + gameManager.getWave(), 15, 55);

        // Draw lives as heart icons (using threeHearts.png)
        drawLives(g);

        if (gameManager.isGameOver()) {
            g.setFont(BIG_FONT);
            String msg = "GAME OVER";
            int msgWidth = g.getFontMetrics().stringWidth(msg);
            g.drawString(msg, (WIDTH - msgWidth) / 2, HEIGHT / 2);
            g.setFont(SMALL_FONT);
            String retry = "Press ENTER to retry";
            int retryWidth = g.getFontMetrics().stringWidth(retry);
            g.drawString(retry, (WIDTH - retryWidth) / 2, HEIGHT / 2 + 40);
        } else if (gameManager.isPaused()) {
            g.setFont(BIG_FONT);
            String msg = "PAUSED";
            int msgWidth = g.getFontMetrics().stringWidth(msg);
            g.drawString(msg, (WIDTH - msgWidth) / 2, HEIGHT / 2);
        } else if (gameManager.isInWaveTransition()) {
            // Draw wave transition with fade effect
            drawWaveTransition(g);
        }
    }

    private void drawWaveTransition(Graphics g) {
        if (!gameManager.isTransitionFading()) return;

        Graphics2D g2d = (Graphics2D) g.create();
        long elapsed = System.currentTimeMillis() - gameManager.getTransitionFadeStartTime();
        float progress = Math.min(1.0f, (float) elapsed / GameManager.getTransitionFadeDurationMs());

        if (gameManager.isTransitionFadingOut()) {
            // Fade to black
            int alpha = (int) (255 * progress);
            g2d.setColor(new Color(0, 0, 0, alpha));
            g2d.fillRect(0, 0, WIDTH, HEIGHT);
        } else {
            // Fade from black
            int alpha = (int) (255 * (1.0f - progress));
            g2d.setColor(new Color(0, 0, 0, alpha));
            g2d.fillRect(0, 0, WIDTH, HEIGHT);

            // Draw wave text during fade in
            g2d.setFont(BIG_FONT);
            g2d.setColor(Color.WHITE);
            String msg = gameManager.getWaveTransitionText();
            int msgWidth = g2d.getFontMetrics().stringWidth(msg);
            g2d.drawString(msg, (WIDTH - msgWidth) / 2, HEIGHT / 2);
        }
        g2d.dispose();
    }

    private void drawLives(Graphics g) {
        if (heartsImage == null) return;

        int lives = gameManager.getLives();
        if (lives <= 0) return;

        // threeHearts.png layout: assume horizontal strip of 3 hearts
        int heartCount = 3;
        int heartWidth = heartsImage.getWidth() / heartCount;
        int heartHeight = heartsImage.getHeight();

        // Scale to desired display size
        int displayHeight = 30;
        int displayWidth = heartWidth * displayHeight / heartHeight;

        int startX = 15;
        int y = 85;

        for (int i = 0; i < lives && i < heartCount; i++) {
            // Source: i-th heart in the strip
            int srcX = i * heartWidth;
            // Destination: draw each heart side by side
            int destX = startX + i * (displayWidth + 5); // 5px gap
            g.drawImage(heartsImage, destX, y, destX + displayWidth, y + displayHeight,
                       srcX, 0, srcX + heartWidth, heartHeight, null);
        }
    }

    // For GameManager callback
    public void requestFocusForGame() {
        requestFocusInWindow();
    }

    public int getScore() {
        return gameManager.getScore();
    }
}