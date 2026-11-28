package com.comp2042.model;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * Singleton configuration model managing user-configurable game settings
 * such as grid display preferences and persistent high score across application restarts.
 */
public class GameSettings {

    private static final Path DEFAULT_HIGH_SCORE_FILE =
            Paths.get("highscore.txt");

    private static final GameSettings INSTANCE = new GameSettings();

    private boolean gridEnabled = true;
    private int highScore = 0;
    private Path highScoreFile = DEFAULT_HIGH_SCORE_FILE;
    private boolean persistenceEnabled = true;

    /**
     * Constructs the singleton {@code GameSettings} instance and loads any persisted high score from disk.
     */
    private GameSettings() {
        loadHighScore();
    }

    /**
     * Returns the global singleton {@code GameSettings} instance.
     *
     * @return the singleton {@code GameSettings} instance
     */
    public static GameSettings getInstance() {
        return INSTANCE;
    }

    /**
     * Returns whether the alternating checkerboard grid pattern is enabled on the arena canvas.
     *
     * @return {@code true} if the checkerboard grid is enabled, {@code false} otherwise
     */
    public boolean isGridEnabled() {
        return gridEnabled;
    }

    /**
     * Enables or disables the alternating checkerboard grid pattern.
     *
     * @param gridEnabled {@code true} to display the checkerboard grid, {@code false} for a solid arena floor
     */
    public void setGridEnabled(boolean gridEnabled) {
        this.gridEnabled = gridEnabled;
    }

    /**
     * Toggles the checkerboard grid pattern setting between enabled and disabled.
     */
    public void toggleGrid() {
        this.gridEnabled = !this.gridEnabled;
    }

    /**
     * Returns the highest score recorded across game sessions.
     *
     * @return the current best score
     */
    public int getHighScore() {
        return highScore;
    }

    /**
     * Updates the best score if the provided score exceeds the current record,
     * and persists the new record to disk when persistence is enabled.
     *
     * @param score the newly achieved score
     */
    public void updateHighScore(int score) {
        if (score > this.highScore) {
            this.highScore = score;
            if (persistenceEnabled) {
                saveHighScore();
            }
        }
    }

    /**
     * Configures the file path used to persist the high score, enables disk persistence,
     * and loads any existing record from that file.
     *
     * @param highScoreFile path to the high score file (if null, reverts to DEFAULT_HIGH_SCORE_FILE)
     */
    public void setHighScoreFile(Path highScoreFile) {
        this.highScoreFile = (highScoreFile != null) ? highScoreFile : DEFAULT_HIGH_SCORE_FILE;
        this.persistenceEnabled = (highScoreFile != null);
        loadHighScore();
    }

    /**
     * Loads the saved high score from disk if the file exists.
     */
    public void loadHighScore() {
        if (highScoreFile == null) {
            return;
        }
        try {
            if (Files.exists(highScoreFile)) {
                String content = Files.readString(highScoreFile, StandardCharsets.UTF_8).trim();
                if (!content.isEmpty()) {
                    this.highScore = Math.max(0, Integer.parseInt(content));
                }
            } else {
                this.highScore = 0;
            }
        } catch (IOException | NumberFormatException e) {
            System.err.println("Warning: Failed to read high score from " + highScoreFile + ": " + e.getMessage());
            this.highScore = 0;
        }
    }

    /**
     * Writes the current in-memory high score to the configured {@code highScoreFile}.
     */
    private void saveHighScore() {
        if (highScoreFile == null) {
            return;
        }
        try {
            Files.writeString(highScoreFile, Integer.toString(this.highScore), StandardCharsets.UTF_8);
        } catch (IOException e) {
            System.err.println("Warning: Failed to save high score to " + highScoreFile + ": " + e.getMessage());
        }
    }

    /**
     * Resets settings to their clean in-memory defaults and disables disk writes
     * so automated unit tests never overwrite the player's saved highscore.txt file.
     */
    public void resetDefaults() {
        this.gridEnabled = true;
        this.highScore = 0;
        this.highScoreFile = DEFAULT_HIGH_SCORE_FILE;
        this.persistenceEnabled = false;
    }
}
