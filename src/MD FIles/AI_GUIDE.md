# WordShooter - AI Project Guide

## 1. Project Overview

**WordShooter** is a beginner-level 2D Java desktop game inspired by **ZType**. The gameplay is a typing shooter: words appear as enemies falling from the top, and the player types the matching words to defeat them before they reach the bottom.

The project uses **Java Swing** for the window and game interface. The goal is to build the game step by step while keeping the code understandable for a beginner Java student.

> Important: This document describes both the current project files and the planned game direction. Do not assume that a feature is already implemented just because it is listed as a goal.

## 2. Development Setup

- Language: Java
- IDE: Visual Studio Code
- GUI library: Java Swing
- Project style: Simple Java source files; no Maven or Gradle
- Package: `game`
- Current game window title: `WS - WordShooter`
- Current game panel size: 525 x 700 pixels

## 3. Current Project Structure

```text
WS-WordShooter/
├── .gitignore
├── highscore.dat          (generated at runtime)
├── out/                   (compiled classes - gitignored)
└── src/
    ├── assets/
    │   ├── images/
    │   │   ├── continueBTN.png
    │   │   ├── continueBTN_hover.png
    │   │   ├── continueBTN_pressed.png
    │   │   ├── exitBTN.png
    │   │   ├── exitBTN_hover.png
    │   │   ├── exitBTN_pressed.png
    │   │   ├── gameBG.png
    │   │   ├── mainmenuBTN.png
    │   │   ├── mainmenuBTN_hover.png
    │   │   ├── mainmenuBTN_pressed.png
    │   │   ├── menuBG.png
    │   │   ├── planeModel.png
    │   │   ├── planeModel_left.png
    │   │   ├── planeModel_right.png
    │   │   ├── playBTN.png
    │   │   ├── playBTN_hover.png
    │   │   ├── playBTN_pressed.png
    │   │   ├── retryBTN.png
    │   │   ├── retryBTN_hover.png
    │   │   ├── retryBTN_pressed.png
    │   │   ├── settingBTN.png
    │   │   ├── settingBTN_hover.png
    │   │   ├── settingBTN_pressed.png
    │   │   └── threeHearts.png
    │   └── sounds/
    │       ├── background.wav      (about 10 MB - large, loaded fully into memory as a Clip)
    │       ├── clickBTN.wav
    │       ├── enemyDestroy.wav
    │       ├── gameover.wav
    │       └── laser.wav
    └── game/
        ├── Effect.java
        ├── Enemy.java
        ├── EnemyTypes.java
        ├── GameFrame.java
        ├── GameManager.java
        ├── GameOverPanel.java
        ├── GamePanel.java
        ├── HighScoreManager.java
        ├── LaserShot.java
        ├── Main.java
        ├── MenuPanel.java
        ├── Particle.java
        ├── PausePanel.java
        ├── SettingsPanel.java
        ├── VolumePanel.java
        ├── Player.java
        ├── ScoreCallback.java
        ├── ScorePopup.java
        ├── SoundManager.java
        ├── TimedEffect.java
        ├── WaveConfig.java
        └── WaveManager.java
```

Keep new files in the existing structure unless there is a clear reason to change it. The image assets are currently stored in `src/assets/images/`. Sound assets are in `src/assets/sounds/`.

## 4. Existing Classes and Their Current State

| Class | Current role or status |
|---|---|
| `Main` | Application entry point. Starts the game window using `SwingUtilities.invokeLater`. |
| `GameFrame` | Creates the main Swing window, sets up `CardLayout` with 5 screens (MENU, GAME, PAUSE, GAME_OVER, SETTINGS), handles all screen navigation, global key listeners (ESC to pause, ENTER to retry). Initializes SoundManager, plays background music. |
| `MenuPanel` | Displays menu background, Play and Settings buttons. Play opens game screen. Provides shared `loadImage()` and `createButton()` helpers. Shows high score label. Buttons have hover/pressed states. |
| `GamePanel` | Main gameplay panel. Owns `GameManager`, renders background, player, all enemies, HUD (score/lives/wave). Handles keyboard input → `GameManager`. Settings button triggers pause with click sound. Draws screen shake, wave transition fade, score popups, particles, heart icons. |
| `PausePanel` | Pause overlay with a `VolumePanel` (music and sound effects sliders) and Continue and Exit buttons. Semi-transparent dark overlay with "PAUSED" text. Buttons have hover/pressed states and click sounds. |
| `VolumePanel` | Reusable panel with two sliders (0-100): music volume and sound effects volume. Used by both `SettingsPanel` and `PausePanel`, so the slider code is written once. `refresh()` makes the sliders match the current volume. |
| `SettingsPanel` | Settings screen opened from the menu gear button. Shows a `VolumePanel` plus a Main Menu button to go back. ESC also goes back. |
| `GameOverPanel` | Game over screen with Retry and Main Menu buttons. Displays final score. Semi-transparent overlay with "GAME OVER" text. Buttons have hover/pressed states and click sounds. |
| `GameManager` | Core game logic: manages `List<Enemy>`, player, score, lives, wave, game over/paused state. Game loop timer (60 FPS). Delegates wave/spawn logic to `WaveManager`. Single active target typing system with lock-on. Screen shake, score popups, particles, transition fade. Laser firing with sound. Enemy destruction with particles + sound + shake. |
| `Player` | Loads plane images (normal, left tilt, right tilt). Calculates position (centered bottom). Tilt animation (150ms hold) triggered by laser direction. Provides `draw(Graphics)` with current tilt state. Laser originates from plane center. |
| `Effect` | Interface for short-lived visuals: `update()`, `isExpired()`, `draw(Graphics)`. `GameManager` keeps every effect in one `List<Effect>` (polymorphism through an interface). |
| `TimedEffect` | Abstract class that implements `Effect` for effects that last a fixed time. Holds the spawn time, `isExpired()`, `getProgress()` and `getAlpha()` once, so `LaserShot`, `ScorePopup` and `Particle` (which extend it) don't repeat that code. `update()` does nothing by default. |
| `Enemy` | Abstract base class for falling word enemies. Fields: word, position, typed progress, sway state. `move()` is a final template method that calls `getSpeed()` and `updateSway()`. Abstract methods every subclass MUST implement: `getSpeed()`, `getColor()`, `getScorePerLetter()`. Methods with a default that subclasses CAN override: `updateSway()` (does nothing), `getParticleCount()` (20) and `getBonusPoints()` (0). Keystroke flash feedback (green/red per-enemy, 100ms). |
| `EnemyTypes` | Container for 3 concrete enemy subclasses (polymorphism demo): `FlashEnemy` (cyan, fast, short words, small explosion), `SlowEnemy` (orange, slow, long words, big explosion, +50 bonus points), `MovingEnemy` (magenta, medium speed, sways side-to-side, +20 bonus points). Each has its own word list (`getRandomWord()`), speed, color and score per letter. |
| `WaveManager` | Manages wave progression, spawning, and transitions. Handles wave completion detection and wave transition UI (2 second transitions). Uses `WaveConfig` for wave parameters. Callbacks for wave start/complete/transition. |
| `WaveConfig` | Configuration for a single wave. Defines enemy composition, spawn rates, difficulty. 10 predefined waves + procedural scaling beyond wave 10. Fields: waveNumber, totalEnemies, maxConcurrent, flashChance, slowChance, movingChance, speedMultiplier, min/maxWordLength, spawnIntervalMs. |
| `HighScoreManager` | Persists high score to `highscore.dat` using background thread (async I/O). `saveAsync(score, callback)` and `loadAsync(callback)`. |
| `SoundManager` | Singleton. Loads every sound once as a `Clip` (music loops continuously). Looks for each file on the classpath first, then in `src/assets/sounds/` so it also works when run from VS Code. Laser uses 5 copies of its `Clip` so shots can overlap. Each sound has its own volume (decibels). Shutdown closes the music. |
| `LaserShot` | Visual laser beam from plane center to enemy. Short-lived (150ms), fades out. |
| `ScorePopup` | Floating gold "+XXX" text when enemy destroyed. Rises and fades over 800ms. |
| `Particle` | Explosion particles on enemy destroy. Color-coded per enemy type. Gravity + drag physics, 600ms duration. |
| `ScoreCallback` | Simple functional interface for high score async callbacks: `void onScoreLoaded(int score)`. |
| `GameOverListener` (in GameManager) | Callback interface: `void onGameOver()`. |
| `PauseCallback` / `GameOverCallback` (in GamePanel) | Callbacks for pause and game over events. |

### Current implementation notes

- Full screen navigation works: Menu → Game → Pause ↔ Game → Game Over → Menu/Retry
- All images load from `src/assets/images/`; run from project root
- Sounds load from the classpath first (JAR), then from `src/assets/sounds/` (VS Code run from project root)
- Typing system targets one enemy at a time (lowest Y = most urgent), lock-on after first correct keystroke
- Enemy spawns avoid horizontal overlap (word width + sway buffer + 100px minimum spacing)
- Difficulty scales via wave system (10 predefined waves + procedural)
- 3 lives; game over when lives reach 0
- HUD shows Score, Wave, Lives (heart icons from threeHearts.png strip)
- ESC toggles pause/resume; ENTER retries from game over
- Settings button (gear icon, top-right) opens pause menu with click sound
- Screen shake on life lost and enemy destroyed
- Score popups on enemy destroy (gold +XXX, rise & fade)
- Particles on enemy destroy (color matches enemy type)
- Wave transition: 500ms fade to black + 500ms fade in with "WAVE N" text
- Plane tilts left/right (150ms) based on laser direction
- Laser from plane center to enemy center
- Target word highlights: typed portion in enemy color, next char flashes green/red on correct/wrong keystroke
- Active target gets underline in enemy color
- Background music loops (about 10 MB WAV, loaded as a `Clip`)
- Laser shots overlap (5 rotating `Clip` copies); other sound effects restart from the beginning when replayed
- High score saved/loaded asynchronously

Do not describe unfinished features as completed.

## 5. Planned Gameplay (Implemented Core)

The basic game flow is working:

1. Player opens game → sees main menu with high score
2. Player selects Play → enters gameplay screen
3. Enemies appear with words displayed (wave-based spawning)
4. Player types letters of the active target word
5. When word completed correctly → enemy destroyed, score added, particles + sound + shake, new enemy spawned
6. Enemies move downward toward player (Flash fast, Slow slow, Moving sways)
7. Enemy reaching bottom → lose life, screen shake, respawn
8. Wave completes → transition fade → next wave with increased difficulty
9. Game ends when lives = 0 → Game Over screen with final score
10. Retry restarts fresh game; Main Menu returns to menu

## 6. Required Java Concepts (Demonstrated)

The project demonstrates the four pillars of OOP:

- **Encapsulation:** Private fields with getters/setters (`Enemy`, `Player`, `GameManager`, `WaveConfig`, `HighScoreManager`)
- **Inheritance:** `Enemy` abstract base class + 3 concrete subclasses in `EnemyTypes` (`FlashEnemy`, `SlowEnemy`, `MovingEnemy`)
- **Polymorphism:** `GameManager` holds `List<Enemy>`, calls `move()`/`draw()` polymorphically, and calls `getBonusPoints()`/`getParticleCount()` without knowing the enemy type. It also holds one `List<Effect>` for lasers, score popups and particles, and updates and draws them with one loop each. `WaveManager` uses `EnemySpawner` interface implemented by `GameManager`.
- **Abstraction:** `GameManager.GameOverListener`, `GamePanel` callbacks, `WaveManager` interfaces, `ScoreCallback`, `SoundManager` singleton pattern.

Also demonstrates:

- **Multithreading:** `javax.swing.Timer` for game loop and spawn timer (EDT-safe). Background thread for high score I/O.
- **Timer:** Game loop timer (16ms ≈ 60 FPS) in `GameManager`. Wave transition timers.
- **File I/O:** High score persistence (binary), image/sound loading.
- **Swing:** `CardLayout` for screen management, custom painting, key bindings via `InputMap/ActionMap`, custom button UI with `setPressedIcon`/`setRolloverIcon`.

## 7. Development Order (All Complete)

| Step | Status | Description |
|------|--------|-------------|
| 1 | ✅ | Basic Swing window and screen switching |
| 2 | ✅ | Gameplay panel with background and player |
| 3 | ✅ | Player and Enemy classes implemented |
| 4 | ✅ | Enemy words and word selection |
| 5 | ✅ | Keyboard input and word-matching mechanics |
| 6 | ✅ | Enemy movement, spawning, scoring, health |
| 7 | ✅ | Timer-based game loop and spawn system |
| 8 | ✅ | OOP principles applied (inheritance, polymorphism) |
| 9 | ✅ | Sound effects, visual effects, polish |
| 10 | ✅ | Full testing and bug fixes |

**All steps complete.** The project is feature-complete and polished.

## 8. Coding Guidelines for AI Assistance

When helping with this project:

1. Inspect the existing source files before suggesting or changing code.
2. Preserve the current project structure and naming unless a change is necessary.
3. Keep explanations and code suitable for a beginner Java student.
4. Avoid advanced patterns, unnecessary classes, and overengineering.
5. Work on one feature at a time and explain which files need to be changed.
6. Explain where new code belongs and what each important part does.
7. Prefer small, testable changes instead of rewriting the whole project.
8. Do not silently remove existing functionality or rename files.
9. Do not assume an asset, method, class, or feature exists unless confirmed.
10. After each feature, provide simple steps to run and test in VSCode.
11. If a requirement is unclear, ask before making a major assumption.
12. Keep code consistent with Java Swing and the existing `game` package.

### 8.1 Simplicity Rules (Anti-Overengineering)

**Keep syntax simple:**
- Avoid dense functional chains, complex types/generics, nested ternaries, or multi-line anonymous functions
- Simple one-line lambdas (basic event listeners, `removeIf`) are fine
- Prefer explicit `for-each` loops over stream chains for reading/updating
- Use reverse `for` loops or collect-then-remove pattern for deleting items

**Simplify math:**
- Replace heavy math library calls with basic arithmetic (+, -, *, /)
- Use plain `if` statements for min/max bounds instead of `Math.min/max`
- Use simple random helpers: `random.nextInt(max)` not `ThreadLocalRandom`
- Extract clearly named helper functions for repeated calculations

**Simplify lists & loops:**
- Use fixed arrays (`String[]`) when size doesn't change
- Replace manual iterators with standard `for-each` loops
- Prefer `ArrayList` with explicit add/remove over complex stream operations

**Flatten logic:**
- Break deeply nested `if` blocks into guard clauses (early returns)
- Extract repetitive boilerplate into clearly named helper methods
- Prefer step-by-step code over "clever" one-liners

**Examples of what to AVOID:**
```java
// ❌ Complex stream chain with comparator
activeTarget = candidates.stream()
    .max((e1, e2) -> Integer.compare(e1.getY(), e2.getY()))
    .orElse(null);

// ❌ Dense Math.min/max chains
Math.min(6, base.minWordLength + extra / 3)

// ❌ Nested try-catch in lambda
io.submit(() -> {
    try { ... } catch (IOException ignored) {}
});

// ❌ Anonymous AbstractAction for key bindings
actionMap.put("key", new AbstractAction() {
    @Override public void actionPerformed(ActionEvent e) { ... }
});
```

**Examples of what to PREFER:**
```java
// ✅ Explicit for-loop
activeTarget = null;
int lowestY = -1;
for (Enemy e : candidates) {
    if (e.getY() > lowestY) {
        lowestY = e.getY();
        activeTarget = e;
    }
}

// ✅ Helper functions for math
private static int clamp(int value, int min, int max) {
    if (value < min) return min;
    if (value > max) return max;
    return value;
}

// ✅ Extract I/O to named methods
private int readHighScore() { ... }
private void writeHighScore(int score) { ... }

// ✅ Named methods for key actions
private void handleEscape() { ... }
private void handleEnter() { ... }
```

## 9. Important Swing Notes

- Create and show Swing windows on the Event Dispatch Thread (done in `Main`).
- Do not run long-running game logic on the EDT (use `javax.swing.Timer`).
- Swing components updated on EDT (all `repaint()` calls are EDT-safe).
- `CardLayout` manages screen switching; track current card for key listeners.
- Use `setPressedIcon()` and `setRolloverIcon()` on `JButton` for visual states (no custom painting needed).
- Key bindings: use `InputMap`/`ActionMap` on root pane for global keys (ESC, ENTER).

## 10. Current Development Status

**Current stage:** **Complete** — all core gameplay, polish, and effects implemented.

### Working parts:
- Full screen navigation (4 screens with CardLayout)
- Typing shooter mechanics with single active target lock-on
- Wave system: 10 predefined waves + procedural scaling
- 3 enemy types (Flash/Slow/Moving) demonstrating inheritance & polymorphism
- Enemy spawning with overlap prevention (word width + sway buffer)
- Score, lives (3, shown as heart icons), wave system with HUD
- Game over detection and Game Over screen with final score
- Pause/resume via ESC or Settings button
- Screen shake on life lost and enemy destroy
- Score popups (gold +XXX, rise & fade)
- Explosion particles (color-coded per enemy type)
- Plane tilt animation (left/right, 150ms hold)
- Laser from plane center to enemy
- Target word keystroke feedback (green/red flash per-enemy)
- Active target underline highlight
- Wave transition fade (500ms out + 500ms in with "WAVE N" text)
- Background music (looping `Clip`, about 10 MB WAV)
- Sound effects: click, laser, enemy destroy, game over (overlap-friendly)
- Per-sound volume levels set in `SoundManager`, adjustable by the player in the Settings screen (music and sound effects sliders)
- High score persistence (async background I/O)
- Button states: normal/hover/pressed (6 buttons × 3 states = 18 images)
- All 15 image assets + 5 sound assets utilized

### Known quirks:
- **Run from the project root:** images load from `src/assets/images/` using a file path, so VS Code must run the game from the `WS-WordShooter` folder.
- **Unused field warning** in `MenuPanel.highScore` — field written by `setHighScore()` but also tracked by label; harmless.

---

Use this guide as project context, not as a replacement for inspecting the actual source code. The source files are the final reference for what is currently implemented.