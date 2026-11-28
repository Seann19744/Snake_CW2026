package com.comp2042.view;

import com.comp2042.model.*;
import javafx.geometry.Rectangle2D;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.stage.Screen;
import javafx.stage.Stage;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * View component responsible for rendering the playable Snake arena on a JavaFX {@link Canvas},
 * managing HUD status labels (score, level progress, game over, victory), delegating pause overlay
 * interactions to {@link PauseMenuView}, and dynamically scaling the board on window resize or fullscreen toggle.
 */
public class GameView {

    private static final Color ARENA_COLOR = Color.web("#feffe4");
    private static final Color CHECKERBOARD_ALT_COLOR = Color.web("#f1efd2");
    private static final Color BORDER_COLOR = Color.web("#b0ab88");
    private static final Color OBSTACLE_COLOR = Color.BLACK;

    private static final String FONT_FAMILY = "SF Pixelate";
    private static final double MIN_SCORE_FONT_SIZE = 16.0;
    private static final double SCORE_FONT_SCALE_FACTOR = 11.0;
    private static final double MIN_OVERLAY_FONT_SIZE = 26.0;
    private static final double OVERLAY_FONT_SCALE_FACTOR = 18.0;

    private static final double WINDOW_MARGIN_WIDTH = 100.0;
    private static final double WINDOW_MARGIN_HEIGHT = 120.0;
    private static final double DEFAULT_WINDOW_WIDTH = 800.0;
    private static final double DEFAULT_WINDOW_HEIGHT = 600.0;

    private static final double BORDER_LINE_WIDTH = 2.0;
    private static final double COIN_PADDING = 2.0;

    private final Image headImage = new Image("resources/views/res/snakehead.png");
    private final Image bodyImage = new Image("resources/views/res/snakebody.png");
    private final Image turnImage = new Image("resources/views/res/snaketurnleft.png");
    private final Image tailImage = new Image("resources/views/res/snaketail.png");

    private final Map<String, Image> coinImages = new HashMap<>();

    private Canvas gridCanvas;
    private GraphicsContext gc;

    private Label gameOverLabel = new Label("GAME OVER");
    private Label gameWonLabel = new Label("YOU WON!");
    private Label scoreLabel = new Label();

    private final PauseMenuView pauseMenuView;
    private final StackPane pauseOverlay;

    private Coin currentCoin;
    private Snake currentSnake;
    private Obstacle currentObstacle;

    private final Game game;
    private double initX;
    private double initY;
    private double fullScale = 1;

    /**
     * Constructs a {@code GameView} bound to the specified {@link Game} model and initializes its {@link PauseMenuView}.
     *
     * @param game the domain model providing grid dimensions, level progress, and score data
     */
    public GameView(Game game) {
        this.game = game;
        this.pauseMenuView = new PauseMenuView(this::redrawGrid);
        this.pauseOverlay = pauseMenuView.getOverlay();
    }

    /**
     * Initializes the arena {@link Canvas}, HUD overlay labels, and initial board rendering for a new game scene.
     *
     * @param scene the JavaFX {@link Scene} hosting the game view (may be {@code null} in headless unit tests)
     * @param snake the active {@link Snake} to render
     * @param coin the active {@link Coin} to render
     * @param obstacle the active {@link Obstacle} layout to render
     */
    public void makeScene(Scene scene, Snake snake, Coin coin, Obstacle obstacle) {
        initX = game.getWidth() * game.getMultiplier();
        initY = game.getHeight() * game.getMultiplier();
        gridCanvas = new Canvas(initX, initY);
        gc = gridCanvas.getGraphicsContext2D();

        gameOverLabel = new Label("GAME OVER");
        gameOverLabel.setId("gameOverLabel");
        String css = "resources/views/styling.css";
        gameOverLabel.getStylesheets().add(css);
        gameOverLabel.setVisible(false);

        gameWonLabel = new Label("YOU WON!");
        gameWonLabel.setId("gameWonLabel");
        gameWonLabel.getStylesheets().add(css);
        gameWonLabel.setVisible(false);

        scoreLabel = new Label();
        scoreLabel.setId("scoreLabel");
        scoreLabel.getStylesheets().add(css);
        scoreLabel.setFont(new Font(FONT_FAMILY, MIN_SCORE_FONT_SIZE));
        updateScoreLabel();
        scoreLabel.setVisible(true);

        if (scene != null) {
            fitToWindow(scene.getWidth(), scene.getHeight(), obstacle, snake, coin);
        } else {
            drawGrid(coin, snake, obstacle);
        }
    }

    /**
     * Computes the uniform scale factor that fits the arena canvas within the given window dimensions,
     * resizes the canvas and HUD label fonts accordingly, and redraws the board.
     *
     * @param windowWidth available window width in pixels
     * @param windowHeight available window height in pixels
     * @param obstacle the active {@link Obstacle} layout to render
     * @param snake the active {@link Snake} to render
     * @param coin the active {@link Coin} to render
     */
    public void fitToWindow(double windowWidth, double windowHeight, Obstacle obstacle, Snake snake, Coin coin) {
        if (windowWidth <= 0 || windowHeight <= 0) return;

        double availableW = Math.max(initX, windowWidth - WINDOW_MARGIN_WIDTH);
        double availableH = Math.max(initY, windowHeight - WINDOW_MARGIN_HEIGHT);

        fullScale = Math.max(1.0, Math.min(availableW / initX, availableH / initY));

        if (gridCanvas != null) {
            gridCanvas.setWidth(initX * fullScale);
            gridCanvas.setHeight(initY * fullScale);
        }

        if (scoreLabel != null) {
            scoreLabel.setFont(new Font(FONT_FAMILY, Math.max(MIN_SCORE_FONT_SIZE, SCORE_FONT_SCALE_FACTOR * fullScale)));
        }
        if (gameOverLabel != null) {
            gameOverLabel.setFont(new Font(FONT_FAMILY, Math.max(MIN_OVERLAY_FONT_SIZE, OVERLAY_FONT_SCALE_FACTOR * fullScale)));
        }
        if (gameWonLabel != null) {
            gameWonLabel.setFont(new Font(FONT_FAMILY, Math.max(MIN_OVERLAY_FONT_SIZE, OVERLAY_FONT_SCALE_FACTOR * fullScale)));
        }

        if (gc != null && snake != null && coin != null) {
            drawGrid(coin, snake, obstacle);
        }
    }

    /**
     * Applies or exits fullscreen mode on the target stage and rescales the board to match the screen bounds.
     *
     * @param fullScreen {@code true} to enter fullscreen mode, {@code false} for windowed bounds
     * @param primaryStage the {@link Stage} whose fullscreen state is updated
     * @param obstacle the active {@link Obstacle} layout to render
     * @param snake the active {@link Snake} to render
     * @param coin the active {@link Coin} to render
     */
    public void scaleToFullscreen(boolean fullScreen, Stage primaryStage, Obstacle obstacle, Snake snake, Coin coin) {
        if (primaryStage != null) {
            primaryStage.setFullScreen(fullScreen);
        }
        double width = DEFAULT_WINDOW_WIDTH;
        double height = DEFAULT_WINDOW_HEIGHT;
        try {
            Screen screen = Screen.getPrimary();
            if (screen != null) {
                Rectangle2D bounds = fullScreen ? screen.getBounds() : screen.getVisualBounds();
                width = bounds.getWidth();
                height = bounds.getHeight();
            }
        } catch (Exception ignored) {}
        fitToWindow(width, height, obstacle, snake, coin);
    }

    /**
     * Toggles the fullscreen state of the specified stage and rescales the game canvas to fit.
     *
     * @param stage the {@link Stage} to toggle between fullscreen and windowed mode
     * @param obstacle the active {@link Obstacle} layout to render
     * @param snake the active {@link Snake} to render
     * @param coin the active {@link Coin} to render
     */
    public void toggleFullScreen(Stage stage, Obstacle obstacle, Snake snake, Coin coin) {
        if (stage != null) {
            boolean nextState = !stage.isFullScreen();
            stage.setFullScreen(nextState);
            scaleToFullscreen(nextState, stage, obstacle, snake, coin);
        }
    }

    /**
     * Checks whether the in-game pause menu overlay is currently visible.
     *
     * @return {@code true} if the pause menu overlay is visible, {@code false} otherwise
     */
    public boolean isPauseMenuVisible() {
        return pauseMenuView.isVisible();
    }

    /**
     * Shows or hides the in-game pause menu overlay.
     *
     * @param show {@code true} to show the pause overlay, {@code false} to hide it
     */
    public void showPauseMenu(boolean show) {
        pauseMenuView.show(show);
    }

    /**
     * Checks whether the How to Play help sub-panel inside the pause menu is currently visible.
     *
     * @return {@code true} if the pause help sub-panel is visible, {@code false} otherwise
     */
    public boolean isPauseHelpVisible() {
        return pauseMenuView.isHelpVisible();
    }

    /**
     * Returns the '?' help button in the pause menu overlay.
     *
     * @return the pause menu help {@link Button}
     */
    public Button getPauseHelpButton() {
        return pauseMenuView.getPauseHelpButton();
    }

    /**
     * Returns the Back button inside the pause menu's How to Play sub-panel.
     *
     * @return the help sub-panel back {@link Button}
     */
    public Button getHelpBackButton() {
        return pauseMenuView.getHelpBackButton();
    }

    /**
     * Refreshes the grid toggle button label inside the pause menu settings sub-panel.
     */
    public void updateGridButtonText() {
        pauseMenuView.updateGridButtonText();
    }

    /**
     * Redraws the arena canvas using the most recently rendered coin, snake, and obstacle references.
     */
    public void redrawGrid() {
        if (gc != null && currentCoin != null && currentSnake != null) {
            drawGrid(currentCoin, currentSnake, currentObstacle);
        }
    }

    /**
     * Returns the JavaFX {@link Canvas} on which the game arena is rendered.
     *
     * @return the arena grid {@link Canvas}
     */
    public Canvas getGridCanvas() {
        return gridCanvas;
    }

    /**
     * Returns the 2D {@link GraphicsContext} associated with the arena canvas.
     *
     * @return the canvas {@link GraphicsContext}
     */
    public GraphicsContext getGc() {
        return gc;
    }

    /**
     * Returns the "GAME OVER" overlay label.
     *
     * @return the game-over {@link Label}
     */
    public Label getGameOverLabel() {
        return gameOverLabel;
    }

    /**
     * Returns the "YOU WON!" victory overlay label.
     *
     * @return the game-won {@link Label}
     */
    public Label getGameWonLabel() {
        return gameWonLabel;
    }

    /**
     * Returns the HUD score and level status label displayed below the arena.
     *
     * @return the score {@link Label}
     */
    public Label getScoreLabel() {
        return scoreLabel;
    }

    /**
     * Returns the root {@link StackPane} of the in-game pause menu overlay.
     *
     * @return the pause overlay {@link StackPane}
     */
    public StackPane getPauseOverlay() {
        return pauseOverlay;
    }

    /**
     * Returns the Resume button inside the pause menu overlay.
     *
     * @return the resume {@link Button}
     */
    public Button getResumeButton() {
        return pauseMenuView.getResumeButton();
    }

    /**
     * Returns the Main Menu button inside the pause menu overlay.
     *
     * @return the return-to-main-menu {@link Button}
     */
    public Button getReturnMenuButton() {
        return pauseMenuView.getReturnMenuButton();
    }

    /**
     * Resolves and caches the sprite {@link Image} for the given {@link Coin} using its polymorphic {@link Coin#getSpritePath()}.
     *
     * @param coin the coin whose sprite image should be retrieved
     * @return the cached {@link Image} for the coin's sprite path
     */
    private Image getCoinImage(Coin coin) {
        return coinImages.computeIfAbsent(coin.getSpritePath(), Image::new);
    }

    /**
     * Renders the complete game arena onto the canvas, including the background fill, optional checkerboard grid,
     * border frame, active coin sprite, snake tail/body/corner/head sprites, and obstacle blocks.
     *
     * @param coin the active {@link Coin} to draw
     * @param snake the active {@link Snake} to draw
     * @param obstacle the active {@link Obstacle} layout to draw (may be {@code null})
     */
    public void drawGrid(Coin coin, Snake snake, Obstacle obstacle) {
        if (gc == null || coin == null || snake == null) return;
        this.currentCoin = coin;
        this.currentSnake = snake;
        this.currentObstacle = obstacle;

        gc.clearRect(0, 0, gridCanvas.getWidth(), gridCanvas.getHeight());
        gc.setFill(ARENA_COLOR);
        gc.fillRect(0, 0, gridCanvas.getWidth(), gridCanvas.getHeight());

        // Checkerboard pattern (alternating tiles when grid is enabled)
        if (GameSettings.getInstance().isGridEnabled()) {
            double tileSize = game.getMultiplier() * fullScale;
            gc.setFill(CHECKERBOARD_ALT_COLOR);
            for (int x = 0; x < game.getWidth(); x++) {
                for (int y = 0; y < game.getHeight(); y++) {
                    if ((x + y) % 2 == 1) {
                        gc.fillRect(x * tileSize, y * tileSize, tileSize, tileSize);
                    }
                }
            }
        }

        // Boundary outline separating the playable grid from the white non-playable window area
        gc.setStroke(BORDER_COLOR);
        gc.setLineWidth(BORDER_LINE_WIDTH * fullScale);
        gc.strokeRect(0, 0, gridCanvas.getWidth(), gridCanvas.getHeight());

        double tileSize = game.getMultiplier() * fullScale;
        double coinPadding = COIN_PADDING * fullScale;
        double coinSize = tileSize - (2 * coinPadding);
        gc.drawImage(getCoinImage(coin),
                (coin.getPos().x() * tileSize) + coinPadding,
                (coin.getPos().y() * tileSize) + coinPadding,
                coinSize, coinSize);

        List<Cell> body = snake.getBody();
        for (int bodyIndex = 0; bodyIndex < body.size(); bodyIndex++) {
            drawBody(snake, body, bodyIndex);
        }

        drawHead(snake);

        if (obstacle != null) {
            gc.setFill(OBSTACLE_COLOR);
            for (Cell cell : obstacle.getObstacles()) {
                gc.fillRect(cell.x() * tileSize, cell.y() * tileSize, tileSize, tileSize);
            }
        }
    }

    /**
     * Rotates and draws a sprite image centered within its target grid cell directly on the canvas
     * without allocating offscreen ImageView snapshots.
     *
     * @param image the sprite {@link Image} to draw
     * @param angle rotation angle in degrees around the tile's center
     * @param x top-left pixel x-coordinate of the target grid cell
     * @param y top-left pixel y-coordinate of the target grid cell
     * @param size width and height of the target grid cell in pixels
     */
    private void drawRotatedImage(Image image, double angle, double x, double y, double size) {
        gc.save();
        gc.translate(x + size / 2.0, y + size / 2.0);
        gc.rotate(angle);
        gc.drawImage(image, -size / 2.0, -size / 2.0, size, size);
        gc.restore();
    }

    /**
     * Draws the snake's head on the canvas, rotated to face its current direction.
     * @param snake the snake whose head is drawn
     */
    private void drawHead(Snake snake) {
        double tileSize = game.getMultiplier() * fullScale;
        drawRotatedImage(headImage, snake.getSnakeDir(),
                snake.getHead().x() * tileSize, snake.getHead().y() * tileSize, tileSize);
    }

    /**
     * Draws the segment of the snake's body, choosing the right picture
     * (tail, corner or straight piece) and rotation for it.
     * @param snake the snake being drawn
     * @param body the unmodifiable list of body cells for the current frame
     * @param index the segment's position in the body list, where 0 is the tail
     */
    private void drawBody(Snake snake, List<Cell> body, int index) {
        Cell point = body.get(index);
        // Skip drawing duplicate segments that are still stacked on the same spawn/tail cell
        if (index > 0 && point.equals(body.get(index - 1))) {
            return;
        }

        Image segmentImage;
        int angle;
        if (index == 0) {
            segmentImage = tailImage;
            angle = snake.getTailDir();
        } else {
            Direction incoming = snake.getSegmentDirection(index - 1);
            Direction outgoing = snake.getSegmentDirection(index);
            if (incoming != outgoing) {
                segmentImage = turnImage;
                angle = Direction.getCornerRotation(incoming, outgoing);
            } else {
                segmentImage = bodyImage;
                angle = outgoing.getBodyAngle();
            }
        }

        double tileSize = game.getMultiplier() * fullScale;
        drawRotatedImage(segmentImage, angle, point.x() * tileSize, point.y() * tileSize, tileSize);
    }

    /**
     * Updates the visibility of the victory and game-over overlays from the authoritative {@link GameState}.
     *
     * @param state the current lifecycle phase of the game
     */
    public void updateStateOverlays(GameState state) {
        gameOverLabel.setVisible(state == GameState.DEAD);
        gameWonLabel.setVisible(state == GameState.WON);
    }

    /**
     * Updates the HUD score label text with the current game mode, level progress, level coin quota, and total score.
     */
    public void updateScoreLabel() {
        scoreLabel.setText(String.format("[%s] Level %d/%d | Coins: %d/%d | Score: %d",
                game.getGameMode().getDisplayName(),
                game.getCurrentLevel(),
                Game.MAX_LEVEL,
                game.getLevelCoinsEaten(),
                game.getCoinsRequiredForCurrentLevel(),
                game.getScorePoints()));
    }
}
