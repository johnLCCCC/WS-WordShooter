package game;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;

public class GameFrame extends JFrame {

    private CardLayout cards;
    private JPanel screens;
    private MenuPanel menuPanel;
    private GamePanel gamePanel;
    private PausePanel pausePanel;
    private GameOverPanel gameOverPanel;
    private SettingsPanel settingsPanel;
    private HighScoreManager highScoreManager;
    private SoundManager soundManager;

    public GameFrame() {
        setTitle("WS - WordShooter");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);

        // High score manager (background thread for I/O)
        highScoreManager = new HighScoreManager();
        // Sound manager (singleton)
        soundManager = SoundManager.getInstance();

        // Load high score on startup
        highScoreManager.loadAsync(score -> menuPanel.setHighScore(score));

        // Start background music
        soundManager.playBackgroundMusic();

        // Card layout that holds the screens
        cards = new CardLayout();
        screens = new JPanel(cards);

        // Create all panels
        menuPanel = new MenuPanel();
        gamePanel = new GamePanel();
        pausePanel = new PausePanel();
        gameOverPanel = new GameOverPanel();
        settingsPanel = new SettingsPanel();

        // Set game over callback
        gamePanel.setGameOverCallback(() -> showGameOver());

        // Set pause callback
        gamePanel.setPauseCallback(() -> showPause());

        // Add all screens
        screens.add(menuPanel, "MENU");
        screens.add(gamePanel, "GAME");
        screens.add(pausePanel, "PAUSE");
        screens.add(gameOverPanel, "GAME_OVER");
        screens.add(settingsPanel, "SETTINGS");

        // ===== MENU -> GAME =====
        menuPanel.getPlayButton().addActionListener(e -> {
            showGame();
        });

        // ===== MENU -> SETTINGS =====
        menuPanel.getSettingsButton().addActionListener(e -> {
            settingsPanel.refreshVolume();
            showCard("SETTINGS");
        });

        // ===== SETTINGS -> MENU =====
        settingsPanel.getBackButton().addActionListener(e -> {
            showCard("MENU");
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

        // ===== KEY BINDINGS (works regardless of focus) =====
        setupKeyBindings();

        // Clean shutdown of background thread
        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosing(java.awt.event.WindowEvent e) {
                highScoreManager.shutdown();
                soundManager.shutdown();
            }
        });

        add(screens);
        pack();
        setLocationRelativeTo(null);
        setVisible(true);
    }

    private void setupKeyBindings() {
        // Use root pane's input map with WHEN_IN_FOCUSED_WINDOW
        // so keys work regardless of which component has focus
        JRootPane rootPane = getRootPane();
        InputMap inputMap = rootPane.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW);
        ActionMap actionMap = rootPane.getActionMap();

        // ESC - toggle pause in GAME, resume in PAUSE
        inputMap.put(KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), "togglePause");
        actionMap.put("togglePause", new AbstractAction() {
            @Override public void actionPerformed(ActionEvent e) { handleEscape(); }
        });

        // ENTER - retry from GAME_OVER
        inputMap.put(KeyStroke.getKeyStroke(KeyEvent.VK_ENTER, 0), "retryGame");
        actionMap.put("retryGame", new AbstractAction() {
            @Override public void actionPerformed(ActionEvent e) { handleEnter(); }
        });
    }

    private void handleEscape() {
        if (isShowing("GAME")) {
            pauseGame();
        } else if (isShowing("PAUSE")) {
            resumeGame();
        } else if (isShowing("SETTINGS")) {
            showCard("MENU");
        }
    }

    private void handleEnter() {
        if (isShowing("GAME_OVER")) {
            retryGame();
        }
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
        pausePanel.refreshVolume();
        showCard("PAUSE");
        pausePanel.requestFocusInWindow();
    }

    private void showGameOver() {
        gamePanel.stopGame();
        int finalScore = gamePanel.getScore();
        gameOverPanel.setFinalScore(finalScore);

        // Save high score async (background thread)
        highScoreManager.saveAsync(finalScore);
        // Reload and update menu
        highScoreManager.loadAsync(score -> menuPanel.setHighScore(score));

        // Play game over sound
        SoundManager.getInstance().playGameOver();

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
            gamePanel.startGame();
            gamePanel.requestFocusForGame();
        }
    }
}