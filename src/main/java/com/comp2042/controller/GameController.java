package com.comp2042.controller;

import com.comp2042.Main;
import com.comp2042.model.*;
import com.comp2042.view.GameView;
import javafx.animation.Animation;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.util.ArrayDeque;
import java.util.Deque;

/**
 * Primary gameplay controller coordinating the MVC interaction between the domain models
 * ({@link Snake}, {@link Coin}, {@link Obstacle}, {@link Game}), the view layer ({@link GameView}),
 * the JavaFX {@link Timeline} game loop, keyboard input buffering, and audio playback ({@link SoundManager}).
 */
public class GameController {
    private static final int MAX_INPUT_QUEUE_SIZE = 2;

    private Snake snake;
    private Coin coin;
    private GameView gameView;
    private Game game;
    private Stage stage;
    private Obstacle obstacle;
    private final CoinGenerator coinGenerator;
    private final SoundManager soundManager;

    private Direction currentDirection = Direction.LEFT;
    private boolean keyPressed = false;
    private final Deque<Direction> inputQueue = new ArrayDeque<>(MAX_INPUT_QUEUE_SIZE);
    private GameState gameState = GameState.READY;
    private GameState prePauseState = GameState.READY;

    /**
     * Constructs a {@code GameController} using a default {@link CoinGenerator} and {@link SoundManager}.
     *
     * @param snake the player's snake model
     * @param coin the initial coin on the board
     * @param game the game state and progression model
     * @param gameView the view responsible for rendering the board and overlays
     * @param obstacle the obstacle manager for the board
     * @param stage the JavaFX stage hosting the game scene
     */
    public GameController(Snake snake, Coin coin, Game game, GameView gameView, Obstacle obstacle, Stage stage) {
        this(snake, coin, game, gameView, obstacle, stage, new CoinGenerator(), new SoundManager());
    }

    /**
     * Constructs a {@code GameController} with an injected {@link CoinGenerator} and default {@link SoundManager}.
     *
     * @param snake the player's snake model
     * @param coin the initial coin on the board
     * @param game the game state and progression model
     * @param gameView the view responsible for rendering the board and overlays
     * @param obstacle the obstacle manager for the board
     * @param stage the JavaFX stage hosting the game scene
     * @param coinGenerator the factory used to spawn new coins
     */
    public GameController(Snake snake, Coin coin, Game game, GameView gameView, Obstacle obstacle, Stage stage, CoinGenerator coinGenerator) {
        this(snake, coin, game, gameView, obstacle, stage, coinGenerator, new SoundManager());
    }

    /**
     * Constructs a {@code GameController} with explicit dependencies for coin generation and audio playback.
     *
     * @param snake the player's snake model
     * @param coin the initial coin on the board
     * @param game the game state and progression model
     * @param gameView the view responsible for rendering the board and overlays
     * @param obstacle the obstacle manager for the board
     * @param stage the JavaFX stage hosting the game scene
     * @param coinGenerator the factory used to spawn new coins
     * @param soundManager the audio manager used to play sound effects
     */
    public GameController(Snake snake, Coin coin, Game game, GameView gameView, Obstacle obstacle, Stage stage,
                          CoinGenerator coinGenerator, SoundManager soundManager) {
        this.snake = snake;
        this.coin = coin;
        this.gameView = gameView;
        this.game = game;
        this.stage = stage;
        this.obstacle = obstacle;
        this.coinGenerator = coinGenerator;
        this.soundManager = soundManager != null ? soundManager : new SoundManager(() -> {});

        this.snake.setGrowthRate(game.getGameMode().getGrowthRate());
        this.obstacle.loadLevelLayout(game.getCurrentLevel());

        if (this.snake.isDead()) {
            this.gameState = GameState.DEAD;
        } else if (this.game.gameWon()) {
            this.gameState = GameState.WON;
        } else {
            this.gameState = GameState.READY;
        }
        this.prePauseState = this.gameState;

        this.gameView.getResumeButton().setOnAction(e -> hidePauseMenu());
        this.gameView.getReturnMenuButton().setOnAction(e -> returnToMainMenu());

        animation.setCycleCount(Animation.INDEFINITE);
        animation.setRate(game.getSpeed());

        this.currentDirection = Direction.LEFT;
    }

    private final Timeline animation = new Timeline(new KeyFrame(Duration.seconds(1), event -> onTick()));

    /**
     * Advances the game simulation by one tick: processes any buffered turn from the FIFO input queue,
     * moves the snake, resolves coin consumption and level progression, and updates the view.
     */
    void onTick() {
        if (snake.isDead()) {
            gameState = GameState.DEAD;
            animation.stop();
            gameView.updateStateOverlays(gameState);
            return;
        }
        if (game.gameWon() || gameState != GameState.RUNNING) {
            if (game.gameWon()) {
                gameState = GameState.WON;
                gameView.updateStateOverlays(gameState);
            }
            animation.stop();
            return;
        }

        if (!keyPressed && !inputQueue.isEmpty()) {
            Direction queuedDirection = inputQueue.pollFirst();
            if (isValidTurnFrom(currentDirection, queuedDirection) && queuedDirection != currentDirection) {
                currentDirection = queuedDirection;
            }
        }

        snake.move(currentDirection);

        if (!snake.isDead() && snake.resolveCoinConsumption(coin)) {
            soundManager.playCoinSound();
            powerCoin();
            game.recordCoinEaten();
            if (game.isLevelCompleted()) {
                if (game.advanceLevel()) {
                    loadLevel(game.getCurrentLevel());
                    return;
                } else {
                    gameState = GameState.WON;
                    animation.stop();
                    gameView.drawGrid(coin, snake, obstacle);
                    gameView.updateStateOverlays(gameState);
                    gameView.updateScoreLabel();
                    return;
                }
            } else {
                newCoin();
            }
        }

        keyPressed = false;

        if (!snake.isDead() || snake.hitSelf()) {
            gameView.drawGrid(coin, snake, obstacle);
        }

        if (snake.isDead()) {
            gameState = GameState.DEAD;
            animation.stop();
        }

        gameView.updateStateOverlays(gameState);
        gameView.updateScoreLabel();
    }

    /**
     * Handles keyboard input events while the game window is focused, including pause menu toggling (ESC),
     * fullscreen toggling (F11), grid toggling (G), arrow-key steering with input queuing, and game reset (TAB).
     *
     * @param event the {@link KeyEvent} triggered by the player
     */
    public void handle(KeyEvent event) {
        KeyCode code = event.getCode();

        // Pause Menu toggle with ESC
        if (code.equals(KeyCode.ESCAPE)) {
            togglePauseMenu();
            event.consume();
            return;
        }

        // If game is paused, ignore other input
        if (gameView.isPauseMenuVisible()) {
            return;
        }

        // Fullscreen toggle with F11
        if (code.equals(KeyCode.F11)) {
            gameView.toggleFullScreen(stage, obstacle, snake, coin);
            event.consume();
            return;
        }

        // Grid toggle shortcut with G
        if (code.equals(KeyCode.G)) {
            GameSettings.getInstance().toggleGrid();
            gameView.updateGridButtonText();
            gameView.redrawGrid();
            event.consume();
            return;
        }

        // Arrow keys to start/resume movement from READY or LEVEL_CLEARED and steer the snake
        Direction dir = toDirection(code);
        if (dir != null) {
            if (!keyPressed && inputQueue.isEmpty()) {
                if (isValidTurnFrom(currentDirection, dir)) {
                    if (dir != currentDirection) {
                        currentDirection = dir;
                        keyPressed = true;
                    }
                    if ((gameState == GameState.READY || gameState == GameState.LEVEL_CLEARED)
                            && !snake.isDead() && !game.gameWon()) {
                        gameState = GameState.RUNNING;
                        animation.play();
                    }
                }
            } else if (inputQueue.size() < MAX_INPUT_QUEUE_SIZE) {
                Direction referenceDirection = inputQueue.isEmpty() ? currentDirection : inputQueue.peekLast();
                if (isValidTurnFrom(referenceDirection, dir) && dir != referenceDirection) {
                    inputQueue.addLast(dir);
                }
            }
        }

        // Reset the game
        if (code.equals(KeyCode.TAB)) {
            reset();
        }
    }

    /**
     * Returns the snake's active movement direction for the current tick.
     *
     * @return the current {@link Direction}
     */
    public Direction getCurrentDirection() {
        return currentDirection;
    }

    /**
     * Sets the snake's active movement direction if non-null.
     *
     * @param direction the new {@link Direction} to assign
     */
    public void setCurrentDirection(Direction direction) {
        if (direction != null) {
            this.currentDirection = direction;
        }
    }

    /**
     * Checks whether the game is currently in the active {@link GameState#RUNNING} state.
     *
     * @return {@code true} if the game state is {@link GameState#RUNNING}, {@code false} otherwise
     */
    public boolean isGameStarted() {
        return gameState == GameState.RUNNING;
    }

    /**
     * Returns the current lifecycle state of the game session.
     *
     * @return the current {@link GameState}
     */
    public GameState getGameState() {
        return gameState;
    }

    /**
     * Checks whether the in-game pause menu overlay is currently visible.
     *
     * @return {@code true} if the pause menu overlay is visible, {@code false} otherwise
     */
    public boolean isPauseMenuVisible() {
        return gameView.isPauseMenuVisible();
    }

    /**
     * Toggles the visibility of the in-game pause menu overlay.
     */
    public void togglePauseMenu() {
        if (gameView.isPauseMenuVisible()) {
            hidePauseMenu();
        } else {
            showPauseMenu();
        }
    }

    /**
     * Pauses the game loop, saves the pre-pause {@link GameState}, and displays the pause menu overlay.
     */
    public void showPauseMenu() {
        if (gameState != GameState.PAUSED) {
            prePauseState = gameState;
            gameState = GameState.PAUSED;
        }
        animation.stop();
        gameView.showPauseMenu(true);
    }

    /**
     * Checks whether the JavaFX {@link Timeline} game loop animation is currently running.
     *
     * @return {@code true} if the timeline status is {@link Animation.Status#RUNNING}, {@code false} otherwise
     */
    public boolean isAnimationRunning() {
        return animation.getStatus() == Animation.Status.RUNNING;
    }

    /**
     * Stops the JavaFX {@link Timeline} game loop animation.
     */
    public void stopAnimation() {
        animation.stop();
    }

    /**
     * Hides the pause menu overlay, restores the pre-pause {@link GameState},
     * and resumes the game loop animation if the restored state is {@link GameState#RUNNING}.
     */
    public void hidePauseMenu() {
        gameView.showPauseMenu(false);
        if (gameState == GameState.PAUSED) {
            gameState = prePauseState;
        }
        if (gameState == GameState.RUNNING && !snake.isDead() && !game.gameWon()) {
            animation.play();
        }
    }

    /**
     * Stops the game loop, closes the active game stage, and returns the user to the primary main menu stage.
     */
    public void returnToMainMenu() {
        animation.stop();
        if (stage != null) {
            stage.close();
        }
        if (Main.getViewManager() != null && Main.getViewManager().getPrimaryStage() != null) {
            Main.getViewManager().getPrimaryStage().show();
        }
    }

    /**
     * Rescales and redraws the game board when the game window is resized.
     *
     * @param width the new scene width in pixels
     * @param height the new scene height in pixels
     */
    public void handleResize(double width, double height) {
        gameView.fitToWindow(width, height, obstacle, snake, coin);
    }

    /**
     * Checks whether a pressed key is an allowed direction change from the current direction.
     *
     * @param key the key the player just used
     * @return true if the snake may turn in the direction, false otherwise.
     */
    boolean isValidTurn(KeyCode key) {
        return isValidTurnFrom(currentDirection, toDirection(key));
    }

    /**
     * Maps an arrow-key {@link KeyCode} to its corresponding {@link Direction}.
     *
     * @param code the keyboard key code to convert
     * @return the corresponding {@link Direction}, or {@code null} if {@code code} is not an arrow key
     */
    static Direction toDirection(KeyCode code) {
        if (code == null) {
            return null;
        }
        return switch (code) {
            case UP -> Direction.UP;
            case DOWN -> Direction.DOWN;
            case LEFT -> Direction.LEFT;
            case RIGHT -> Direction.RIGHT;
            default -> null;
        };
    }

    /**
     * Checks whether transitioning from {@code currentDir} to {@code candidateDir}
     * is a legal direction change (rejects null and 180-degree reversals).
     *
     * @param currentDir the direction the snake is currently facing or queued to face
     * @param candidateDir the new direction requested by the player
     * @return true if valid, false otherwise
     */
    boolean isValidTurnFrom(Direction currentDir, Direction candidateDir) {
        return candidateDir != null && !candidateDir.isOpposite(currentDir);
    }

    /**
     * Returns the number of directional turns currently buffered in the input queue.
     *
     * @return the number of queued direction inputs
     */
    public int getQueuedInputCount() {
        return inputQueue.size();
    }

    /**
     * Resets the game session back to Level 1, clearing scores, obstacles, input buffers,
     * and respawning the snake and initial coin in the {@link GameState#READY} state.
     */
    private void reset() {
        animation.jumpTo(Duration.ZERO);
        animation.stop();

        game.resetScore();
        obstacle.loadLevelLayout(1);
        snake = new Snake(game.getWidth(), game.getHeight(), game.isNoBorder(), obstacle, game.getGameMode().getGrowthRate());
        coin = coinGenerator.generateCoin(game.getWidth(), game.getHeight(), snake, obstacle, false);

        animation.setRate(game.getSpeed());
        currentDirection = Direction.LEFT;
        keyPressed = false;
        inputQueue.clear();
        gameState = GameState.READY;
        prePauseState = GameState.READY;

        gameView.showPauseMenu(false);
        gameView.updateStateOverlays(gameState);
        gameView.updateScoreLabel();

        gameView.drawGrid(coin, snake, obstacle);
    }

    /**
     * Transitions the board to the specified level, loading its obstacle layout,
     * recentering the snake while preserving its length, spawning a new coin,
     * and pausing movement in {@link GameState#LEVEL_CLEARED} until the next arrow-key press.
     *
     * @param level the level number to load
     */
    void loadLevel(int level) {
        animation.stop();
        gameState = GameState.LEVEL_CLEARED;
        prePauseState = GameState.LEVEL_CLEARED;
        currentDirection = Direction.LEFT;
        keyPressed = false;
        inputQueue.clear();
        obstacle.loadLevelLayout(level);
        snake.resetPosition(game.getWidth(), game.getHeight());
        newCoin();
        gameView.updateStateOverlays(gameState);
        gameView.updateScoreLabel();
        gameView.drawGrid(coin, snake, obstacle);
    }

    /**
     * Applies the consumed coin's polymorphic points and power-up effect to the game state.
     */
    private void powerCoin() {
        coin.applyEffect(game, snake, obstacle, animation::setRate);
    }

    /**
     * Spawns a new coin on an unoccupied tile using the {@link CoinGenerator}.
     */
    private void newCoin() {
        coin = coinGenerator.generateCoin(game.getWidth(), game.getHeight(), snake, obstacle, game.isPowerUp());
    }
}
