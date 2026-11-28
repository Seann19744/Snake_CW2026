package com.comp2042.model;

/**
 * Core domain model tracking the state of an active game session, including board dimensions,
 * tile size multiplier, score points, selected {@link GameMode}, current level progression,
 * and coins collected toward the current level's quota.
 */
public class Game {
    /** Total number of playable levels required to win a game session. */
    public static final int MAX_LEVEL = 3;

    private final int width;
    private final int height;
    private final double multiplier;
    private int scorePoints;
    private final double speed;
    private final boolean powerUp;
    private final boolean noBorder;

    private final GameMode gameMode;
    private int currentLevel = 1;
    private int levelCoinsEaten = 0;

    /**
     * Constructs a new {@code Game} session with the specified grid dimensions, power-up setting, and {@link GameMode}.
     *
     * @param x the board width in grid cells
     * @param y the board height in grid cells
     * @param powerUp {@code true} if special power-up coin variants may spawn, {@code false} for standard coins only
     * @param gameMode the selected {@link GameMode} governing speed, borders, and coin quotas
     */
    public Game(int x, int y, boolean powerUp, GameMode gameMode) {
        this.gameMode = gameMode;
        this.speed = gameMode.getSpeed();
        this.noBorder = gameMode.isNoBorder();
        this.powerUp = powerUp;
        this.width = x;
        this.height = y;
        if (height > 50) {
            this.multiplier = 10;
        } else {
            this.multiplier = 20;
        }
    }

    /**
     * Returns whether the player has won the entire game (completed the final level).
     *
     * @return {@code true} if the player is on {@link #MAX_LEVEL} and has met its coin requirement
     */
    public boolean gameWon() {
        return currentLevel == MAX_LEVEL && isLevelCompleted();
    }

    /**
     * Checks if the required coin quota for the current level has been reached.
     *
     * @return {@code true} if {@code levelCoinsEaten} is at least the required quota for {@code currentLevel}
     */
    public boolean isLevelCompleted() {
        return levelCoinsEaten >= gameMode.getCoinsRequired(currentLevel);
    }

    /**
     * Advances to the next level if not already at MAX_LEVEL.
     *
     * @return true if successfully advanced to a new level, false if already at MAX_LEVEL
     */
    public boolean advanceLevel() {
        if (currentLevel < MAX_LEVEL) {
            currentLevel++;
            levelCoinsEaten = 0;
            return true;
        }
        return false;
    }

    /**
     * Increments the current level coin counter when a coin is collected.
     */
    public void recordCoinEaten() {
        levelCoinsEaten++;
    }

    /**
     * Returns the board width in grid cells.
     *
     * @return grid width in cells
     */
    public int getWidth() {
        return width;
    }

    /**
     * Returns the board height in grid cells.
     *
     * @return grid height in cells
     */
    public int getHeight() {
        return height;
    }

    /**
     * Resets the current score to zero and returns progression to Level 1 with zero coins eaten.
     */
    public void resetScore() {
        scorePoints = 0;
        currentLevel = 1;
        levelCoinsEaten = 0;
    }

    /**
     * Returns the base pixel size of a single grid cell before window scaling.
     *
     * @return base pixel multiplier per cell
     */
    public double getMultiplier() {
        return multiplier;
    }

    /**
     * Adds the specified number of points to the player's score and updates the persistent high score in {@link GameSettings}.
     *
     * @param n number of points to add
     */
    public void addPoints(int n) {
        scorePoints += n;
        GameSettings.getInstance().updateHighScore(scorePoints);
    }

    /**
     * Returns the player's current total score in this game session.
     *
     * @return current score points
     */
    public int getScorePoints() {
        return scorePoints;
    }

    /**
     * Returns whether special power-up coin variants are enabled for this game session.
     *
     * @return {@code true} if power-up coins are enabled, {@code false} otherwise
     */
    public boolean isPowerUp() {
        return powerUp;
    }

    /**
     * Returns the base game loop speed rate configured by the active {@link GameMode}.
     *
     * @return base animation speed rate
     */
    public double getSpeed() {
        return speed;
    }

    /**
     * Returns whether the arena borders wrap around by default in the active {@link GameMode}.
     *
     * @return {@code true} if borders wrap around without killing the snake, {@code false} if walls are solid
     */
    public boolean isNoBorder() {
        return noBorder;
    }

    /**
     * Returns the active {@link GameMode} for this session.
     *
     * @return the current {@link GameMode}
     */
    public GameMode getGameMode() {
        return gameMode;
    }

    /**
     * Returns the current level number (1 to {@link #MAX_LEVEL}).
     *
     * @return current level number
     */
    public int getCurrentLevel() {
        return currentLevel;
    }

    /**
     * Returns the number of coins collected so far in the current level.
     *
     * @return coins eaten in the active level
     */
    public int getLevelCoinsEaten() {
        return levelCoinsEaten;
    }

    /**
     * Returns the total number of coins required to clear the current level in the active {@link GameMode}.
     *
     * @return coin quota for the current level
     */
    public int getCoinsRequiredForCurrentLevel() {
        return gameMode.getCoinsRequired(currentLevel);
    }
}
