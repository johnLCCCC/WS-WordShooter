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
└── src/
    ├── assets/
    │   └── images/
    │       ├── continueBTN.png
    │       ├── exitBTN.png
    │       ├── gameBG.png
    │       ├── mainmenuBTN.png
    │       ├── menuBG.png
    │       ├── planeModel.png
    │       ├── playBTN.png
    │       ├── retryBTN.png
    │       ├── settingBTN.png
    │       └── threeHearts.png
    └── game/
        ├── Enemy.java
        ├── GameFrame.java
        ├── GameManager.java
        ├── GameOverPanel.java
        ├── GamePanel.java
        ├── Main.java
        ├── MenuPanel.java
        ├── PausePanel.java
        ├── Player.java
        └── WordManager.java
```

Keep new files in the existing structure unless there is a clear reason to change it. The image assets are currently stored in `src/assets/images/`.

## 4. Existing Classes and Their Current State

| Class | Current role or status |
|---|---|
| `Main` | Application entry point. Starts the game window using `SwingUtilities.invokeLater`. |
| `GameFrame` | Creates the main Swing window, sets up `CardLayout` with 4 screens (MENU, GAME, PAUSE, GAME_OVER), handles all screen navigation, global key listeners (ESC to pause, ENTER to retry). |
| `MenuPanel` | Displays menu background, Play and Settings buttons. Play opens game screen. Provides shared `loadImage()` and `createButton()` helpers. |
| `GamePanel` | Main gameplay panel. Owns `GameManager`, renders background, player, all enemies, HUD (score/lives/level). Handles keyboard input → `GameManager`. Settings button triggers pause. |
| `PausePanel` | Pause overlay with Continue and Exit buttons. Semi-transparent dark overlay with "PAUSED" text. |
| `GameOverPanel` | Game over screen with Retry and Main Menu buttons. Displays final score. Semi-transparent overlay with "GAME OVER" text. |
| `GameManager` | Core game logic: manages `List<Enemy>`, player, score, lives, level, game over/paused state. Two timers: game loop (60 FPS) and enemy spawning (difficulty scales with score). Single active target typing system. |
| `Player` | Loads plane image, calculates position (centered bottom), provides `draw(Graphics)`. |
| `Enemy` | Falling word enemy: word text, position, speed, typed progress. Methods: `move()`, `type(char)`, `draw(Graphics)`, `isDestroyed()`, `getWord()`, `getX()`, `getY()`. |
| `WordManager` | Provides random words from built-in array. Used by `GameManager` for spawning. |

### Current implementation notes

- Full screen navigation works: Menu → Game → Pause ↔ Game → Game Over → Menu/Retry
- All images load from `src/assets/images/`; run from project root
- Typing system targets one enemy at a time (lowest Y = most urgent)
- Enemy spawns avoid horizontal overlap (100px minimum spacing)
- Difficulty increases every 500 points (spawn rate speeds up)
- 3 lives; game over when lives reach 0
- HUD shows Score, Lives, Level in top-left
- ESC toggles pause/resume; ENTER retries from game over
- Settings button (gear icon, top-right) opens pause menu

Do not describe unfinished features as completed.

## 5. Planned Gameplay (Implemented Core)

The basic game flow is working:

1. Player opens game → sees main menu
2. Player selects Play → enters gameplay screen
3. Enemies appear with words displayed
4. Player types letters of the active target word
5. When word completed correctly → enemy destroyed, score added, new enemy spawned
6. Enemies move downward toward player
7. Enemy reaching bottom → lose life, respawn
8. Game ends when lives = 0 → Game Over screen with final score
9. Retry restarts fresh game; Main Menu returns to menu

## 6. Required Java Concepts (Demonstrated)

The project demonstrates the four pillars of OOP:

- **Encapsulation:** Private fields with getters/setters (`Enemy`, `Player`, `GameManager`)
- **Inheritance:** Not yet used (single enemy type); ready for extension
- **Polymorphism:** Not yet used; `Enemy` could become base class
- **Abstraction:** `GameManager.GameOverListener` interface, `GamePanel` callbacks

Also demonstrates:

- **Multithreading:** `javax.swing.Timer` for game loop and spawn timer (EDT-safe)
- **Timer:** Two timers in `GameManager` (16ms game loop, variable spawn interval)

## 7. Development Order (Completed through Step 8)

| Step | Status | Description |
|------|--------|-------------|
| 1 | ✅ | Basic Swing window and screen switching |
| 2 | ✅ | Gameplay panel with background and player |
| 3 | ✅ | Player and Enemy classes implemented |
| 4 | ✅ | Enemy words and word selection (`WordManager`) |
| 5 | ✅ | Keyboard input and word-matching mechanics |
| 6 | ✅ | Enemy movement, spawning, scoring, health |
| 7 | ✅ | Timer-based game loop and spawn system |
| 8 | ✅ | OOP principles applied |
| 9 | 🔄 | Sound effects, visual effects, polish |
| 10 | ⏳ | Full testing and bug fixes |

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

## 10. Current Development Status

**Current stage:** Core gameplay complete (steps 1–8 done). Polish and effects remaining.

**Working parts:**
- Full screen navigation (4 screens with CardLayout)
- Typing shooter mechanics with single active target
- Enemy spawning with overlap prevention and difficulty scaling
- Score, lives (3), level system with HUD
- Game over detection and Game Over screen with final score
- Pause/resume via ESC or Settings button
- All 9 image assets utilized

**Still to build:**
- Sound effects
- Visual effects (particles, explosions, word completion feedback)
- High score persistence
- Multiple enemy types (inheritance/polymorphism demo)
- Menu Settings button functionality
- `threeHearts.png` visual lives indicator (currently text only)

Use this guide as project context, not as a replacement for inspecting the actual source code. The source files are the final reference for what is currently implemented.