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

    private BufferedImage background;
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

        // Draw HUD
        drawHUD(g);
    }

    private void drawHUD(Graphics g) {
        g.setColor(Color.WHITE);

        // HUD info - using cached font
        g.setFont(HUD_FONT);
        g.drawString("Score: " + gameManager.getScore(), 15, 30);
        g.drawString("Lives: " + gameManager.getLives(), 15, 55);
        g.drawString("Wave: " + gameManager.getWave(), 15, 80);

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
            g.setFont(BIG_FONT);
            String msg = gameManager.getWaveTransitionText();
            int msgWidth = g.getFontMetrics().stringWidth(msg);
            g.drawString(msg, (WIDTH - msgWidth) / 2, HEIGHT / 2);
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