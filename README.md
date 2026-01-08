# Car Dodger (JavaFX) — Minimal Single-File Game

A minimal 2D JavaFX game in one class (Main.java): move a blue car left/right to dodge falling red rectangles.

## Requirements
- JDK 17 or newer
- JavaFX SDK 21+ (download from https://openjfx.io)

## Quick Run on Windows (PowerShell / CMD)
1. Set the path to your JavaFX SDK (adjust version and location):

```bat
set JAVAFX_SDK=C:\path\to\javafx-sdk-21
```

2. Compile:
```bat
javac --module-path "%JAVAFX_SDK%\lib" --add-modules javafx.controls Main.java
```

3. Run:
```bat
java --module-path "%JAVAFX_SDK%\lib" --add-modules javafx.controls Main
```

Notes:
- If you prefer, `--add-modules javafx.graphics` is enough here, but `javafx.controls` works broadly and is commonly used.
- Run commands from the folder containing `Main.java` (this repository root).

## Controls
- Left Arrow: move left
- Right Arrow: move right

## How It Works
- Uses `AnimationTimer` for a smooth game loop.
- Spawns red enemies at the top at fixed intervals; they fall down.
- Collision uses bounding-box intersection; on hit, the game stops and displays "Game Over".

## Optional: Maven/Gradle
If you want a no-flags run (`mvn javafx:run` or Gradle application plugin), I can add a lightweight build file. Let me know your preference.
