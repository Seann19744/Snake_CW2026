package com.comp2042.view;

import com.comp2042.Main;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.scene.input.KeyCombination;
import javafx.scene.layout.AnchorPane;
import javafx.stage.Stage;

import java.io.IOException;

/**
 * Manages the primary main menu {@link Stage} and the secondary gameplay {@link Stage},
 * including FXML loading, window icon configuration, and fullscreen keybinding setup.
 */
public class ViewManager {

    private Stage primaryStage = new Stage();
    private AnchorPane root;

    private Stage gameStage;

    private Image snakeLogo = new Image("resources/views/res/SnakeLogoWhite.png");

    /**
     * Constructs a new {@code ViewManager} with an initialized primary stage and application logo icon.
     */
    public ViewManager() {
    }

    /**
     * Loads {@code MainMenu.fxml}, configures the primary main menu stage, and displays it on screen.
     */
    public void initializeMainMenu() {
        try {
            FXMLLoader loader = new FXMLLoader();
            loader.setLocation(Main.class.getResource("/resources/views/MainMenu.fxml"));
            root = loader.load();
        } catch (IOException exception) {
            exception.printStackTrace();
        }

        Scene mainScene = new Scene(root);

        primaryStage.setScene(mainScene);
        primaryStage.setResizable(false);
        primaryStage.getIcons().add(snakeLogo);
        primaryStage.setTitle("Snake Game");
        primaryStage.show();
    }

    /**
     * Returns the primary {@link Stage} hosting the main menu scene.
     *
     * @return the primary main menu {@link Stage}
     */
    public Stage getPrimaryStage() {
        return primaryStage;
    }

    /**
     * Creates and configures a new secondary {@link Stage} for an active gameplay session,
     * disabling JavaFX's default ESC fullscreen exit key combination so ESC can toggle the pause menu.
     */
    public void initGameStage() {
        gameStage = new Stage();
        gameStage.setTitle("Snake Game");
        gameStage.getIcons().add(snakeLogo);
        gameStage.setResizable(true);
        gameStage.setFullScreenExitKeyCombination(KeyCombination.NO_MATCH);
        gameStage.setFullScreenExitHint("");
    }

    /**
     * Returns the secondary {@link Stage} hosting the active gameplay scene.
     *
     * @return the gameplay {@link Stage}
     */
    public Stage getGameStage() {
        return gameStage;
    }
}
