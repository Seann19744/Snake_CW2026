package com.comp2042.model;

/**
 * Power-up coin variant that grants the standard 5 points and temporarily allows the snake
 * to wrap safely across arena borders until the next coin is collected.
 */
public class BlueCoin extends Coin {

    /**
     * Constructs a {@code BlueCoin} at a random unoccupied grid cell.
     *
     * @param x the grid width in cells
     * @param y the grid height in cells
     * @param snake the active snake (to avoid spawning on its head or body)
     * @param obstacle the active obstacle layout (to avoid spawning on obstacles)
     */
    public BlueCoin(int x, int y, Snake snake, Obstacle obstacle) {
        super(x, y, snake, obstacle);
    }

    /**
     * Returns the classpath resource path for the blue coin sprite image.
     *
     * @return classpath path to {@code bluecoin.png}
     */
    @Override
    public String getSpritePath() {
        return "resources/views/res/bluecoin.png";
    }

    /**
     * Applies the base coin effect and enables temporary border wrap-around on the snake.
     *
     * @param game the current {@link Game} instance
     * @param snake the {@link Snake} instance that consumed the coin
     * @param obstacle the {@link Obstacle} instance on the board
     * @param speedController callback interface to update the game loop speed rate
     */
    @Override
    public void applyEffect(Game game, Snake snake, Obstacle obstacle, SpeedController speedController) {
        super.applyEffect(game, snake, obstacle, speedController);
        snake.ignoreBorders(true);
    }
}
