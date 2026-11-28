package com.comp2042.model;

/**
 * Defines the playable game modes of the game.
 * Each mode encapsulates speed, boundary behavior (fatal vs wrapping),
 * coins required to clear each level, and snake body growth rate per coin eaten.
 */
public enum GameMode {
    /** Standard speed with wrap-around screen edges, +1 growth per coin, and 6/8/10 coins per level. */
    QUICK("Quick Mode", 8.5, true, 6, 8, 10, 1,
            "Travel at standard speed and pass safely through screen edges. Every coin adds 1 body segment (6, 8, and 10 coins per level)."),
    /** Standard speed with fatal arena walls, +1 growth per coin, and 8/10/12 coins per level. */
    CLASSIC("Classic Mode", 8.5, false, 8, 10, 12, 1,
            "Travel at standard speed within solid, deadly walls. Every coin adds 1 body segment (8, 10, and 12 coins per level)."),
    /** High speed with fatal arena walls, +2 growth per coin, and 10/12/14 coins per level. */
    HARDCORE("Hardcore Mode", 13.0, false, 10, 12, 14, 2,
            "Race at high speed within solid, deadly walls. Every coin adds 2 body segments (10, 12, and 14 coins per level).");

    private final String displayName;
    private final double speed;
    private final boolean noBorder;
    private final int level1Coins;
    private final int level2Coins;
    private final int level3Coins;
    private final int growthRate;
    private final String description;

    /**
     * Constructs a {@code GameMode} constant with its gameplay rules and UI description.
     *
     * @param displayName user-facing mode title
     * @param speed base game loop speed rate
     * @param noBorder {@code true} if screen borders wrap around, {@code false} if borders are fatal
     * @param level1Coins coins required to clear Level 1
     * @param level2Coins coins required to clear Level 2
     * @param level3Coins coins required to clear Level 3
     * @param growthRate number of body segments added per coin eaten
     * @param description user-facing summary of the mode's rules
     */
    GameMode(String displayName, double speed, boolean noBorder,
             int level1Coins, int level2Coins, int level3Coins, int growthRate, String description) {
        this.displayName = displayName;
        this.speed = speed;
        this.noBorder = noBorder;
        this.level1Coins = level1Coins;
        this.level2Coins = level2Coins;
        this.level3Coins = level3Coins;
        this.growthRate = growthRate;
        this.description = description;
    }

    /**
     * Returns the user-facing display name of this game mode.
     *
     * @return display name string
     */
    public String getDisplayName() {
        return displayName;
    }

    /**
     * Returns the user-facing description of this game mode's rules.
     *
     * @return mode description string
     */
    public String getDescription() {
        return description;
    }

    /**
     * Returns the base game loop speed rate for this mode.
     *
     * @return base speed rate
     */
    public double getSpeed() {
        return speed;
    }

    /**
     * Returns whether screen edges wrap around without killing the snake in this mode.
     *
     * @return {@code true} if borderless wrap-around is active by default, {@code false} if borders are fatal
     */
    public boolean isNoBorder() {
        return noBorder;
    }

    /**
     * Returns the number of coins required to complete the specified level.
     *
     * @param level the level number (1, 2, or 3)
     * @return number of coins required to complete the level
     */
    public int getCoinsRequired(int level) {
        return switch (level) {
            case 1 -> level1Coins;
            case 2 -> level2Coins;
            case 3 -> level3Coins;
            default -> level3Coins;
        };
    }

    /**
     * Returns how many segments the snake grows by when eating a coin in this mode.
     *
     * @return growth rate in segments
     */
    public int getGrowthRate() {
        return growthRate;
    }

    /**
     * Returns the user-facing display name of this game mode.
     *
     * @return display name string
     */
    @Override
    public String toString() {
        return displayName;
    }
}
