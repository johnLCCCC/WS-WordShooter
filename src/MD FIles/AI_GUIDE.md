# WordShooter - AI Project Guide

## 1. Project Overview

**WordShooter** is a beginner-level 2D Java desktop game inspired by **ZType**. The planned gameplay is a typing shooter: words appear as enemies, and the player types the matching words to defeat them before they reach the player's position.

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
    │       ├── menuBG.png
    │       ├── planeModel.png
    │       ├── playBTN.png
    │       ├── settingBTN.png
    │       └── threeHearts.png
    └── game/
        ├── Enemy.java
        ├── GameFrame.java
        ├── GameManager.java
        ├── GamePanel.java
        ├── Main.java
        ├── MenuPanel.java
        ├── Player.java
        └── WordManager.java
```

Keep new files in the existing structure unless there is a clear reason to change it. The image assets are currently stored in `src/assets/images/`.

## 4. Existing Classes and Their Current State

| Class | Current role or status |
|---|---|
| `Main` | Application entry point. Starts the game window using `SwingUtilities.invokeLater`. |
| `GameFrame` | Creates the main Swing window, sets its title, prevents resizing, adds the menu panel, and centers the window. |
| `MenuPanel` | Displays the menu background and image-based Play and Settings buttons. Their current actions only print messages to the console. |
| `GamePanel` | Basic gameplay panel with a fixed preferred size of 525 x 700. It currently draws a simple cyan triangular placeholder for the player. |
| `Player` | Class file exists, but it is currently empty. |
| `Enemy` | Class file exists, but it is currently empty. |
| `WordManager` | Class file exists, but it is currently empty. |
| `GameManager` | Class file exists, but it is currently empty. |

### Current implementation notes

- The game window and basic menu are already present.
- The menu loads image files from `src/assets/images/`.
- The Play and Settings buttons are not connected to actual game screens or settings yet.
- The gameplay panel currently draws only a placeholder triangle.
- The player, enemy, word-management, and game-management logic have not been implemented yet.
- The `continueBTN.png`, `exitBTN.png`, `gameBG.png`, `planeModel.png`, and `threeHearts.png` assets are present, but their use is not yet shown in the current Java code.

Do not describe unfinished features as completed.

## 5. Planned Gameplay

The intended basic game flow is:

1. The player opens the game and sees the main menu.
2. The player selects Play to enter the gameplay screen.
3. Enemies appear with words displayed on or near them.
4. The player types the letters of a target word.
5. When a word is completed correctly, its enemy is defeated.
6. The player earns points for defeating enemies.
7. Enemies move toward the player's position.
8. The game ends when the player loses all available health or an agreed game-over condition is reached.

These are planned mechanics. Confirm details with the project owner before making major design decisions.

## 6. Required Java Concepts

The project is expected to demonstrate the four pillars of Object-Oriented Programming:

- **Encapsulation:** Keep object data private and provide methods when other classes need to access or change it.
- **Inheritance:** Use a parent class and child classes only when the game has genuinely different types of enemies or objects.
- **Polymorphism:** Allow different enemy types to provide their own behavior through shared methods.
- **Abstraction:** Use an abstract class or interface when it helps define shared behavior without creating unnecessary complexity.

The project must also demonstrate:

- **Multithreading:** Use a separate game-update thread if needed for continuous game updates. Keep Swing interface updates safe for Swing's Event Dispatch Thread (EDT).
- **Timer:** Use `javax.swing.Timer` for suitable timed actions, such as periodic enemy spawning or other scheduled game events.

These requirements are goals; they are not yet implemented in the current files. Avoid adding threads or timers before the basic game structure is understood and working.

## 7. Development Order

Build and test the game in small stages:

1. Finish the basic Swing window and screen switching.
2. Set up the gameplay panel and draw the game background and player.
3. Implement the player and enemy classes.
4. Add enemy words and word selection.
5. Add keyboard input and word-matching mechanics.
6. Add enemy movement, spawning, scoring, and health.
7. Add the required Timer and multithreading carefully.
8. Apply and verify the four OOP pillars.
9. Add sound effects, visual effects, and final menu/game-over details.
10. Test the complete game and fix issues.

Do not skip ahead if an earlier stage is not working.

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
9. Do not assume an asset, method, class, or feature exists unless it is confirmed in the project.
10. After each feature, provide simple steps to run and test it in VSCode.
11. If a requirement is unclear, ask before making a major assumption.
12. Keep the code consistent with Java Swing and the existing `game` package.

## 9. Important Swing Notes

- Create and show Swing windows on the Event Dispatch Thread, as the current `Main` class already does.
- Do not run long-running game logic on the EDT because it can make the interface freeze.
- Swing components should be updated on the EDT.
- Use `javax.swing.Timer` for simple repeated Swing-related timed events.
- If a separate game thread is introduced, coordinate it carefully with Swing painting and component updates.

## 10. Current Development Status

**Current stage:** Early project setup and basic interface.

**Working parts:** Application entry point, main window, menu panel, menu background loading, image-based Play and Settings buttons, and a basic gameplay panel placeholder.

**Still to build:** Screen navigation, actual player and enemy behavior, word typing mechanics, game loop/update handling, spawning, score and health systems, OOP implementation, multithreading, timer-based events, sound, and visual effects.

Use this guide as project context, not as a replacement for inspecting the actual source code. The source files are the final reference for what is currently implemented.
