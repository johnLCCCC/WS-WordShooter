package game;

import java.util.Random;

public class WordManager {
    private String[] words = {"java", "code", "plane", "laser", "star",
                              "enemy", "rocket", "space", "type", "shoot", "nigga", "skibiddi", "mikebayot", "jppisot"};
    private Random random = new Random();

    public String getRandomWord() {
        return words[random.nextInt(words.length)];
    }

    public Enemy createEnemy() {
        int x = 20 + random.nextInt(GamePanel.WIDTH - 120);
        return new Enemy(getRandomWord(), x);
    }
}