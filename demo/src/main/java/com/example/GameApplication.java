package com.example;

import java.io.IOException;
import java.nio.file.Path;
import java.util.Locale;
import java.util.Optional;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;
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
    private static final int TILE_SIZE = 64;
    private static final Path SAVE_PATH = Path.of(
            System.getProperty("user.home"), ".minecraft2d", "saved-world.properties");
    private static final String[] STARTING_BLOCKS = {
        "Dirt", "Stone", "Grass", "Sand", "Wood", "Coal", "Iron", "Gold", "Diamond"
    };

    private final WorldSaveStore saveStore = new WorldSaveStore(SAVE_PATH);
    private Stage stage;
    private World world;
    private Player player;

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
        WorldInteractionController interactions = new WorldInteractionController(world, player);
        Canvas worldCanvas = new Canvas(world.getWidth() * TILE_SIZE, world.getHeight() * TILE_SIZE);
        worldCanvas.setFocusTraversable(true);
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
        Runnable refreshGame = () -> {
            drawWorld(worldCanvas);
            refreshInventory.run();
        };
        refreshGame.run();

        worldCanvas.addEventHandler(MouseEvent.MOUSE_CLICKED, event -> {
            if (event.getButton() != MouseButton.PRIMARY) {
                return;
            }
            int x = (int) (event.getX() / TILE_SIZE);
            int y = (int) (event.getY() / TILE_SIZE);
            try {
                statusDisplay.setText(interactions.clickCell(x, y));
            } catch (IllegalStateException | IllegalArgumentException | IndexOutOfBoundsException exception) {
                statusDisplay.setText(exception.getMessage());
            }
            refreshGame.run();
        });

        Button saveMenuButton = new Button("Save and return to menu");
        saveMenuButton.setOnAction(event -> saveAndReturnToMenu());

        Button quitButton = new Button("Quit Game");
        quitButton.setOnAction(event -> stage.close());

        VBox root = new VBox(12,
                new Label("WASD: move | Click blocks to mine or empty cells to place | 1-9: select block"),
                inventoryDisplay,
                selectedDisplay,
                new StackPane(worldCanvas),
                saveMenuButton,
                quitButton,
                statusDisplay);
        root.setPadding(new Insets(20));

        Scene scene = new Scene(root, 760, 760);
        scene.addEventHandler(javafx.scene.input.KeyEvent.KEY_PRESSED,
                new GameInputHandler(player, refreshGame));
        stage.setScene(scene);
        worldCanvas.requestFocus();
    }

    private void drawWorld(Canvas canvas) {
        GraphicsContext graphics = canvas.getGraphicsContext2D();
        graphics.setFill(Color.web("#8ec9e8"));
        graphics.fillRect(0, 0, canvas.getWidth(), canvas.getHeight());

        for (int y = 0; y < world.getHeight(); y++) {
            for (int x = 0; x < world.getWidth(); x++) {
                Block block = world.getBlock(x, y);
                if (block != null) {
                    Color color = colorForBlock(block.getBlockType());
                    graphics.setFill(block.isSolid() ? color : color.deriveColor(0, 1, 1.35, 0.65));
                    graphics.fillRect(x * TILE_SIZE, y * TILE_SIZE, TILE_SIZE, TILE_SIZE);
                }
                graphics.setStroke(Color.rgb(35, 45, 50, 0.35));
                graphics.strokeRect(x * TILE_SIZE, y * TILE_SIZE, TILE_SIZE, TILE_SIZE);
            }
        }

        graphics.setFill(Color.web("#3f6eb5"));
        graphics.fillRoundRect(
                player.getXPosition() * TILE_SIZE + 12,
                player.getYPosition() * TILE_SIZE + 8,
                TILE_SIZE - 24,
                TILE_SIZE - 16,
                10,
                10);
    }

    private Color colorForBlock(String blockType) {
        return switch (blockType.toLowerCase(Locale.ROOT)) {
            case "grass" -> Color.web("#63a344");
            case "dirt" -> Color.web("#8c6239");
            case "stone" -> Color.web("#888b8d");
            case "sand" -> Color.web("#d9c27a");
            case "wood" -> Color.web("#90602d");
            case "coal" -> Color.web("#383838");
            case "iron" -> Color.web("#b3a995");
            case "gold" -> Color.web("#e3bd36");
            case "diamond" -> Color.web("#3bc6c1");
            default -> Color.web("#a46bd1");
        };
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
