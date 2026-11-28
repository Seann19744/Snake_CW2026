package com.comp2042.model;

/**
 * Power-up coin variant that awards the standard 5 points and temporarily boosts
 * the game loop speed by {@link #getSpeedBonus()} until the next coin is collected.
 */
public class RainbowCoin extends Coin {

    /**
     * Constructs a {@code RainbowCoin} at a random unoccupied grid cell.
     *
     * @param x the grid width in cells
     * @param y the grid height in cells
     * @param snake the active snake (to avoid spawning on its head or body)
     * @param obstacle the active obstacle layout (to avoid spawning on obstacles)
     */
    public RainbowCoin(int x, int y, Snake snake, Obstacle obstacle) {
        super(x, y, snake, obstacle);
    }

    /**
     * Returns the additional animation speed rate bonus applied when this coin is consumed.
     *
     * @return speed bonus added to the base game speed ({@code 5.0})
     */
    public double getSpeedBonus() {
        return 5.0;
    }

    /**
     * Returns the classpath resource path for the rainbow coin sprite image.
     *
     * @return classpath path to {@code rainbowcoin.png}
     */
    @Override
    public String getSpritePath() {
        return "resources/views/res/rainbowcoin.png";
    }

    /**
     * Applies the base coin effect and increases the game loop speed via {@link SpeedController}.
     *
     * @param game the current {@link Game} instance
     * @param snake the {@link Snake} instance that consumed the coin
     * @param obstacle the {@link Obstacle} instance on the board
     * @param speedController callback interface to update the game loop speed rate
     */
    @Override
    public void applyEffect(Game game, Snake snake, Obstacle obstacle, SpeedController speedController) {
        super.applyEffect(game, snake, obstacle, speedController);
        if (speedController != null) {
            speedController.setSpeedRate(game.getSpeed() + getSpeedBonus());
        }
    }
}
