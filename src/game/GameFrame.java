package game;

import javax.swing.*;
import java.awt.*;

public class GameFrame extends JFrame{

    public GameFrame() {
        setTitle("WS - WordShooter");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);

        //card layout that holds the screen
        CardLayout cards = new CardLayout();
        JPanel screens = new JPanel(cards);

        MenuPanel menu = new MenuPanel();
        GamePanel game = new GamePanel();

        screens.add(menu, "MENU");
        screens.add(game,"GAME");

        menu.getPlayButton().addActionListener(e -> cards.show(screens, "GAME"));

        add(screens);
        pack();
        setLocationRelativeTo(null);
        setVisible(true);
    }
}