package com.comp2042.model;

/**
 * Represents the lifecycle phases of a Snake game session.
 */
public enum GameState {
    /** Initial state at the start of Level 1 before the player presses an arrow key. */
    READY,
    /** Active gameplay state while the snake is moving and the game loop timeline is running. */
    RUNNING,
    /** Paused state while the in-game pause menu overlay is open. */
    PAUSED,
    /** Transitional state after advancing to a new level, waiting for an arrow key press to resume movement. */
    LEVEL_CLEARED,
    /** Terminal victory state reached when all levels are completed. */
    WON,
    /** Terminal game-over state reached when the snake collides with a wall, obstacle, or itself. */
    DEAD
}
