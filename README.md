# COMP2042 Snake Coursework

## GitHub Repository
https://github.com/Seann19744/Snake_CW2026

---

## Compilation and Execution Instructions

### Prerequisites
- **Java Development Kit (JDK)**: Version 25 (Project configured for Java 25 and JavaFX 25.0.1 in `pom.xml`).
- **Build Tool**: Apache Maven 3.8+ (or use the included Maven wrapper `mvnw` / `mvnw.cmd`).
- **JavaFX SDK**: Version 25.0.1 (automatically managed via Maven dependencies in `pom.xml`).
- **IDE** (Optional): IntelliJ IDEA (recommended), Eclipse, or VS Code with Java extensions.

### How to Run the Application

#### Option 1: Running via IntelliJ IDEA (Recommended)
1. Open IntelliJ IDEA, select **File -> Open**, and choose the project root directory (`Snake_CW2026`).
2. Allow IntelliJ to import and resolve dependencies from `pom.xml`.
3. Verify that the Project SDK is set to JDK 25 (**File -> Project Structure -> Project -> SDK**).
4. Navigate to `src/main/java/com/comp2042/Launcher.java`.
5. Right-click `Launcher.java` and select **Run 'Launcher.main()'**.
   > *Note*: Running via `Launcher.java` instead of `Main.java` bypasses JavaFX 11+ runtime component checks, preventing `Runtime components are missing` errors when running directly in an IDE without custom VM options.

#### Option 2: Running via Maven Command Line
Open a terminal in the root directory of the project and execute:
```bash
# Compile project
mvn clean compile

# Run JavaFX application
mvn javafx:run
```
*(On Windows PowerShell using the wrapper: `.\mvnw.cmd compile; .\mvnw.cmd javafx:run`)*

## Implemented and Working Properly

The following features, enhancements, and bug fixes have been implemented, tested, and verified to be working properly:

1. **Game Modes and Playable Levels System (UI, Logic, & Map Layouts)**:
   - Replaced basic difficulty levels and the legacy main menu dropdown with a dedicated **Select Difficulty Screen** (`difficultyOverlay` in `MainMenu.fxml` & `MainMenuController.java`) triggered upon clicking **Start**, displaying each mode button on the left alongside summary of the game mode on the right:
     - **Quick Mode**: Standard speed (8.5), border wrap-around enabled (`noBorder = true`), 2 fewer coins per level: 6 -> 8 -> 10 (24 coins total to win).
     - **Classic Mode**: Standard speed (8.5), border wrap-around disabled, coins to clear levels: 8 -> 10 -> 12 (30 coins total to win).
     - **Hardcore Mode**: High speed (13.0), border wrap-around disabled, +2 coins per level: 10 -> 12 -> 14 (36 coins total to win), and **double snake growth (+2 segments per coin eaten)**.
   - **Automatic In-Game Level Progression**:
     - Replaced the legacy 398-coin endless requirement with structured level advancement based on the exact count of coins eaten, decoupling victory from random score luck.
     - **Level 1 (The Open Field)**: Clean 20x20 open grid.
     - **Level 2 (Four Pillars)**: 4 static 2x2 stone pillars spawned in quadrants to restrict turning space.
     - **Level 3 (The Labyrinth)**: Interior corridor barriers dividing the field into interconnected quadrants. Completing Level 3 triggers the victory screen (**"YOU WON!"**).
   - **Live In-Game HUD**: Displays live mode, level, coin quota, and score: e.g., `[Classic Mode] Level 2/3 | Coins: 4/10 | Score: 45`.

2. **In-Game Controls & Gameplay Mechanics**:
   - **Movement**: Arrow keys (`UP`, `DOWN`, `LEFT`, `RIGHT`) start or resume movement from `READY` / `LEVEL_CLEARED` and steer the snake via a 2-slot FIFO input queue.
   - **Pause Menu**: Press `ESCAPE` to pause the animation loop and toggle the in-game pause menu (`Resume`, `Settings`, `?` How to Play, `Main Menu`).
   - **Grid Toggle**: Press `G` (or use Main Menu / Pause Menu Settings) to toggle the alternating checkerboard arena grid on/off.
   - **Fullscreen Toggle**: Press `F11` to toggle fullscreen mode; the arena and HUD rescale dynamically on resize or fullscreen toggle.
   - **Reset Game**: Press `TAB` to reset the snake, coin, obstacles, level, score, and canvas back to Level 1 without quitting.
   - **Power-Up Coins**:
     - Regular Coin (Red): +5 points, extends snake body.
     - Gold Coin: +15 points.
     - Rainbow Coin: +5 points, temporary speed boost (`+5.0` rate).
     - Blue Coin: +5 points, temporarily enables passing through borders without dying.
     - Silver Coin: +5 points, dynamically spawns random obstacle blocks outside the head's 2-tile safety radius.

3. **Audio Effects & `SoundManager` Service**:
   - Replaced the unused legacy audio path string (`coinSoundPath`) with `SoundManager` (`com.comp2042.controller.SoundManager`), loading `/resources/views/res/coinSound.wav` via JavaFX `AudioClip` and supporting `Runnable` injection for deterministic testing.

4. **Persistent Best Score Tracking & Pixel Art Main Menu Display**:
   - Added persistent high score tracking in `GameSettings` (`highscore.txt`), saving new records in `Game.addPoints(int)` and displaying a top-centered `.pixel-badge` (`BEST SCORE: <score>`) on the Main Menu.

5. **Core Bug Fixes & Input/Display Improvements** *(see **Unexpected Problems Encountered and Solutions** below for root-cause logs)*:
   - **Rainbow Coin Spawning**: Fixed duplicate `ran == 1` check in coin spawning (`RAINBOW_COIN_ROLL = 2`), making `RainbowCoin` reachable.
   - **Reverse Direction & Turn Buffering**: Fixed the `DOWN` self-comparison reversal bug (`isValidTurnFrom`) via `Direction.isOpposite()` and added a 2-slot FIFO `inputQueue` (`MAX_INPUT_QUEUE_SIZE = 2`) for rapid U-turns.
   - **Obstacle Spawning**: Fixed `rnd.nextInt(x - 1) + 1` so obstacles can spawn on column `x = 0`, prevented duplicates, and enforced `HEAD_SAFETY_BUFFER = 2` with `MAX_OBSTACLES = 50`.
   - **Fullscreen & Scaling**: Replaced numpad-only `PLUS`/`MINUS` with `F11`, disabled JavaFX's default `ESC` fullscreen exit (`KeyCombination.NO_MATCH`), and removed the duplicate `* fullScale` causing quadratic snake distortion.
   - **Pause Loop & Session State**: Fixed `ESC` leaving the `Timeline` running in the background and replaced `public static KeyCode key` / `lastKey` with encapsulated `GameState` and `Direction` state reset on start, `reset()`, and `loadLevel()`.

6. **Architecture, Design Patterns & Code Quality** *(detailed in **New Java Classes**, **Modified Java Classes**, and **Package Reorganisation**)*:
   - **Pure-Java MVC & DIP**: Split `com.comp2042` into `model`, `view`, and `controller`, removing all `javafx.*` and `java.awt.*` imports from `model` via `SpeedController` (DIP), immutable `Cell` record, and centralized rendering assets in `GameView`.
   - **Design Patterns & SOLID**: Applied **Simple Factory** (`CoinGenerator`), **Singleton** (`GameSettings`), **Open-Closed Principle** (polymorphic `Coin.applyEffect(...)` and `getSpritePath()`), **SRP** (`PauseMenuView`, `SoundManager`), and **DRY** (`GameMode.getDescription()`, `PauseMenuView.populateHelpContent(VBox)`).
   - **Dead Code & Asset Cleanup**: Removed `Difficulty` enum, `legacyScoreMultiplier`, `calculateBonusScore()`, `unusedObstacleCount`, `MainMenuController.getxValue()`/`getyValue()`, `Snake.move(char)`, `Direction.fromChar(char)`, `Snake.getDirection()`, unused `GameSettings` accessors, `Game.totalCoinsEaten`, redundant coin `getPoints()` overrides, unused assets (`SnakeLogo.png`, `green_button04.png`, `kenvector_future.ttf`), and duplicate `.button`/`.startAndQuitBtn` CSS rules; added `javadoc -Xdoclint:all` documentation across all 23 classes.

---

## Implemented but not Working Properly

- **None**: All features, mechanics, and bug fixes listed above have been tested and are working properly as expected.

---

## Features not Implemented

The following features were considered during design and development but were not implemented in this release:

1. **Multi-Player / Online Leaderboard**:
   - The game saves and displays the local player's persistent best score (`highscore.txt`), but an online multi-user leaderboard with player name entry was left for future enhancements.
2. **Custom Grid Dimensions Configuration**:
   - Although the `Game` and `Obstacle` models support variable grid dimensions (`X_VALUE`, `Y_VALUE`), the UI currently launches with the standard 20x20 grid layout and does not expose a slider or text input in the main menu for custom board sizing.
3. **Sound Effects for Collisions and Game Over**:
   - Audio feedback is currently implemented for coin collection (`coinSound.wav`). Additional sound effects for wall collisions, self-collisions, and victory/defeat screens were not included in this iteration.
4. **Dynamic / Moving Obstacles**:
   - Obstacles generated by silver coins remain static in their spawned locations throughout the round. Dynamic moving obstacles were left for future enhancements.

---

## New Java Classes

### 1. `com.comp2042.Launcher`
- **Location**: `src/main/java/com/comp2042/Launcher.java`
- **Purpose**: Application launcher entry point.
- **Justification**: JavaFX 11+ enforces strict runtime checks when the entry point class directly inherits from `javafx.application.Application`. If launched from an IDE or a shaded fat JAR without explicit VM options pointing to the JavaFX module path, the JVM throws `Error: JavaFX runtime components are missing, and are required to run this application`. `Launcher` contains a standard `main(String[] args)` method that does not extend `Application` and delegates directly to `Main.main(args)`. This enables IntelliJ IDEA, Eclipse, and packaged fat JARs to execute seamlessly across all environments.

### 2. `com.comp2042.model.CoinGenerator`
- **Location**: `src/main/java/com/comp2042/model/CoinGenerator.java`
- **Purpose**: Implements the Simple Factory Pattern for generating `Coin` instances and subclasses.
- **Justification**: Decouples coin generation from controller classes. Encapsulates probability-based power-up selection (`POWER_UP_ROLL_BOUND`, `GOLD_COIN_ROLL`, `RAINBOW_COIN_ROLL`, `BLUE_COIN_ROLL`, `SILVER_COIN_ROLL`) and board condition validation. Supports constructor dependency injection with `java.util.Random`, enabling deterministic unit testing.

### 3. `com.comp2042.model.GameMode`
- **Location**: `src/main/java/com/comp2042/model/GameMode.java`
- **Purpose**: Type-safe enumeration defining game modes (`QUICK`, `CLASSIC`, `HARDCORE`).
- **Justification**: Encapsulates speed, wall wrap-around behavior, coin quotas required to clear each level, snake body growth rate per coin eaten, and human-readable mode descriptions (`getDescription()`) displayed on the difficulty selection screen.

### 4. `com.comp2042.model.GameSettings`
- **Location**: `src/main/java/com/comp2042/model/GameSettings.java`
- **Purpose**: Singleton configuration manager (GoF Singleton Pattern) managing user preferences such as grid display options and persistent high score storage (`highscore.txt`).
- **Justification**: Centralizes application-wide user configuration and persistent record tracking without polluting controller state. Accessible from both the Main Menu and active gameplay sessions. Automatically loads the saved high score on startup (`loadHighScore()`) and writes new records to `highscore.txt` when beaten (`updateHighScore(int)`).

### 5. `com.comp2042.model.GameState`
- **Location**: `src/main/java/com/comp2042/model/GameState.java`
- **Purpose**: Type-safe enumeration defining the lifecycle phases of a game session (`READY`, `RUNNING`, `PAUSED`, `LEVEL_CLEARED`, `WON`, `DEAD`).
- **Justification**: Replaces fragmented boolean flags (`gameStarted`, `gameOverVis`, `gameWonVis`, overlay visibility checks) with an explicit finite state machine across `GameController` and `GameView`, ensuring deterministic transitions when starting a match, clearing levels, pausing/resuming, winning, or dying.

### 6. `com.comp2042.model.Direction`
- **Location**: `src/main/java/com/comp2042/model/Direction.java`
- **Purpose**: Type-safe enumeration defining cardinal movement directions (`UP`, `DOWN`, `LEFT`, `RIGHT`) with encapsulated grid deltas (`dx`, `dy`), rotation angles, opposite-direction validation (`isOpposite()`), and corner turn sprite angle computation (`getCornerRotation()`).
- **Justification**: Eliminates primitive `'U'`/`'D'`/`'L'`/`'R'` characters and the 4 copy-pasted `switch` cases in `Snake.move()`, removes global mutable `public static KeyCode key` and `lastKey` fields from `GameController`, and replaces the `turnArray` grid in `GameView` with direct per-segment `Direction` comparisons.

### 7. `com.comp2042.model.SpeedController`
- **Location**: `src/main/java/com/comp2042/model/SpeedController.java`
- **Purpose**: Pure-Java `@FunctionalInterface` (`void setSpeedRate(double rate)`) abstracting game loop speed adjustments in `Coin.applyEffect(...)`.
- **Justification**: Applies the **Dependency Inversion Principle (DIP)** to decouple the `Coin` model hierarchy from JavaFX's `Timeline`. Together with moving sprite `Image`s and `Color`s from `Snake`, `Coin`, `Game`, and `Obstacle` into `GameView`, this makes the entire `com.comp2042.model` package 100% pure Java with zero `javafx.*` dependencies and enables pure-Java model unit tests without `JavaFXTestBase`.

### 8. `com.comp2042.model.Cell`
- **Location**: `src/main/java/com/comp2042/model/Cell.java`
- **Purpose**: Immutable 2D grid coordinate record (`public record Cell(int x, int y)`) with translation helpers (`translate(int, int)` and `translate(Direction)`).
- **Justification**: Replaces mutable legacy `java.awt.Point` across `Snake`, `Coin`, `Obstacle`, and `GameView`, eliminating all `java.awt.*` dependencies, removing `(int)` double-to-int casts, and enforcing coordinate immutability without defensive object cloning.

### 9. `com.comp2042.view.PauseMenuView`
- **Location**: `src/main/java/com/comp2042/view/PauseMenuView.java`
- **Purpose**: Dedicated view component encapsulating the in-game pause overlay (`pauseBox`), settings sub-menu (`pauseSettingsBox`), and shared How to Play help overlay builder (`populateHelpContent(VBox)`).
- **Justification**: Applies the **Single Responsibility Principle (SRP)** and **Don't Repeat Yourself (DRY)** principle by extracting pause overlay UI construction out of `GameView` and providing a single shared help-section factory (`populateHelpContent(VBox)`) reused by both `PauseMenuView` and `MainMenuController` (`helpContentBox` in `MainMenu.fxml`), eliminating duplicated help text across FXML and Java view code.

### 10. `com.comp2042.controller.SoundManager`
- **Location**: `src/main/java/com/comp2042/controller/SoundManager.java`
- **Purpose**: Dedicated audio service class encapsulating sound effect loading (`/resources/views/res/coinSound.wav` via `AudioClip`) and playback (`playCoinSound()`).
- **Justification**: Applies the **Single Responsibility Principle (SRP)** and **Dependency Injection** by extracting media loading and audio playback out of `GameController`. Supports a custom `Runnable` constructor overload (`SoundManager(Runnable)`) so unit tests can verify audio triggers deterministically without playing physical speaker audio.

---

## Modified Java Classes

### 1. `com.comp2042.Main`
- Updated package imports to reflect the new package architecture (`com.comp2042.view.ViewManager`).
- Fixed method invocation typo: updated `viewManager.initalizeMainMenu()` to `viewManager.initializeMainMenu()`.

### 2. `com.comp2042.controller.MainMenuController`
- Moved to package `com.comp2042.controller` and replaced hardcoded `DIFFICULTY = 'N'` with dynamic `GameMode` selection (`startGame(GameMode)`, `launchSnake(Stage, GameMode)` using `CoinGenerator`).
- Replaced the `<ComboBox>` dropdown with `difficultyOverlay` handlers (`handleStart()`, `handleQuickMode()`, `handleClassicMode()`, `handleHardcoreMode()`, `handleCloseDifficulty()`) and labels populated from `GameMode.getDescription()`.
- Added `?` help handlers (`handleOpenHelp()`, `handleCloseHelp()`) delegating to `PauseMenuView.populateHelpContent(helpContentBox)`, `handleQuit()` (`Platform.exit()`), `drawPixelArtBackground()`, and `updateHighScoreLabel()` (`lbl_highScore` + `showingProperty()` listener).

### 3. `src/main/resources/resources/views/MainMenu.fxml` & `styling.css`
- Updated `fx:controller` to `com.comp2042.controller.MainMenuController` and replaced `<ComboBox>` with `difficultyOverlay`, top-right `?` help overlay (`helpOverlay`), and `btn_quit`.
- Redesigned the menu theme with `menuBgCanvas`, `.pixel-card`, `.pixel-slot`, `.pixel-badge`, `.pixel-header`, unified `startAndQuitBtn` rules, and golden hover highlights (`#ffe66d`).

### 4. `com.comp2042.controller.GameController`
- Moved to `com.comp2042.controller`; injected `CoinGenerator` and `SoundManager` (replacing unused `coinSoundPath`) and removed dead members (`legacyScoreMultiplier`, `unusedObstacleCount`, `calculateBonusScore()`, unused `Media`/`MediaPlayer`/`File` imports).
- Fixed legacy bugs: `ran == 1` duplicate check (moved to `CoinGenerator`), `valKey()` -> `isValidTurn()` / `isValidTurnFrom()` opposite-direction check with 2-slot FIFO `inputQueue`, `KeyCode.PLUS`/`MINUS` -> `F11` + `G` grid shortcut, and `ESCAPE` leaving `Timeline` running (now pauses via `PauseMenuView` / stops on `returnToMainMenu()`).
- Replaced `public static KeyCode key`, `lastKey`, and boolean flags with encapsulated `Direction currentDirection = Direction.LEFT`, `GameState` (`READY`, `RUNNING`, `PAUSED`, `LEVEL_CLEARED`, `WON`, `DEAD`), and `prePauseState`.
- Delegated `powerCoin()` polymorphically via `coin.applyEffect(..., animation::setRate)` (`SpeedController`), extracted `onTick()` and `loadLevel(int)`, and added `handleResize(double, double)`.

### 5. `com.comp2042.model.Game`
- Moved to `com.comp2042.model`; removed duplicate `this.powerUp = powerUp;`, unused `Color snakeColor`, and `totalCoinsEaten`.
- Refactored constructor to `Game(int x, int y, boolean powerUp, GameMode gameMode)` and added 3-level progression (`MAX_LEVEL = 3`, `currentLevel`, `levelCoinsEaten`, `recordCoinEaten()`, `isLevelCompleted()`, `advanceLevel()`, `gameWon()`, `getCoinsRequiredForCurrentLevel()`).
- Updated `addPoints(int)` to persist new records via `GameSettings.getInstance().updateHighScore(scorePoints)`.

### 6. `com.comp2042.model.Obstacle`
- Moved to `com.comp2042.model`; replaced `java.awt.Point` and JavaFX `Color` with immutable `Cell`, named constants (`MAX_OBSTACLES = 50`, `HEAD_SAFETY_BUFFER = 2`, `MAX_SPAWN_ATTEMPT_MULTIPLIER = 4`), and unmodifiable `getObstacles()`.
- Fixed `newObstacles()` (`rnd.nextInt(x - 1) + 1` -> `rnd.nextInt(x)`), prevented duplicates, added `isTooCloseToHead(Cell, Cell)`, `loadLevelLayout(int)` (Levels 1–3), `addObstacle(Cell)`, and `reset()`.

### 7. `com.comp2042.view.GameView`
- Moved to `com.comp2042.view`; fixed fullscreen quadratic distortion (removed duplicate `* fullScale` in `drawHead()` / `drawBody()`) and renamed `snek` -> `snake`.
- Centralized sprites and rendering constants (`ARENA_COLOR`, `CHECKERBOARD_ALT_COLOR`, `BORDER_COLOR`, `OBSTACLE_COLOR`, `FONT_FAMILY`, margins); replaced `instanceof` in `getCoinImage(Coin)` with cached `coin.getSpritePath()`.
- Replaced legacy 2D `turnArray` and `ImageView.snapshot()` allocations with `Direction`-based corner computation and `drawRotatedImage()`, extracted `PauseMenuView`, encapsulated UI fields as `private`, and added `updateStateOverlays(GameState)` and `updateScoreLabel()`.

### 8. `com.comp2042.view.ViewManager`
- Moved to package `com.comp2042.view`.
- Corrected method name spelling: `initalizeMainMenu()` -> `initializeMainMenu()`.
- Configured `initGameStage()` to enable window resizing (`setResizable(true)`) and disable JavaFX's default `ESC` fullscreen exit key combination (`KeyCombination.NO_MATCH` and empty exit hint) so `ESC` toggles the pause menu consistently in both windowed and fullscreen modes.

### 9. `com.comp2042.model.Snake`
- Moved to package `com.comp2042.model`.
- Standardized method and variable naming (`snek` -> `snake`, `ateCoin` -> `resolveCoinConsumption`, `getDead` -> `isDead`) and removed unused `move(char)` and `getDirection()` methods.
- Replaced raw `'U'`/`'D'`/`'L'`/`'R'` `switch` branches with a unified `move(Direction)` method, replaced `java.awt.Point` with the immutable `Cell` record, stored per-segment movement directions (`ArrayList<Direction> bodyDirs`), removed all JavaFX `ImageView` and `Color` fields, and changed `getBody()` to return an unmodifiable view `Collections.unmodifiableList(body)`.
- Added configurable `growthRate` (`+2` segments per coin in Hardcore Mode) and `resetPosition(int, int)` to stack and preserve accumulated body segments on the spawn tail tile when advancing between levels.
- Restructured `move(Direction)` to evaluate obstacle collisions after border wrap-around and fixed self-collision checking (`body.subList(1, body.size()).contains(head)`) to handle duplicated tail segments in Hardcore Mode and level-spawn uncoiling.

### 10. `com.comp2042.model.Coin` and Subclasses (`GoldCoin`, `SilverCoin`, `BlueCoin`, `RainbowCoin`)
- Moved to package `com.comp2042.model`.
- Updated constructors and method parameters from `Snake snek` to `Snake snake` and coordinates to `Cell`.
- Implemented polymorphic `applyEffect(Game, Snake, Obstacle, SpeedController)` and `getSpritePath()` across all coin types (Open-Closed Principle & Dependency Inversion Principle), removing JavaFX `Image` and `Timeline` dependencies from the model hierarchy and eliminating the `instanceof` chain in `GameView.getCoinImage(Coin)`.
- Removed redundant `getPoints()` overrides in `BlueCoin`, `RainbowCoin`, and `SilverCoin` so they inherit the base `5`-point value from `Coin`, while `GoldCoin` overrides `getPoints()` to return `15`.

---

### Package Reorganisation (MVC Architecture)

The project structure was refactored from a single flat package (`com.comp2042`) into a Model-View-Controller (MVC) architectural design pattern:

```
src/main/java/com/comp2042/
├── Launcher.java                       [Application Entry Point]
├── Main.java                           [JavaFX Application Lifecycle]
├── controller/                         [Controller Layer]
│   ├── GameController.java             (Input handling, 2-slot turn queue, game loop orchestration)
│   ├── MainMenuController.java         (Main menu UI interactions, difficulty binding)
│   └── SoundManager.java               (Audio effect loading and coin sound playback)
├── model/                              [Model Layer]
│   ├── BlueCoin.java                   (Border pass power-up coin)
│   ├── Cell.java                       (Immutable 2D grid coordinate record)
│   ├── Coin.java                       (Base coin entity)
│   ├── CoinGenerator.java              (Simple Factory Pattern for coin instantiation)
│   ├── Direction.java                  (Cardinal direction enum with deltas & angles)
│   ├── Game.java                       (Game state, score, speed, grid boundaries)
│   ├── GameMode.java                   (Game modes: Quick, Classic, Hardcore)
│   ├── GameSettings.java               (GoF Singleton for grid preference & high score)
│   ├── GameState.java                  (Lifecycle phase enumeration)
│   ├── GoldCoin.java                   (High-value bonus coin)
│   ├── Obstacle.java                   (Obstacle entity and placement algorithms)
│   ├── RainbowCoin.java                (Speed boost coin)
│   ├── SilverCoin.java                 (Obstacle-spawning coin)
│   ├── Snake.java                      (Snake segments, movement, collision detection)
│   └── SpeedController.java            (DIP functional interface for speed control)
└── view/                               [View Layer]
    ├── GameView.java                   (Canvas rendering, head/tail rotations, UI labels)
    ├── PauseMenuView.java              (In-game pause, settings, and help overlay UI)
    └── ViewManager.java                (JavaFX stage management and scene transitions)
```

**Architectural Rationale**:
- **Separation of Concerns**: Model classes have zero dependencies on JavaFX UI controls or input listeners, making them easier to maintain and unit test.
- **Maintainability and Extensibility**: Adding new coin types, UI screens, or input mechanisms now requires changes only in their dedicated package without risking regressions elsewhere.
- **Improved Code Navigation**: Eliminates the cognitive overhead of searching through a cluttered root package.

---

### Renamed Identifiers and Code Quality Improvements

Adhering to clean code principles and Java naming conventions:
- **`snek` -> `snake`**: Replaced all colloquialisms with descriptive, professional terminology across variable names, parameter lists, and method signatures in all classes.
- **`valKey()` -> `isValidTurn()`**: Renamed this method in `GameController.java` to clearly express its purpose as a boolean predicate checking whether a direction change is legally permitted.
- **`incScore()` -> `recordCoinEaten()`**: Renamed in `Game.java` to clarify that it increments the current level coin counter rather than point score (`addPoints(int)`).
- **`ateCoin(Coin)` -> `resolveCoinConsumption(Coin)`**: Renamed in `Snake.java` to reflect that the method both checks coin collection and advances/grows the snake's tail segments.
- **`getDead()` -> `isDead()`**: Renamed in `Snake.java` to follow standard Java boolean getter conventions.
- **`initalizeMainMenu()` -> `initializeMainMenu()`**: Corrected spelling error in `ViewManager.java` and updated all callers (`Main.java`).
- **Standardized Constants**: Maintained UPPER_SNAKE_CASE for class constants (`X_VALUE`, `Y_VALUE`, `POWER_UP`, `MAX_OBSTACLES`, `HEAD_SAFETY_BUFFER`, `POWER_UP_ROLL_BOUND`, and `GameView` font/margin/rendering constants).

---

## JUnit 5 Test Plan, Test Cases, and Execution Results

To verify correctness, edge-case resilience, and regression safety across the refactored architecture, a comprehensive suite of **74 automated JUnit 5 tests** across **10 test classes** was developed. Because all JavaFX dependencies were removed from `com.comp2042.model` (via the `SpeedController` DIP interface and `GameView` sprite centralization), all 9 model test classes execute as **100% pure-Java unit tests**.

### How to Execute the Test Suite
```bash
mvn clean test
```

### Summary of Test Classes and Results

| Test Class | Layer | Tests | Status | Key Scenarios & Edge Cases Covered |
| :--- | :---: | :---: | :---: | :--- |
| `CellTest` | Model | 2 | **PASS (2/2)** | Immutable coordinate equality, hash codes, delta & `Direction` translations |
| `DirectionTest` | Model | 3 | **PASS (3/3)** | Grid deltas (`dx`, `dy`), head/body rotation angles, 180° `isOpposite()`, 8 corner turn rotations |
| `CoinTest` | Model | 10 | **PASS (10/10)** | Point values, polymorphic `getSpritePath()`, and `applyEffect()` via `SpeedController` for `Coin`, `GoldCoin`, `RainbowCoin`, `BlueCoin`, `SilverCoin` |
| `CoinGeneratorTest` | Model | 7 | **PASS (7/7)** | Deterministic Simple Factory tests using injected `Random` double, obstacle condition checks for `SilverCoin` |
| `GameModeTest` | Model | 4 | **PASS (4/4)** | Speed, border wrap-around, level coin quotas, growth rates, and English descriptions for `QUICK`, `CLASSIC`, `HARDCORE` |
| `GameSettingsTest` | Model | 8 | **PASS (8/8)** | Singleton identity, grid toggle state, high score threshold updates, `@TempDir` disk persistence, and corrupt/negative `highscore.txt` fallback to `0` |
| `GameTest` | Model | 4 | **PASS (4/4)** | Initialization, grid size multiplier, point scoring & high score integration, 3-level progression & victory condition |
| `ObstacleTest` | Model | 7 | **PASS (7/7)** | Boundary bounds, unmodifiable list view, snake/coin collision avoidance, 50-obstacle cap, level 1–3 static layouts, duplicate prevention & 2-tile head safety buffer |
| `SnakeTest` | Model | 14 | **PASS (14/14)** | 4-direction movement, coin growth (`1x` and `2x`), fatal wall collisions, border wrap-around, wrap-onto-edge-obstacle death, per-segment direction tracking across wrap edges, normal & Hardcore duplicated-tail self-collision, `resetPosition()` uncoiling stack |
| `GameControllerTest` | Controller | 15 | **PASS (15/15)** | Non-arrow key rejection, 4-direction 180° reversal blocking, pause menu & help overlay toggling, `G` grid shortcut, resize handling, post-victory input lock, `LEVEL_CLEARED` pause & uncoil spawn, `TAB` HUD preservation, 2-slot rapid U-turn input queue, `onTick()` transitions to `DEAD` and `WON` with injected `SoundManager` verification |
| **Total** | **All** | **74** | **74 Passed, 0 Failed** | **100% Pass Rate across Model and Controller layers** |

---

## Unexpected Problems Encountered and Solutions

1. **IntelliJ IDEA Run Configuration Classpath Issue (`ClassNotFoundException`)**:
   - **Problem**: Following the package restructuring into `com.comp2042.controller`, `com.comp2042.model`, and `com.comp2042.view`, IntelliJ IDEA automatically updated its cached run configuration to `com.comp2042.model.comp2042.Launcher`. Attempting to start the application resulted in `java.lang.ClassNotFoundException: com.comp2042.model.comp2042.Launcher`.
   - **Solution**: Manually edited the Run/Debug Configuration in IntelliJ IDEA, ensuring the Main class correctly pointed to `com.comp2042.Launcher` in the project root module.

2. **Quadratic Fullscreen Scaling Distortion**:
   - **Problem**: When switching to fullscreen mode using the fullscreen key, the snake head and body segments rendered at an enormous scale, overflowing beyond their grid tiles and distorting the game visual layout, while obstacles and coins rendered at standard fullscreen dimensions.
   - **Solution**: Code inspection in `GameView.drawHead()` and `GameView.drawBody()` revealed that each segment's draw dimensions were calculated as `(game.getMultiplier() * fullScale) * fullScale`. Because `gridCanvas` was already scaled by `fullScale`, multiplying by `fullScale` a second time produced quadratic enlargement ($fullScale^2$). Removing the extra `* fullScale` restored proper proportional scaling.

3. **Background Game Loop Persistence on Pause and Main Menu Navigation**:
   - **Problem**: Pressing `ESCAPE` during gameplay originally switched stages and displayed the main menu without stopping the `Timeline animation` loop, allowing the game to continue executing in the background, updating state, and consuming CPU cycles.
   - **Solution**: Refactored `KeyCode.ESCAPE` in `GameController.handle()` to toggle the in-game pause menu overlay (`showPauseMenu()`), which explicitly stops the timeline (`animation.stop()`), and added `returnToMainMenu()` on the pause menu's **Main Menu** button to stop the timeline before closing the game stage.

4. **Input Direction Carryover Across Sessions**:
   - **Problem**: Legacy `public static KeyCode key` and `lastKey` fields in `GameController` retained their values from the previous game session upon restarting. If a player was moving `DOWN` when they exited or died, starting a new game could cause the snake to register `DOWN` instead of the default `LEFT`, leading to unexpected turns or collisions.
   - **Solution**: Replaced the static `KeyCode` fields with encapsulated instance state (`Direction currentDirection = Direction.LEFT` and `Deque<Direction> inputQueue`) that is explicitly reset to `Direction.LEFT` and cleared in the `GameController` constructor, `reset()`, and `loadLevel()`.

5. **Premature Snake Movement on In-Game Pause Toggle (`ESCAPE`)**:
   - **Problem**: When opening and closing the in-game pause menu using `ESCAPE` or clicking "Resume" before the player had initiated movement with an arrow key, the resume logic unconditionally invoked `animation.play()`. This caused the stationary snake to prematurely start moving across the board from its initial spawn position without player intent.
   - **Solution**: Tracked the active game lifecycle state via `GameState` (`READY`, `RUNNING`, `PAUSED`, `LEVEL_CLEARED`, `WON`, `DEAD`) and `prePauseState` in `GameController` (evolving from an initial `gameStarted` guard). When `hidePauseMenu()` is called, `gameState` is restored to `prePauseState`, and `animation.play()` is only invoked if the restored state is `GameState.RUNNING`, ensuring the snake remains stationary in `READY` or `LEVEL_CLEARED` until an arrow key is pressed. Additionally consumed the `KeyEvent` (`event.consume()`) on pause menu toggling to prevent redundant key event propagation.

6. **Playable Arena Visual Boundary Indistinguishability**:
   - **Problem**: In maximized/windowed fullscreen mode, the outer container margins (`gamePane`) and the playable canvas (`gridCanvas`) both shared the same background color (`#feffe4`). Because there was no visual separation, players could not identify the 20x20 grid borders, making it impossible to anticipate wall collisions in border-enabled game modes.
   - **Solution**: Set the non-playable letterbox container (`gamePane`) background to pure white (`#ffffff`) and added a crisp perimeter border (`BORDER_COLOR = Color.web("#b0ab88")`) around the playable arena canvas in `GameView.drawGrid()`, clearly delineating the playable field from non-playable window margins.

7. **Opaque White Background Box on Spawned Coin Sprites**:
   - **Problem**: When rendering spawned coins (`redcoin.png`, `bluecoin.png`, `goldcoin.png`, `rainbowcoin.png`, `silvercoin.png`) on top of the newly implemented checkerboard grid pattern, an unwanted opaque white square box appeared around the circular coin sprites. Pixel analysis revealed the original image assets lacked an alpha transparency channel on their corner pixels (`A=255, R~248, G~250, B~250`), producing visible square white artifacts over darker checkered tiles.
   - **Solution**: Processed all five coin PNG assets to replace the solid near-white background pixels outside the circular coin diameter ($radius > 530px$) with 100% alpha transparency (`A=0`), including smooth anti-aliased perimeter edge blending. Additionally updated `GameView.drawGrid()` to center each coin sprite proportionally inside its grid tile.

8. **Stale Entity Ghosting on Window Resize and Fullscreen Spam (`F11`)**:
   - **Problem**: When rapidly toggling fullscreen via `F11` or resizing the window, ghost duplicate images of coins and snake segments appeared at their initial starting positions in the background. Investigation showed that the JavaFX `Scene` dimension change listeners registered in `MainMenuController` captured static closure references to the initial `coin` and `snake` local variables instantiated at match launch. Whenever `fitToWindow()` was triggered by resize events, it redrew these obsolete, stale entity references instead of the controller's active live entities.
   - **Solution**: Delegated window resize events to a dedicated `handleResize(width, height)` handler in `GameController`, which supplies the authoritative, currently active `coin`, `snake`, and `obstacle` references. Additionally added `gc.clearRect(...)` to `GameView.drawGrid()` prior to redrawing, guaranteeing a clean canvas without lingering render artifacts.

9. **Continued Snake Movement After Victory (`YOU WON!`)**:
   - **Problem**: When the player collected the final coin of Level 3, the win branch in `GameController` displayed the `"YOU WON!"` overlay and returned from the tick callback without calling `animation.stop()`, while the top of the `Timeline` tick only checked `snake.isDead()`. Consequently, the snake continued moving across the board on subsequent ticks after winning, allowing it to collide with walls/obstacles (triggering `"GAME OVER"` on top of `"YOU WON!"`) or re-consume the final coin.
   - **Solution**: Extracted the `Timeline` tick body into `onTick()`, transitioned `gameState` to `GameState.WON`, invoked `animation.stop()` immediately inside the final level victory branch, and guarded `onTick()` with `if (game.gameWon() || gameState != GameState.RUNNING)` so the game loop halts cleanly upon victory.

10. **Level Transition Failure to Pause, Snake Length Reset, and Broken Pause Resume**:
    - **Problem**: When advancing to a new level, `GameController.loadLevel()` originally reset the movement flag without stopping the `Timeline` animation, causing the snake to immediately move left from the center of the new level without player input. Because the start flag was false while the timeline was running, pausing and clicking "Resume" failed to restart movement. Furthermore, `Snake.resetPosition()` cleared the body list to a single segment, wiping out the player's accumulated snake length between levels.
    - **Solution**: Introduced the `GameState` enum (`READY`, `RUNNING`, `PAUSED`, `LEVEL_CLEARED`, `WON`, `DEAD`) in `GameController` (with `prePauseState` restoration on pause/resume) and called `animation.stop()` in `loadLevel()` with `gameState = GameState.LEVEL_CLEARED`. Updated `Snake.resetPosition()` to stack all accumulated body segments onto the initial spawn tail tile `(x / 2 + 1, y / 2)` so the snake preserves its full length and smoothly uncoils from the center spawn block as it moves in the new level.

11. **`TAB` Reset Overwriting Full In-Game HUD Label**:
    - **Problem**: Pressing `TAB` in `GameController.handle()` invoked `reset()`, which properly updated `scoreLabel` to the complete HUD format (`[Classic Mode] Level 1/3 | Coins: 0/8 | Score: 0`) via `gameView.updateScoreLabel()`, but the next statement in `handle()` immediately overwrote `scoreLabel` with the legacy `"Score: 0"` string.
    - **Solution**: Removed the redundant `scoreLabel.setText("Score: " + game.getScorePoints())` statement from the `KeyCode.TAB` branch in `GameController.handle()`, preserving the full HUD format upon match reset.

12. **Stale Corner Sprites in Legacy `turnArray` Across Resets and Levels**:
    - **Problem**: `GameView.turnArray` was originally allocated in a field initializer using static `MainMenuController` constants before the `Game` model existed, and was only cleared cell-by-cell when the snake's tail (`body.get(0)`) passed over a corner tile. If a player reset the match (`TAB`) or cleared a level after turning—before the tail reached the corner coordinate—the non-zero turn code remained stuck in `turnArray[x][y]`, causing bent corner sprites to render on a straight snake body whenever the snake later crossed that tile.
    - **Solution**: Initially resolved by initializing and clearing `turnArray` on reset and level advance, and subsequently refactored by completely eliminating the stateful 2D `turnArray` grid in `GameView` in favor of stateless per-segment `Direction` comparisons (`snake.getSegmentDirection(index - 1)` vs `snake.getSegmentDirection(index)` via `Direction.getCornerRotation(incoming, outgoing)`), permanently preventing stale corner artifacts across resets and levels.

13. **Border Wrap-Around Bypassing Obstacle Collision Detection**:
    - **Problem**: In `Snake.move(Direction dir)`, the obstacle collision check (`obstacle.getObstacles().contains(head)`) was originally evaluated inside the `if` branch prior to the `else if` branch that wrapped `head` across the grid boundary when `noBorder` or `ignoreBorders` was active. When the snake crossed a border, `head` temporarily held an out-of-bounds coordinate (e.g., `(-1, y)`), which never matched any in-bounds obstacle, and then wrapped onto the opposite edge (e.g., `(gx - 1, y)`) without re-checking for obstacles—allowing the snake to pass straight through border obstacles.
    - **Solution**: Restructured `Snake.move(Direction dir)` to resolve boundary wrapping first and then evaluate `if (!dead && obstacle.getObstacles().contains(head))` against the final destination coordinate, reverting `head` to `prevHead` and marking `dead = true` upon collision.

14. **Unfair Silver-Coin Obstacle Spawns and Duplicate Obstacle Coordinates**:
    - **Problem**: `Obstacle.newObstacles()` only rejected candidate coordinates matching `coin.getPos()`, `snake.getBody()`, or `snake.getHead()`. It did not check `obstacles.contains(p)` (allowing duplicate obstacle entries on the same tile) and did not maintain any safety distance in front of the snake's moving head, allowing obstacles to spawn 1 tile ahead of the head and cause unavoidable instant death.
    - **Solution**: Updated `Obstacle.newObstacles()` to reject existing obstacle tiles (`obstacles.contains(p)`) and added `isTooCloseToHead(Cell, Cell)` to enforce a 2-tile safety buffer (`HEAD_SAFETY_BUFFER = 2`) around `snake.getHead()` (accounting for border wrap-around distance).

15. **Dropped Fast Directional Inputs on Quick U-Turns and `ImageView.snapshot()` Render Stutter**:
    - **Problem**: `GameController` used a single boolean lock (`keyPressed = true`) to block additional key presses within the same `Timeline` tick (~118ms at speed 8.5). When a player rapidly pressed two perpendicular keys (e.g., `UP` then `RIGHT` while traveling `LEFT`) to perform a tight 1-tile U-turn, the second input arrived before `onTick()` cleared `keyPressed` and was silently dropped. Additionally, `GameView.drawHead()` and `drawBody()` invoked `ImageView.snapshot()` for every snake segment on every tick, allocating dozens of offscreen textures per frame.
    - **Solution**: Added a 2-slot FIFO input queue (`Deque<Direction> inputQueue = new ArrayDeque<>(MAX_INPUT_QUEUE_SIZE)`) in `GameController` that validates rapid second turns against the preceding queued direction (`isValidTurnFrom(Direction, Direction)`) and dequeues one turn per tick. Replaced all `ImageView.snapshot()` calls in `GameView` with direct hardware-accelerated canvas rotation (`drawRotatedImage()` using `gc.save()`, `gc.translate()`, `gc.rotate()`, `gc.drawImage()`, `gc.restore()`).

16. **Tail and Body Sprite Rotation Glitches on Screen-Wrap Borders and Hardcore Double Growth**:
    - **Problem**: `GameView.drawBody()` and `Snake.getBodyDir()` originally inferred segment orientation by comparing neighboring segment coordinates (`next.y == point.y - 1`, etc.), falling back to `90°` (pointing right) whenever none of the three `±1` comparisons matched. When the snake wrapped across the top, bottom, or left border (where adjacent segments were 19 tiles apart across the grid), or when `+2` growth in Hardcore Mode duplicated the tail coordinate (`point.y == next.y` even during vertical movement), the tail and body rotation snapped sideways to `90°` / `270°`.
    - **Solution**: Added a parallel `ArrayList<Direction> bodyDirs` in `Snake` to store the true movement `Direction` of every segment alongside `body`, and updated `GameView.drawBody()` to read tail, straight body, and corner rotation angles directly from `snake.getTailDir()`, `outgoing.getBodyAngle()`, and `Direction.getCornerRotation(incoming, outgoing)`.

17. **High Score File Git Tracking and Unit Test Disk Side Effects**:
    - **Problem**: Tracking the runtime `highscore.txt` save file in Git caused working tree modifications whenever a player beat their high score. Additionally, because `Game.addPoints()` called `GameSettings.getInstance().updateHighScore()`, running JUnit tests (such as `CoinTest`) before `GameSettingsTest` wrote test scores directly to the player's real `highscore.txt` file, while `resetDefaults()` set `highScoreFile = null`, making behavior dependent on test execution order.
    - **Solution**: Added `highscore.txt` to `.gitignore`, logged I/O errors in `loadHighScore()` and `saveHighScore()`, and introduced a `persistenceEnabled` flag in `GameSettings` (disabled automatically during unit tests via `JavaFXTestBase` and `resetDefaults()` while keeping `highScoreFile = DEFAULT_HIGH_SCORE_FILE`).

18. **Package Directory Mismatch on `Launcher.java` and Misplaced Javadoc Annotation Order**:
    - **Problem**: `Launcher.java` declared `package com.comp2042;` at the top of the file but was physically located inside the `src/main/java/com/comp2042/view/` subdirectory instead of `src/main/java/com/comp2042/`. Additionally, in `MainMenuController.java`, the `/** ... */` Javadoc comment on `initialize()` was placed *below* the `@FXML` annotation rather than above it, preventing the `javadoc` documentation tool from attaching the description to the method.
    - **Solution**: Moved `Launcher.java` to its proper root package directory `src/main/java/com/comp2042/Launcher.java` with full class and method Javadoc comments, and reordered the Javadoc block above `@FXML` on `MainMenuController.initialize()`.

19. **Hardcore Mode Duplicated-Tail Self-Overlap Bug in `Snake.move()`**:
    - **Problem**: `Snake.move(Direction)` exempted the tail cell `body.get(0)` from self-collision (`!body.get(0).equals(head)`) because `body.get(0)` is normally vacated when `resolveCoinConsumption()` calls `body.remove(0)` on the same tick. However, in Hardcore Mode (`growthRate = 2`) or during level-spawn uncoiling, the tail coordinate is duplicated at both `body.get(0)` and `body.get(1)`, meaning the cell remains occupied even after `body.remove(0)` removes index `0`. The unconditional `!body.get(0).equals(head)` check allowed the snake's head to overlap its stationary duplicated tail without dying.
    - **Solution**: Updated the self-collision check in `Snake.move(Direction)` to `if (body.size() > 1 && body.subList(1, body.size()).contains(head)) { dead = true; }`, ensuring the tail exemption applies only when `body.get(0)` appears once in `body` and is genuinely vacating the cell on that tick.

20. **JavaFX Application Thread Race Conditions in Controller Unit Tests**:
    - **Problem**: Executing `GameControllerTest` methods on JUnit's background worker thread while manipulating JavaFX `Timeline`, `Canvas`, `Scene`, and `Label` nodes could trigger intermittent thread-affinity issues or non-deterministic animation status reads across different machines.
    - **Solution**: Implemented `FxThreadExtension` (`InvocationInterceptor`) in `JavaFXTestBase` to marshal every `@BeforeEach` and `@Test` invocation in JavaFX test subclasses onto the JavaFX Application Thread via `Platform.runLater(...)` and a `CountDownLatch`, guaranteeing thread-safe, deterministic test execution.
