package com.example;

import javafx.application.Application;

/**
 * Launches the inventory demo application.
 */
public class Main {
    /**
     * Creates the application launcher.
     */
    public Main() {
    }

    /**
     * Starts the JavaFX application.
     *
     * @param args JavaFX application arguments
     */
    public static void main(String[] args) {
        Application.launch(GameApplication.class, args);
    }
}
