package game;

import javax.swing.*;

public class Main {
    public static void main(String[] args) {

        //Create window on Swing's UI Thread
        SwingUtilities.invokeLater(() -> new GameFrame());
    }
}