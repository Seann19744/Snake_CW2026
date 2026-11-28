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
   - Replaced basic difficulty levels and the legacy main menu dropdown with a dedicated **Select Difficulty Screen** (`difficultyOverlay` in `MainMenu.fxml` & `MainMenuController.java`) triggered upon clicking **Start**, displaying each mode button on the left alongside a natural-English rule summary on the right:
     - **Classic Mode**: Standard speed (8.5), fatal outer borders, standard growth (+1 segment per coin), coins to clear levels: 8 -> 10 -> 12 (30 coins total to win).
     - **Quick Mode**: Standard speed (8.5), border wrap-around enabled (`noBorder = true`), 2 fewer coins per level: 6 -> 8 -> 10 (24 coins total to win).
     - **Hardcore Mode**: High speed (13.0), fatal borders, +2 coins per level: 10 -> 12 -> 14 (36 coins total to win), and **double snake growth (+2 segments per coin eaten)**.
   - **Automatic In-Game Level Progression**:
     - Replaced the legacy 398-coin endless requirement with structured level advancement based on the exact count of coins eaten, decoupling victory from random score luck.
     - **Level 1 (The Open Field)**: Clean 20x20 open grid.
     - **Level 2 (Four Pillars)**: 4 static 2x2 stone pillars spawned in quadrants to restrict turning space.
     - **Level 3 (The Labyrinth)**: Interior corridor barriers dividing the field into interconnected quadrants. Completing Level 3 triggers the victory screen (**"YOU WON!"**).
   - **Live In-Game HUD**: Displays live mode, level, coin quota, and score: e.g., `[Classic Mode] Level 2/3 | Coins: 4/10 | Score: 45`.

2. **Audio Effects & `SoundManager` Service**:
   - Replaced an unused audio path string with a dedicated `SoundManager` class (`com.comp2042.controller.SoundManager`) that loads `/resources/views/res/coinSound.wav` via JavaFX `AudioClip`.
   - Injected `SoundManager` into `GameController` (supporting a custom `Runnable` callback for silent, deterministic unit testing) to play a sound effect every time the snake consumes a coin.

3. **Bug Fix: Rainbow Coin Spawning Logic**:
   - Resolved a bug in the original coin-spawning logic where `ran == 1` was duplicated in the if-else chain (`if (ran == 1) ... else if (ran == 1) ...`), making `RainbowCoin` unreachable dead code.
   - Updated the condition to `RAINBOW_COIN_ROLL = 2` and encapsulated all coin roll thresholds (`POWER_UP_ROLL_BOUND = 12`, `GOLD_COIN_ROLL = 1`, `RAINBOW_COIN_ROLL = 2`, `BLUE_COIN_ROLL = 3`, `SILVER_COIN_ROLL = 4`) inside `CoinGenerator.generateCoin(...)`.

4. **Bug Fix: Reverse Direction Suicide Prevention & 2-Slot Turn Queue (`isValidTurnFrom`)**:
   - Resolved a flaw in directional input validation (`isValidTurn` / `isValidTurnFrom`, formerly `valKey`) where pressing `DOWN` while traveling `UP` was previously allowed due to a self-comparison bug, causing immediate 180-degree self-collision.
   - Encapsulated opposite-direction checks in `Direction.isOpposite(Direction)` and added a 2-slot FIFO input queue (`Deque<Direction> inputQueue`, `MAX_INPUT_QUEUE_SIZE = 2`) in `GameController` so rapid perpendicular U-turns are buffered without dropping inputs or allowing 180-degree reversals.

5. **Bug Fix: Leftmost Obstacle Column Generation & Safe Obstacle Spawning**:
   - Resolved an indexing issue in `Obstacle.newObstacles()` where `rnd.nextInt(x - 1) + 1` restricted obstacles to `[1, x-1]`, preventing obstacles from ever spawning on the leftmost grid column (`x = 0`).
   - Fixed to `rnd.nextInt(x)` across the full grid width, prevented duplicate obstacle coordinates, and added a 2-tile Chebyshev safety buffer (`HEAD_SAFETY_BUFFER = 2` via `isTooCloseToHead(Cell, Cell)`) around the snake's head with a cap of `MAX_OBSTACLES = 50`.

6. **Bug Fix: Fullscreen Toggle Keybindings & Dynamic Window Resizing**:
   - Resolved a usability bug in the starter codebase where fullscreen was bound exclusively to `KeyCode.PLUS` and `KeyCode.MINUS`, which could not be triggered on standard keyboards without dedicated numpads.
   - Standardized fullscreen toggling to `KeyCode.F11` (`GameView.toggleFullScreen(...)`) and disabled JavaFX's default `ESC` fullscreen exit key combination (`KeyCombination.NO_MATCH` in `ViewManager.initGameStage()`) so `ESC` exclusively toggles the pause menu even while in fullscreen.
   - Added live scene width/height listeners routed through `GameController.handleResize(width, height)` and `GameView.fitToWindow(...)` so the board, sprites, and HUD fonts rescale proportionally whenever the window is resized or fullscreen is toggled.

7. **Bug Fix: Fullscreen Visual Scaling for Snake**:
   - Fixed a rendering scaling bug in `GameView.java` where the snake's head and body segments were scaled by `fullScale` twice: `(game.getMultiplier() * fullScale) * fullScale`.
   - This caused the snake to render disproportionately large and overflow grid tiles in fullscreen mode. Removing the extra `* fullScale` restored correct 1:1 proportional scaling with the game grid.

8. **Bug Fix: ESC Key Game Loop Termination, In-Game Pause Menu, and State Cleanup**:
   - Fixed a bug in the starter codebase where pressing `ESCAPE` returned the user to the main menu but allowed the JavaFX `Timeline` animation loop to keep running in the background.
   - Refactored `ESCAPE` to toggle the in-game pause menu overlay (`PauseMenuView`), calling `animation.stop()` and saving the pre-pause `GameState` (`READY`, `RUNNING`, `LEVEL_CLEARED`), while selecting **Main Menu** inside the pause overlay invokes `returnToMainMenu()` to halt `animation.stop()` before closing the game stage.
   - Fixed cross-session input bleed caused by legacy `public static KeyCode key` and `lastKey` fields by replacing them with encapsulated instance state (`Direction currentDirection = Direction.LEFT` and `Deque<Direction> inputQueue`) initialized to `Direction.LEFT` and cleared in the constructor, `reset()`, and `loadLevel()`.

9. **In-Game Controls & Gameplay Mechanics**:
   - **Movement**: Arrow keys (`UP`, `DOWN`, `LEFT`, `RIGHT`) start or resume movement from `READY` / `LEVEL_CLEARED` and steer the snake.
   - **Pause Menu**: Press `ESCAPE` to pause the animation loop and toggle the in-game pause menu (`Resume`, `Settings`, `?` How to Play, `Main Menu`).
   - **Grid Toggle**: Press `G` (or use Main Menu / Pause Menu Settings) to toggle the alternating checkerboard arena grid on/off.
   - **Fullscreen Toggle**: Press `F11` to toggle fullscreen mode.
   - **Reset Game**: Press `TAB` to reset the snake, coin, obstacles, level, score, and canvas back to Level 1 without quitting.
   - **Power-Up Coins**:
     - Regular Coin (Red): +5 points, extends snake body.
     - Gold Coin: +15 points.
     - Rainbow Coin: +5 points, temporary speed boost (`+5.0` rate).
     - Blue Coin: +5 points, temporarily enables passing through borders without dying.
     - Silver Coin: +5 points, dynamically spawns random obstacle blocks outside the head's 2-tile safety radius.

10. **Architectural MVC Refactoring & Pure-Java Model Layer (DIP)**:
    - Reorganized all classes from the flat default package `com.comp2042` into distinct architectural layers: `model`, `view`, and `controller`.
    - Eliminated all `javafx.*` and `java.awt.*` dependencies from `com.comp2042.model` by introducing the `SpeedController` `@FunctionalInterface` (Dependency Inversion Principle), replacing `java.awt.Point` with the immutable `Cell` record, and centralizing all `Image` and `Color` rendering assets in `GameView`.

11. **Code Cleanup, Encapsulation & Dead Code Removal**:
    - Removed unused variables, dead methods, and obsolete classes (`Difficulty` enum, `legacyScoreMultiplier`, `calculateBonusScore()`, `unusedObstacleCount`, `MainMenuController.getxValue()`/`getyValue()`, `Snake.move(char)`, `Direction.fromChar(char)`, `Snake.getDirection()`, unused `GameSettings` accessors, `Game.totalCoinsEaten`, and redundant `getPoints()` overrides in `BlueCoin`, `RainbowCoin`, and `SilverCoin`).
    - Deleted unused resource assets (`SnakeLogo.png`, `green_button04.png`, `kenvector_future.ttf`) and merged duplicate `.button` and `.startAndQuitBtn` CSS blocks in `styling.css`.
    - Deduplicated mode descriptions in `MainMenu.fxml` (single source of truth in `GameMode.getDescription()`) and shared the "HOW TO PLAY" UI builder via `PauseMenuView.populateHelpContent(VBox)` (DRY principle).
    - Encapsulated `GameView`'s UI components as `private` fields with getters, encapsulated `Obstacle.getObstacles()` and `Snake.getBody()` as unmodifiable `List<Cell>` views, and replaced magic numbers across `Obstacle`, `CoinGenerator`, and `GameView` with descriptive named constants.

12. **Code Readability, Naming Conventions & Comprehensive Javadocs**:
    - Renamed informal identifier `snek` to standard `snake`, `valKey()` to `isValidTurn()`, `incScore()` to `recordCoinEaten()`, `ateCoin()` to `resolveCoinConsumption()`, `getDead()` to `isDead()`, and `initalizeMainMenu()` to `initializeMainMenu()`.
    - Added comprehensive class-level, constructor, constant, and method-level Javadoc documentation (`@param`, `@return`) across all 23 classes in `com.comp2042`, verified with JDK 25 `javadoc -Xdoclint:all`.

13. **Design Pattern: GoF Factory Pattern (`CoinGenerator`)**:
    - Extracted coin creation out of `GameController` and `MainMenuController` into a dedicated `CoinGenerator` class (`com.comp2042.model.CoinGenerator`), ensuring consistent factory instantiation from the very first coin spawned in `MainMenuController.launchSnake()`.
    - Encapsulates probability distributions and board condition checks (e.g., ensuring `SilverCoin` only spawns when the board has no obstacles).
    - Enables dependency injection of `Random` for deterministic unit testing.

14. **SOLID Refactoring: Polymorphic Power-Up Effects & Sprite Resolution (Open-Closed Principle)**:
    - Replaced the hardcoded class-type checking ladder (`if (coin.getClass().equals(RainbowCoin.class)) ...`) in `GameController.powerCoin()` with a polymorphic `applyEffect(Game, Snake, Obstacle, SpeedController)` method across the `Coin` hierarchy.
    - Replaced the `instanceof` chain in `GameView.getCoinImage(Coin)` with a polymorphic `getSpritePath()` method on `Coin` and its subclasses, paired with an image cache (`Map<String, Image>`) in `GameView`.
    - Each coin subclass encapsulates its own effect and sprite path (`RainbowCoin` adds speed bonus, `BlueCoin` enables border-crossing, `SilverCoin` spawns obstacles, `GoldCoin` adds 15 points).
    - New coin types can now be introduced without modifying existing controller or view logic, fully conforming to the Open-Closed Principle (OCP) and Single Responsibility Principle (SRP).

15. **Persistent Best Score Tracking & Pixel Art Main Menu Display**:
    - Added persistent high score tracking in `GameSettings` (`highscore.txt` in the project root directory), automatically saving new high score records whenever points are earned (`Game.addPoints(int)`) and reloading them on application startup.
    - Displays a top-centered retro `.pixel-badge` banner (`BEST SCORE: <score>`) with a pixel gold coin icon on the Main Menu that automatically refreshes when returning from a game session.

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
- **Purpose**: Implements the GoF Factory Pattern for generating `Coin` instances and subclasses.
- **Justification**: Decouples coin generation from controller classes. Encapsulates probability-based power-up selection and board condition validation. Supports constructor dependency injection with `java.util.Random`, enabling deterministic unit testing.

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
- Moved to package `com.comp2042.controller`.
- Replaced the main menu `ComboBox` dropdown with a dedicated **Select Difficulty** overlay (`difficultyOverlay`) opened via `handleStart()`.
- Added handlers (`handleQuickMode()`, `handleClassicMode()`, `handleHardcoreMode()`, `handleCloseDifficulty()`) and dynamic description labels (`lbl_quickDesc`, `lbl_classicDesc`, `lbl_hardcoreDesc`) populated exclusively from `GameMode.getDescription()` (removing duplicate hardcoded description attributes from `MainMenu.fxml`).
- Added top-right `?` help button handlers (`handleOpenHelp()`, `handleCloseHelp()`) controlling the **How to Play** overlay (`helpOverlay`), with `helpContentBox` populated dynamically via `PauseMenuView.populateHelpContent(helpContentBox)`.
- Added `handleQuit()` handler for the main menu **Quit** button to cleanly close the stage and exit the JavaFX application via `Platform.exit()`.
- Added `drawPixelArtBackground()` on `menuBgCanvas` to render a retro 25x25 checkerboard tile grid (`#feffe4` / `#f1efd2`), double-layered pixel arcade border with corner rivets, and decorative pixel-art snake and coin sprites.
- Added `lbl_highScore` binding and `updateHighScoreLabel()` (with a `showingProperty()` stage listener) to display the persistent best score at the top of the Main Menu.
- Refactored `startGame(GameMode)` and `launchSnake(Stage, GameMode)` to launch the game directly with the selected `GameMode` and instantiate the initial coin via `new CoinGenerator().generateCoin(...)`.
- Replaced hardcoded char constant `DIFFICULTY = 'N'` with dynamic selection.

### 3. `src/main/resources/resources/views/MainMenu.fxml` & `styling.css`
- Updated `fx:controller` attribute to match the new package path: `com.comp2042.controller.MainMenuController`.
- Replaced the `<ComboBox>` dropdown with a structured `<StackPane fx:id="difficultyOverlay">` screen containing left-aligned `startAndQuitBtn` mode buttons (`Quick`, `Classic`, `Hardcore`) paired with right-aligned wrapped English description labels in `HBox` rows, plus a `Back` navigation button.
- Added a top-right `?` button (`btn_help`) and `<StackPane fx:id="helpOverlay">` explaining all keyboard controls (`Arrow Keys`, `ESC`, `G`, `F11`, `TAB`) and coin power-up effects with embedded `16x16` pixel coin sprite icons.
- Added a harmonized **Quit** button (`btn_quit`) styled with `startAndQuitBtn` and aligned below **Start** and **Settings**.
- Redesigned the menu theme in `MainMenu.fxml` and `styling.css` with a background `<Canvas fx:id="menuBgCanvas">`, retro 8-bit bordered dialog cards (`.pixel-card`), cartridge-style slot containers (`.pixel-slot`), top-centered high score badge (`.pixel-badge` with `lbl_highScore`), shaded pixel headers (`.pixel-header`), harmonized `130x40` buttons, golden hover highlights (`#ffe66d`), and tactile 8-bit button press offsets.

### 4. `com.comp2042.controller.GameController`
- Moved to package `com.comp2042.controller` and updated model and view imports.
- **Single Responsibility & Audio Dependency Injection**: Extracted `AudioClip` loading and playback into `SoundManager`, injected via constructor chaining alongside `CoinGenerator` while keeping directional input handling and the 2-slot FIFO turn queue (`Deque<Direction> inputQueue`, `MAX_INPUT_QUEUE_SIZE = 2`) cohesive inside `GameController`.
- **Factory Pattern Integration**: Injected `CoinGenerator` to handle coin spawning in `newCoin()` and `reset()`, removing hardcoded random coin instantiation from the controller.
- **Polymorphic Power-Up Handling (OCP & DIP)**: Refactored `powerCoin()` to delegate directly to `coin.applyEffect(game, snake, obstacle, animation::setRate)` via the `SpeedController` functional interface, removing fragile `getClass().equals(...)` conditionals and conforming to the Open-Closed and Dependency Inversion Principles.
- **Rainbow Coin Bug Fix**: Corrected the original condition in coin spawning from duplicate `ran == 1` to `ran == 2` (subsequently extracted into `CoinGenerator.generateCoin(...)` as `RAINBOW_COIN_ROLL = 2`), making `RainbowCoin` spawnable during gameplay.
- **Direction Reversal Bug Fix**: In `isValidTurn()` (formerly `valKey()`), resolved the self-comparison bug (`!this.key.equals(KeyCode.DOWN)` when checking `DOWN`) and refactored direction validation to `isValidTurnFrom(Direction, Direction)` using `!candidateDir.isOpposite(currentDir)`, preventing instant 180° suicide turns across all four directions.
- **Audio Integration**: Replaced the unused String variable `coinSoundPath` with functional JavaFX `AudioClip` playback (`/resources/views/res/coinSound.wav`) triggered via `soundManager.playCoinSound()` whenever `snake.resolveCoinConsumption(coin)` returns `true`.
- **Fullscreen (`F11`) & Grid (`G`) Keybindings**: Replaced the legacy numpad-only `KeyCode.PLUS` / `KeyCode.MINUS` fullscreen triggers with `KeyCode.F11` (`gameView.toggleFullScreen(stage, obstacle, snake, coin)`) and added `KeyCode.G` to toggle the checkerboard grid via `GameSettings`.
- **ESC Key & Pause Menu Handling**: Fixed the legacy `KeyCode.ESCAPE` bug where the `Timeline` animation continued running in the background; `KeyCode.ESCAPE` now calls `togglePauseMenu()` (halting `animation.stop()` in `GameState.PAUSED`), while `returnToMainMenu()` stops the animation before closing the game stage.
- **Direction State Initialization**: Replaced the legacy `public static KeyCode key` and `lastKey` fields with instance field `Direction currentDirection = Direction.LEFT` and `Deque<Direction> inputQueue`, explicitly reset to `Direction.LEFT` and cleared in the constructor, `reset()`, and `loadLevel()` so direction states never bleed into subsequent games.
- **`GameState` Lifecycle, Level Progression & Resize Handling**: Replaced boolean state flags with the `GameState` enum (`READY`, `RUNNING`, `PAUSED`, `LEVEL_CLEARED`, `WON`, `DEAD`) and `prePauseState` tracking, extracted `onTick()` and `loadLevel(int)` for 3-level progression, and added `handleResize(double, double)` for live window scaling.
- **Dead Code Removal & Javadocs**: Removed unused fields `legacyScoreMultiplier`, `unusedObstacleCount`, unused method `calculateBonusScore()`, and unused imports (`javafx.scene.media.Media`, `MediaPlayer`, `java.io.File`), and added comprehensive Javadocs to all constructors and methods.

### 5. `com.comp2042.model.Game`
- Moved to package `com.comp2042.model`.
- Removed duplicate assignment statement `this.powerUp = powerUp;`, unused `Color snakeColor` field, and unused `totalCoinsEaten` counter.
- Refactored constructor signature from `Game(int x, int y, boolean powerUp, char difficulty)` to `Game(int x, int y, boolean powerUp, GameMode gameMode)`, extracting speed, border behavior, and level coin quotas from `GameMode`.
- Added 3-level progression tracking (`MAX_LEVEL = 3`, `currentLevel`, `levelCoinsEaten`, `recordCoinEaten()`, `isLevelCompleted()`, `advanceLevel()`, `gameWon()`, `getCoinsRequiredForCurrentLevel()`).
- Updated `addPoints(int)` to notify `GameSettings.getInstance().updateHighScore(scorePoints)` so new high score records are immediately persisted to `highscore.txt`.

### 6. `com.comp2042.model.Obstacle`
- Moved to package `com.comp2042.model` and replaced mutable `java.awt.Point` with the immutable `Cell` record (removing JavaFX `Color` dependencies).
- Replaced magic numbers with named constants (`MAX_OBSTACLES = 50`, `HEAD_SAFETY_BUFFER = 2`, `MAX_SPAWN_ATTEMPT_MULTIPLIER = 4`).
- Fixed coordinate generation in `newObstacles()`: changed `rnd.nextInt(x - 1) + 1` to `rnd.nextInt(x)` so obstacles can spawn on column 0, prevented duplicate obstacle coordinates, and added `isTooCloseToHead(Cell, Cell)` to enforce a 2-tile safety radius (with wrap-around) around the snake's head.
- Added `loadLevelLayout(int)` to generate static level obstacle layouts (Level 1 Open Field, Level 2 Four Pillars, Level 3 The Labyrinth), `addObstacle(Cell)`, and `reset()`.
- Encapsulated `getObstacles()` to return an unmodifiable view `Collections.unmodifiableList(obstacles)` (`List<Cell>`).

### 7. `com.comp2042.view.GameView`
- Moved to package `com.comp2042.view`.
- Fixed fullscreen distortion: removed duplicate `* fullScale` in `drawHead()` and `drawBody()`, eliminating quadratic scaling of snake segments.
- Renamed parameter `snek` to `snake` in rendering methods (`drawGrid`, `drawHead`, `drawBody`).
- Centralized all snake and coin sprite `Image` assets and named rendering/color/font/margin constants (`ARENA_COLOR`, `CHECKERBOARD_ALT_COLOR`, `BORDER_COLOR`, `OBSTACLE_COLOR`, `FONT_FAMILY`, `MIN_SCORE_FONT_SIZE`, `WINDOW_MARGIN_WIDTH`, etc.) inside `GameView`, removing all JavaFX dependencies from `com.comp2042.model`.
- Replaced the `instanceof` chain in `getCoinImage(Coin)` with polymorphic sprite caching (`coinImages.computeIfAbsent(coin.getSpritePath(), Image::new)`).
- Replaced the legacy 2D `turnArray` grid with stateless per-segment `Direction` comparisons (`snake.getSegmentDirection(index)` and `Direction.getCornerRotation(incoming, outgoing)`) and skipped stacked duplicate spawn/tail cells.
- Extracted in-game pause overlay UI into `PauseMenuView` (SRP), replaced `ImageView.snapshot()` allocations with direct canvas rotation (`drawRotatedImage()`), added checkerboard grid rendering and arena border stroke, and added `updateStateOverlays(GameState)` and formatted HUD `updateScoreLabel()`.
- Encapsulated `gridCanvas`, `gc`, `gameOverLabel`, `gameWonLabel`, `scoreLabel`, and `pauseOverlay` as `private` fields with getters, and removed the redundant `GraphicsContext gc` parameter from `drawGrid(Coin, Snake, Obstacle)`.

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
│   ├── CoinGenerator.java              (GoF Factory Pattern for coin instantiation)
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
| `CoinGeneratorTest` | Model | 7 | **PASS (7/7)** | Deterministic Factory Pattern tests using injected `Random` double, obstacle condition checks for `SilverCoin` |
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
