package game;

import javax.swing.*;
import java.awt.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;

public class GameFrame extends JFrame {

    private CardLayout cards;
    private JPanel screens;
    private MenuPanel menuPanel;
    private GamePanel gamePanel;
    private PausePanel pausePanel;
    private GameOverPanel gameOverPanel;

    public GameFrame() {
        setTitle("WS - WordShooter");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);

        // Card layout that holds the screens
        cards = new CardLayout();
        screens = new JPanel(cards);

        // Create all panels
        menuPanel = new MenuPanel();
        gamePanel = new GamePanel();
        pausePanel = new PausePanel();
        gameOverPanel = new GameOverPanel();

        // Set game over callback
        gamePanel.setGameOverCallback(() -> showGameOver());

        // Set pause callback
        gamePanel.setPauseCallback(() -> showPause());

        // Add all screens
        screens.add(menuPanel, "MENU");
        screens.add(gamePanel, "GAME");
        screens.add(pausePanel, "PAUSE");
        screens.add(gameOverPanel, "GAME_OVER");

        // ===== MENU -> GAME =====
        menuPanel.getPlayButton().addActionListener(e -> {
            showGame();
        });

        // ===== SETTINGS BUTTON (Menu) - placeholder =====
        menuPanel.getSettingsButton().addActionListener(e -> {
            System.out.println("Settings clicked from menu");
        });

        // ===== PAUSE PANEL BUTTONS =====
        pausePanel.getContinueButton().addActionListener(e -> {
            resumeGame();
        });

        pausePanel.getExitButton().addActionListener(e -> {
            showMenu();
        });

        // ===== GAME OVER PANEL BUTTONS =====
        gameOverPanel.getRetryButton().addActionListener(e -> {
            retryGame();
        });

        gameOverPanel.getMainMenuButton().addActionListener(e -> {
            showMenu();
        });

        // ===== GLOBAL KEY LISTENER (ESC to pause/resume) =====
        addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ESCAPE) {
                    if (isShowing("GAME")) {
                        pauseGame();
                    } else if (isShowing("PAUSE")) {
                        resumeGame();
                    }
                } else if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                    if (isShowing("GAME_OVER")) {
                        retryGame();
                    }
                }
            }
        });
        setFocusable(true);

        add(screens);
        pack();
        setLocationRelativeTo(null);
        setVisible(true);
    }

    private String currentCard = "MENU";

    private void showCard(String cardName) {
        cards.show(screens, cardName);
        currentCard = cardName;
    }

    private boolean isShowing(String cardName) {
        return currentCard.equals(cardName);
    }

    // Navigation methods
    private void showMenu() {
        gamePanel.stopGame();
        gamePanel.resetGame();
        showCard("MENU");
        menuPanel.requestFocusInWindow();
    }

    private void showGame() {
        showCard("GAME");
        gamePanel.startGame();
        gamePanel.requestFocusForGame();
    }

    private void showPause() {
        gamePanel.pauseGame();
        showCard("PAUSE");
        pausePanel.requestFocusInWindow();
    }

    private void showGameOver() {
        gamePanel.stopGame();
        gameOverPanel.setFinalScore(gamePanel.getScore());
        showCard("GAME_OVER");
        gameOverPanel.requestFocusInWindow();
    }

    private void pauseGame() {
        if (isShowing("GAME")) {
            showPause();
        }
    }

    private void resumeGame() {
        if (isShowing("PAUSE")) {
            gamePanel.resumeGame();
            showCard("GAME");
            gamePanel.requestFocusForGame();
        }
    }

    private void retryGame() {
        if (isShowing("GAME_OVER")) {
            gamePanel.resetGame();
            showCard("GAME");
            gamePanel.requestFocusForGame();
        }
    }
}