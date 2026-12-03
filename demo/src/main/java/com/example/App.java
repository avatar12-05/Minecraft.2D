package com.example;

import javafx.application.Application;
import javafx.stage.Stage;

/**
 * JavaFX entry point for Minecraft 2D.
 */
public final class App extends Application {
    @Override
    public void start(Stage primaryStage) {
        new GameApplication().show(primaryStage);
    }

    /**
     * Launches the JavaFX application.
     *
     * @param args JavaFX application arguments
     */
    public static void main(String[] args) {
        launch(args);
    }
}
