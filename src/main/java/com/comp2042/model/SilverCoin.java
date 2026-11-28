package com.comp2042.model;

import java.util.Random;

/**
 * Hazard power-up coin variant that awards the standard 5 points and dynamically spawns
 * a random batch of new obstacle blocks on unoccupied tiles outside the snake head's safety radius.
 */
public class SilverCoin extends Coin {

    /**
     * Constructs a {@code SilverCoin} at a random unoccupied grid cell.
     *
     * @param x the grid width in cells
     * @param y the grid height in cells
     * @param snake the active snake (to avoid spawning on its head or body)
     * @param obstacle the active obstacle layout (to avoid spawning on obstacles)
     */
    public SilverCoin(int x, int y, Snake snake, Obstacle obstacle) {
        super(x, y, snake, obstacle);
    }

    /**
     * Returns the classpath resource path for the silver coin sprite image.
     *
     * @return classpath path to {@code silvercoin.png}
     */
    @Override
    public String getSpritePath() {
        return "resources/views/res/silvercoin.png";
    }

    /**
     * Applies the base coin effect and spawns a random number of new obstacle blocks on the board.
     *
     * @param game the current {@link Game} instance
     * @param snake the {@link Snake} instance that consumed the coin
     * @param obstacle the {@link Obstacle} manager where new obstacles are added
     * @param speedController callback interface to update the game loop speed rate
     */
    @Override
    public void applyEffect(Game game, Snake snake, Obstacle obstacle, SpeedController speedController) {
        super.applyEffect(game, snake, obstacle, speedController);
        Random rnd = new Random();
        obstacle.newObstacles(snake, this, rnd.nextInt(game.getWidth() * game.getHeight() / 20) + 3);
    }
}
