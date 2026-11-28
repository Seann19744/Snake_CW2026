package com.comp2042.model;

/**
 * High-value power-up coin variant that awards 15 points (triple the standard coin value) when consumed.
 */
public class GoldCoin extends Coin {

    /**
     * Constructs a {@code GoldCoin} at a random unoccupied grid cell.
     *
     * @param x the grid width in cells
     * @param y the grid height in cells
     * @param snake the active snake (to avoid spawning on its head or body)
     * @param obstacle the active obstacle layout (to avoid spawning on obstacles)
     */
    public GoldCoin(int x, int y, Snake snake, Obstacle obstacle) {
        super(x, y, snake, obstacle);
    }

    /**
     * Returns the bonus point value awarded by a gold coin.
     *
     * @return {@code 15} points
     */
    @Override
    public int getPoints() {
        return 15;
    }

    /**
     * Returns the classpath resource path for the gold coin sprite image.
     *
     * @return classpath path to {@code goldcoin.png}
     */
    @Override
    public String getSpritePath() {
        return "resources/views/res/goldcoin.png";
    }
}
