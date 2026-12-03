package game;

import javax.swing.*;

public class GameFrame extends JFrame{

    public GameFrame() {
        setTitle("WS - WordShooter");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);

        add(new MenuPanel());
        pack();

        setLocationRelativeTo(null);
        setVisible(true);
    }
}