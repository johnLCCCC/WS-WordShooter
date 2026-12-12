package game;

import java.awt.*;

// Anything short-lived that is drawn on the screen (laser, score popup, particle).
// Each class decides HOW it updates and draws itself.
public interface Effect {
    void update();            // move or change the effect a little (called every frame)
    boolean isExpired();      // true when the effect is finished and can be removed
    void draw(Graphics g);    // draw the effect on the screen
}