package com.comp2042;

import com.comp2042.view.ViewManager;
import javafx.application.Application;
import javafx.stage.Stage;

/**
 * Main JavaFX {@link Application} class for the Snake game.
 * Initializes the primary {@link ViewManager} and displays the main menu stage on startup.
 */
public class Main extends Application {

    private static ViewManager viewManager;

    /**
     * Constructs the JavaFX application instance.
     */
    public Main() {
    }

    /**
     * Initializes the {@link ViewManager} and renders the main menu when the JavaFX runtime starts.
     *
     * @param primaryStage the primary stage provided by the JavaFX runtime
     */
    @Override
    public void start(Stage primaryStage) {
        viewManager = new ViewManager();
        viewManager.initializeMainMenu();
    }

    /**
     * Launches the JavaFX application.
     *
     * @param args command-line arguments passed to the application
     */
    public static void main(String[] args) {
        launch(args);
    }

    /**
     * Returns the active {@link ViewManager} managing the application's stages.
     *
     * @return the shared {@link ViewManager} instance
     */
    public static ViewManager getViewManager() {
        return viewManager;
    }
}
