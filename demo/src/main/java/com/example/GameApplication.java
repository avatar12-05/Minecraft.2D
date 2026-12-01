package com.example;

import java.io.IOException;
import java.nio.file.Path;
import java.util.Optional;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.Background;
import javafx.scene.layout.BackgroundFill;
import javafx.scene.layout.CornerRadii;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;

/**
 * Shows the home menu and the inventory-based game screen.
 */
public final class GameApplication extends Application {
    private static final int WORLD_WIDTH = 10;
    private static final int WORLD_HEIGHT = 8;
    private static final Path SAVE_PATH = Path.of(
            System.getProperty("user.home"), ".minecraft2d", "saved-world.properties");
    private static final String[] STARTING_BLOCKS = {
        "Dirt", "Stone", "Grass", "Sand", "Wood", "Coal", "Iron", "Gold", "Diamond"
    };

    private final WorldSaveStore saveStore = new WorldSaveStore(SAVE_PATH);
    private Stage stage;
    private World world;
    private Player player;
    private int nextPlacementX;

    /**
     * Creates the application.
     */
    public GameApplication() {
    }

    @Override
    public void start(Stage stage) {
        this.stage = stage;
        stage.setTitle("Minecraft 2D");
        stage.setOnCloseRequest(event -> saveBeforeClose(event));
        showHomeScreen();
        stage.show();
    }

    private void showHomeScreen() {
        world = null;
        player = null;
        nextPlacementX = 0;

        Label title = new Label("MINECRAFT 2D");
        title.setTextFill(Color.WHITESMOKE);
        title.setFont(Font.font("System", FontWeight.EXTRA_BOLD, 38));

        Label subtitle = new Label("WORLD SELECT");
        subtitle.setTextFill(Color.LIGHTGRAY);
        subtitle.setFont(Font.font("System", FontWeight.BOLD, 14));

        Button newWorldButton = menuButton("New World");
        newWorldButton.setOnAction(event -> startNewWorld());

        Button savedWorldButton = menuButton("Saved World");
        savedWorldButton.setDisable(!saveStore.hasSavedWorld());
        savedWorldButton.setOnAction(event -> loadSavedWorld());

        Button quitButton = menuButton("Quit Game");
        quitButton.setOnAction(event -> stage.close());

        VBox menu = new VBox(12, title, subtitle, newWorldButton, savedWorldButton, quitButton);
        menu.setAlignment(Pos.CENTER);
        menu.setPadding(new Insets(30));

        StackPane root = new StackPane(menu);
        root.setBackground(new Background(new BackgroundFill(
                Color.web("#252d45"), CornerRadii.EMPTY, Insets.EMPTY)));

        stage.setScene(new Scene(root, 640, 440));
    }

    private Button menuButton(String text) {
        Button button = new Button(text);
        button.setMaxWidth(330);
        button.setPrefHeight(44);
        button.setStyle(
                "-fx-background-color: #9b9b9b;"
                + "-fx-text-fill: white;"
                + "-fx-font-size: 16px;"
                + "-fx-font-weight: bold;"
                + "-fx-background-radius: 2;"
                + "-fx-border-color: #dedede #545454 #545454 #dedede;"
                + "-fx-border-width: 2;");
        return button;
    }

    private void startNewWorld() {
        world = new World("Overworld", WORLD_WIDTH, WORLD_HEIGHT);
        world.generateWorld();
        player = new Player("Steve", 1, WORLD_HEIGHT - 3, 1.0, world);
        for (String blockType : STARTING_BLOCKS) {
            player.collectBlock(new Block(0, 0, blockType, 1, true));
        }
        showGameScreen();
    }

    private void loadSavedWorld() {
        try {
            Optional<WorldSaveStore.SavedGame> savedGame = saveStore.load();
            if (savedGame.isEmpty()) {
                showError("No saved world is available.", new IOException("Create a world first."));
                showHomeScreen();
                return;
            }
            world = savedGame.get().world();
            player = savedGame.get().player();
            showGameScreen();
        } catch (IOException exception) {
            showError("The saved world could not be loaded.", exception);
        }
    }

    private void showGameScreen() {
        resetNextPlacementPosition();
        Label inventoryDisplay = new Label();
        inventoryDisplay.setWrapText(true);
        Label selectedDisplay = new Label();
        Label statusDisplay = new Label(world.getWorldName() + " loaded.");

        Runnable refreshInventory = () -> {
            StringBuilder rows = new StringBuilder("Inventory:");
            for (int slot = 1; slot <= Player.INVENTORY_SLOT_COUNT; slot++) {
                String marker = slot == player.getSelectedInventorySlot() ? ">" : " ";
                String blockType = player.getInventoryBlockType(slot).orElse("Empty");
                int count = player.getInventoryBlockCount(slot);
                rows.append('\n').append(marker).append(' ').append(slot).append(": ")
                        .append(blockType);
                if (count > 0) {
                    rows.append(" x").append(count);
                }
            }
            inventoryDisplay.setText(rows.toString());

            int selectedSlot = player.getSelectedInventorySlot();
            String selectedType = player.getInventoryBlockType(selectedSlot).orElse("Empty");
            selectedDisplay.setText("Selected slot " + selectedSlot + ": " + selectedType);
        };
        refreshInventory.run();

        Button placeButton = new Button("Place selected block");
        placeButton.setOnAction(event -> placeSelectedBlock(statusDisplay, refreshInventory));

        Button saveMenuButton = new Button("Save and return to menu");
        saveMenuButton.setOnAction(event -> saveAndReturnToMenu());

        Button quitButton = new Button("Quit Game");
        quitButton.setOnAction(event -> stage.close());

        VBox root = new VBox(12,
                new Label("Press 1-9 to select a block."),
                inventoryDisplay,
                selectedDisplay,
                placeButton,
                saveMenuButton,
                quitButton,
                statusDisplay);
        root.setPadding(new Insets(20));

        Scene scene = new Scene(root, 460, 470);
        scene.addEventHandler(javafx.scene.input.KeyEvent.KEY_PRESSED,
                new InventoryKeyHandler(player, refreshInventory));
        stage.setScene(scene);
    }

    private void placeSelectedBlock(Label statusDisplay, Runnable refreshInventory) {
        int x = nextPlacementX;
        int y = Math.max(0, world.getHeight() - 3);
        try {
            player.placeBlock(world, x, y);
            nextPlacementX++;
            statusDisplay.setText("Placed " + world.getBlock(x, y).getBlockType()
                    + " at (" + x + ", " + y + ").");
        } catch (IllegalStateException | IndexOutOfBoundsException exception) {
            statusDisplay.setText(exception.getMessage());
        }
        refreshInventory.run();
    }

    private void resetNextPlacementPosition() {
        nextPlacementX = 0;
        int y = Math.max(0, world.getHeight() - 3);
        while (nextPlacementX < world.getWidth()
                && world.getBlock(nextPlacementX, y) != null) {
            nextPlacementX++;
        }
    }

    private void saveAndReturnToMenu() {
        try {
            saveStore.save(world, player);
            showHomeScreen();
        } catch (IOException exception) {
            showError("The world could not be saved.", exception);
        }
    }

    private void saveBeforeClose(javafx.stage.WindowEvent event) {
        if (world == null || player == null) {
            return;
        }
        try {
            saveStore.save(world, player);
        } catch (IOException exception) {
            event.consume();
            showError("The world could not be saved before quitting.", exception);
        }
    }

    private void showError(String header, Exception exception) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Minecraft 2D");
        alert.setHeaderText(header);
        alert.setContentText(exception.getMessage());
        alert.showAndWait();
    }
}
