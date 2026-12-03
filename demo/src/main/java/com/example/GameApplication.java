package com.example;

import java.io.IOException;
import java.net.URL;
import java.nio.file.Path;
import java.util.Locale;
import java.util.Optional;
import java.util.function.Consumer;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.animation.Animation;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Background;
import javafx.scene.layout.BackgroundFill;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.CornerRadii;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;
import javafx.util.Duration;

/**
 * Shows the home menu and the inventory-based game screen.
 */
public final class GameApplication {
    private static final int WORLD_WIDTH = 40;
    private static final int WORLD_HEIGHT = 20;
    private static final int TILE_SIZE = 32;
    private static final int VIEWPORT_WIDTH = 640;
    private static final int VIEWPORT_HEIGHT = 480;
    private static final Image DIRT_TEXTURE = loadDirtTexture();
    private static final Image GRASS_TEXTURE = loadTexture("/textures/grass.png", "grass");
    private static final Image SAND_TEXTURE = loadTexture("/textures/sand.png", "sand");
    private static final Image STONE_TEXTURE = loadTexture("/textures/stone.png", "stone");
    private static final Image COBBLESTONE_TEXTURE = loadTexture(
            "/textures/cobblestone.png", "cobblestone");
    private static final Image COAL_TEXTURE = loadTexture("/textures/coal.png", "coal");
    private static final Image GLASS_TEXTURE = loadTexture("/textures/glass.png", "glass");
    private static final Image WOOD_PLANKS_TEXTURE = loadTexture(
            "/textures/wood-planks.png", "wood planks");
    private static final Image STRIPED_WOOD_TEXTURE = loadTexture(
            "/textures/striped-wood.png", "striped wood");
    private static final Image LEAVES_TEXTURE = loadTexture("/textures/leaves.png", "leaves");
    private static final Image DOOR_TEXTURE = loadTexture("/textures/door.png", "door");
    private static final Image PLAYER_FRONT = loadTexture("/textures/player-front.png", "player front");
    private static final Image PLAYER_BACK = loadTexture("/textures/player-back.png", "player back");
    private static final Image PLAYER_LEFT = loadTexture("/textures/player-left.png", "player left");
    private static final Image PLAYER_RIGHT = loadTexture("/textures/player-right.png", "player right");
    private static final Path SAVE_PATH = Path.of(
            System.getProperty("user.home"), ".minecraft2d", "saved-world.properties");
    private static final String[] STARTING_BLOCKS = {
        "Dirt", "Stone", "Grass", "Sand", "Wood Planks", "Coal", "Glass", "Striped Wood", "Leaves", "Door"
    };

    private final WorldSaveStore saveStore = new WorldSaveStore(SAVE_PATH);
    private Stage stage;
    private World world;
    private Player player;
    private Timeline physicsTimer;

    /**
     * Creates the application.
     */
    public GameApplication() {
    }

    void show(Stage stage) {
        this.stage = stage;
        stage.setTitle("Minecraft 2D");
        stage.setOnCloseRequest(event -> saveBeforeClose(event));
        showHomeScreen();
        stage.show();
    }

    private void showHomeScreen() {
        if (physicsTimer != null) {
            physicsTimer.stop();
            physicsTimer = null;
        }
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
        player = new Player("Steve", 1, WORLD_HEIGHT - 5 - Player.HEIGHT_IN_BLOCKS, 1.0, world);
        for (String blockType : STARTING_BLOCKS) {
            Block startingBlock = new Block(0, 0, blockType, 1, true);
            for (int count = 0; count < Player.MAX_STACK_SIZE; count++) {
                player.collectBlock(startingBlock);
            }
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
        Canvas worldCanvas = new Canvas(VIEWPORT_WIDTH, VIEWPORT_HEIGHT);
        worldCanvas.setFocusTraversable(true);
        double[] cameraOffset = new double[2];
        Button[] slotButtons = new Button[Player.INVENTORY_SLOT_COUNT];
        Rectangle[] slotIcons = new Rectangle[Player.INVENTORY_SLOT_COUNT];
        ImageView[] slotTextures = new ImageView[Player.INVENTORY_SLOT_COUNT];
        Label[] slotCounts = new Label[Player.INVENTORY_SLOT_COUNT];
        HBox hotbarSlots = new HBox(3);
        hotbarSlots.setAlignment(Pos.CENTER);
        GridPane storageSlots = new GridPane();
        storageSlots.setHgap(3);
        storageSlots.setVgap(3);
        Label selectedDisplay = new Label();
        Label statusDisplay = new Label(world.getWorldName() + " loaded.");
        StackPane hotbar = new StackPane(hotbarSlots);
        hotbar.setPadding(new Insets(5));
        hotbar.setMaxWidth(Region.USE_PREF_SIZE);
        hotbar.setStyle(
                "-fx-background-color: rgba(18, 18, 18, 0.9);"
                + "-fx-border-color: #080808;"
                + "-fx-border-width: 2px;");
        Label inventoryTitle = new Label("Inventory - press E or Esc to close");
        inventoryTitle.setStyle("-fx-font-size: 15px; -fx-font-weight: bold; -fx-text-fill: #252525;");
        StackPane inventoryPanel = new StackPane();
        inventoryPanel.setPadding(new Insets(12));
        inventoryPanel.setMaxSize(Region.USE_PREF_SIZE, Region.USE_PREF_SIZE);
        inventoryPanel.setStyle(
                "-fx-background-color: #eeeeee;"
                + "-fx-border-color: #ffffff #555555 #555555 #ffffff;"
                + "-fx-border-width: 3px;");
        Region inventoryShade = new Region();
        inventoryShade.setStyle("-fx-background-color: rgba(0, 0, 0, 0.55);");
        StackPane inventoryOverlay = new StackPane(inventoryShade, inventoryPanel);
        inventoryOverlay.setPickOnBounds(true);
        StackPane gameView = new StackPane(new StackPane(worldCanvas));
        gameView.setAlignment(Pos.CENTER);
        boolean[] inventoryOpen = {false};
        int[] swapSelection = {0};

        Runnable refreshInventory = () -> {
            for (int slot = 1; slot <= Player.INVENTORY_SLOT_COUNT; slot++) {
                int index = slot - 1;
                String blockType = player.getInventoryBlockType(slot).orElse("");
                int count = player.getInventoryBlockCount(slot);
                boolean containsBlock = count > 0;
                Optional<Image> texture = textureForBlock(blockType);
                boolean hasTexture = containsBlock && texture.isPresent();
                slotIcons[index].setVisible(containsBlock && !hasTexture);
                slotTextures[index].setImage(texture.orElse(null));
                slotTextures[index].setVisible(hasTexture);
                if (containsBlock && !hasTexture) {
                    slotIcons[index].setFill(Color.web(colorForBlock(blockType)));
                }
                slotCounts[index].setText(count > 1 ? Integer.toString(count) : "");
                boolean highlighted = slot == swapSelection[0]
                        || (slot <= Player.HOTBAR_SLOT_COUNT && slot == player.getSelectedInventorySlot());
                slotButtons[index].setStyle(hotbarSlotStyle(highlighted));
                slotButtons[index].setAccessibleText(
                        "Slot " + slot + ": " + (count > 0 ? blockType + ", " + count : "empty"));
            }

            int selectedSlot = player.getSelectedInventorySlot();
            String selectedType = player.getInventoryBlockType(selectedSlot).orElse("Empty");
            selectedDisplay.setText(
                    "Selected hotbar slot " + selectedSlot + ": " + selectedType
                    + (swapSelection[0] == 0 ? "" : " | Choose a second slot to swap"));
        };
        Runnable refreshGame = () -> {
            updateCamera(worldCanvas, cameraOffset);
            drawWorld(worldCanvas, cameraOffset[0], cameraOffset[1]);
            refreshInventory.run();
        };

        worldCanvas.addEventHandler(MouseEvent.MOUSE_CLICKED, event -> {
            if (event.getButton() != MouseButton.PRIMARY) {
                return;
            }
            int x = (int) ((event.getX() + cameraOffset[0]) / TILE_SIZE);
            int y = (int) ((event.getY() + cameraOffset[1]) / TILE_SIZE);
            try {
                statusDisplay.setText(interactions.clickCell(x, y));
            } catch (IllegalStateException | IllegalArgumentException | IndexOutOfBoundsException exception) {
                statusDisplay.setText(exception.getMessage());
            }
            refreshGame.run();
        });

        for (int slot = 1; slot <= Player.INVENTORY_SLOT_COUNT; slot++) {
            int inventorySlot = slot;
            Label slotNumber = new Label(
                    slot <= Player.HOTBAR_SLOT_COUNT ? Integer.toString(slot) : "");
            slotNumber.setStyle("-fx-text-fill: #dddddd; -fx-font-size: 9px; -fx-font-weight: bold;");

            Rectangle blockIcon = new Rectangle(23, 23);
            blockIcon.setStroke(Color.web("#202020"));
            blockIcon.setStrokeWidth(1);
            blockIcon.setVisible(false);

            ImageView textureIcon = new ImageView();
            textureIcon.setFitWidth(23);
            textureIcon.setFitHeight(23);
            textureIcon.setPreserveRatio(false);
            textureIcon.setSmooth(false);
            textureIcon.setVisible(false);

            Label countLabel = new Label();
            countLabel.setStyle(
                    "-fx-text-fill: white;"
                    + "-fx-font-size: 9px;"
                    + "-fx-font-weight: bold;"
                    + "-fx-background-color: rgba(0, 0, 0, 0.75);"
                    + "-fx-padding: 0 2 0 2;");

            StackPane slotGraphic = new StackPane(blockIcon, textureIcon, slotNumber, countLabel);
            slotGraphic.setMinSize(38, 38);
            slotGraphic.setPrefSize(38, 38);
            slotGraphic.setMaxSize(38, 38);
            StackPane.setAlignment(slotNumber, Pos.TOP_LEFT);
            StackPane.setAlignment(countLabel, Pos.BOTTOM_RIGHT);

            Button slotButton = new Button();
            slotButton.setMinSize(48, 48);
            slotButton.setPrefSize(48, 48);
            slotButton.setMaxSize(48, 48);
            slotButton.setGraphic(slotGraphic);
            slotButtons[slot - 1] = slotButton;
            slotIcons[slot - 1] = blockIcon;
            slotTextures[slot - 1] = textureIcon;
            slotCounts[slot - 1] = countLabel;
            if (slot <= Player.HOTBAR_SLOT_COUNT) {
                hotbarSlots.getChildren().add(slotButton);
            } else {
                int storageIndex = slot - Player.HOTBAR_SLOT_COUNT - 1;
                storageSlots.add(slotButton, storageIndex % 9, storageIndex / 9);
            }
            slotButton.setOnAction(event -> {
                if (!inventoryOpen[0]) {
                    if (inventorySlot <= Player.HOTBAR_SLOT_COUNT) {
                        player.selectInventorySlot(inventorySlot);
                    }
                } else if (swapSelection[0] == 0) {
                    swapSelection[0] = inventorySlot;
                } else if (swapSelection[0] == inventorySlot) {
                    swapSelection[0] = 0;
                } else {
                    player.swapInventorySlots(swapSelection[0], inventorySlot);
                    swapSelection[0] = 0;
                }
                refreshGame.run();
            });
        }
        refreshGame.run();

        Button saveMenuButton = new Button("Save and return to menu");
        saveMenuButton.setOnAction(event -> saveAndReturnToMenu());

        Button quitButton = new Button("Quit Game");
        quitButton.setOnAction(event -> stage.close());

        Label instructions = new Label(
                "A/D: move | W/S: face back/front | Space: jump | E: inventory | Click tiles to mine/place | 1-9: select");
        instructions.setWrapText(true);
        HBox actions = new HBox(8, saveMenuButton, quitButton);
        actions.setAlignment(Pos.CENTER_RIGHT);
        VBox header = new VBox(8, instructions, selectedDisplay, statusDisplay, actions);

        BorderPane root = new BorderPane();
        root.setPadding(new Insets(16));
        root.setTop(header);
        root.setCenter(gameView);
        root.setBottom(hotbar);
        BorderPane.setAlignment(hotbar, Pos.CENTER);
        BorderPane.setMargin(hotbar, new Insets(12, 0, 0, 0));

        Consumer<Boolean> setInventoryVisible = visible -> {
            if (inventoryOpen[0] == visible) {
                return;
            }
            inventoryOpen[0] = visible;
            swapSelection[0] = 0;
            if (visible) {
                root.setBottom(null);
                inventoryPanel.getChildren().setAll(
                        new VBox(10, inventoryTitle, storageSlots, hotbar));
                gameView.getChildren().add(inventoryOverlay);
            } else {
                gameView.getChildren().remove(inventoryOverlay);
                VBox inventoryContents = (VBox) inventoryPanel.getChildren().get(0);
                inventoryContents.getChildren().clear();
                inventoryPanel.getChildren().clear();
                root.setBottom(hotbar);
            }
            refreshGame.run();
        };
        Runnable toggleInventory = () -> setInventoryVisible.accept(!inventoryOpen[0]);

        Scene scene = new Scene(root, 760, 760);
        scene.addEventFilter(KeyEvent.KEY_PRESSED, new GameInputHandler(
                player,
                refreshGame,
                toggleInventory,
                () -> setInventoryVisible.accept(false),
                () -> inventoryOpen[0]));
        stage.setScene(scene);
        physicsTimer = new Timeline(new KeyFrame(Duration.millis(200), event -> {
            boolean worldChanged = world.updateLeafDecay();
            if (!inventoryOpen[0] && player.updatePhysics()) {
                worldChanged = true;
            }
            if (worldChanged) {
                refreshGame.run();
            }
        }));
        physicsTimer.setCycleCount(Animation.INDEFINITE);
        physicsTimer.play();
        worldCanvas.requestFocus();
    }

    private void updateCamera(Canvas canvas, double[] cameraOffset) {
        double playerCenterX = (player.getXPosition() + 0.5) * TILE_SIZE;
        double playerCenterY = (player.getYPosition() + Player.HEIGHT_IN_BLOCKS / 2.0) * TILE_SIZE;
        double maxOffsetX = Math.max(0, world.getWidth() * TILE_SIZE - canvas.getWidth());
        double maxOffsetY = Math.max(0, world.getHeight() * TILE_SIZE - canvas.getHeight());
        cameraOffset[0] = Math.max(0, Math.min(maxOffsetX, playerCenterX - canvas.getWidth() / 2));
        cameraOffset[1] = Math.max(0, Math.min(maxOffsetY, playerCenterY - canvas.getHeight() / 2));
    }

    private void drawWorld(Canvas canvas, double cameraX, double cameraY) {
        GraphicsContext graphics = canvas.getGraphicsContext2D();
        graphics.setFill(Color.web("#8ec9e8"));
        graphics.fillRect(0, 0, canvas.getWidth(), canvas.getHeight());
        graphics.save();
        graphics.translate(-cameraX, -cameraY);

        for (int y = 0; y < world.getHeight(); y++) {
            for (int x = 0; x < world.getWidth(); x++) {
                Block block = world.getBlock(x, y);
                if (block != null) {
                    if ("door".equalsIgnoreCase(block.getBlockType())
                            && y > 0
                            && world.getBlock(x, y - 1) != null
                            && "door".equalsIgnoreCase(world.getBlock(x, y - 1).getBlockType())) {
                        graphics.setStroke(Color.rgb(35, 45, 50, 0.55));
                        graphics.strokeRect(x * TILE_SIZE, y * TILE_SIZE, TILE_SIZE, TILE_SIZE);
                        continue;
                    }
                    if ("door".equalsIgnoreCase(block.getBlockType())
                            && y + 1 < world.getHeight()
                            && world.getBlock(x, y + 1) != null
                            && "door".equalsIgnoreCase(world.getBlock(x, y + 1).getBlockType())) {
                        graphics.setImageSmoothing(false);
                        graphics.setGlobalAlpha(block.isSolid() ? 1 : 0.65);
                        graphics.drawImage(
                                DOOR_TEXTURE,
                                x * TILE_SIZE,
                                y * TILE_SIZE,
                                TILE_SIZE,
                                TILE_SIZE * 2);
                        graphics.setGlobalAlpha(1);
                        graphics.setStroke(Color.rgb(35, 45, 50, 0.55));
                        graphics.strokeRect(x * TILE_SIZE, y * TILE_SIZE, TILE_SIZE, TILE_SIZE);
                        continue;
                    }
                    Optional<Image> texture = textureForBlock(block.getBlockType());
                    if (texture.isPresent()) {
                        graphics.setImageSmoothing(false);
                        graphics.setGlobalAlpha(block.isSolid() ? 1 : 0.65);
                        graphics.drawImage(
                                texture.get(), x * TILE_SIZE, y * TILE_SIZE, TILE_SIZE, TILE_SIZE);
                        graphics.setGlobalAlpha(1);
                    } else {
                        Color blockColor = Color.web(colorForBlock(block.getBlockType()));
                        graphics.setFill(block.isSolid()
                                ? blockColor
                                : blockColor.deriveColor(0, 1, 1, 0.65));
                        graphics.fillRect(x * TILE_SIZE, y * TILE_SIZE, TILE_SIZE, TILE_SIZE);
                    }
                }
                graphics.setStroke(Color.rgb(35, 45, 50, 0.55));
                graphics.strokeRect(x * TILE_SIZE, y * TILE_SIZE, TILE_SIZE, TILE_SIZE);
            }
        }

        Image playerSprite = switch (player.getFacingDirection()) {
            case FRONT -> PLAYER_FRONT;
            case BACK -> PLAYER_BACK;
            case LEFT -> PLAYER_LEFT;
            case RIGHT -> PLAYER_RIGHT;
        };
        double spriteHeight = TILE_SIZE * Player.HEIGHT_IN_BLOCKS - 4;
        double spriteWidth = spriteHeight * playerSprite.getWidth() / playerSprite.getHeight();
        double playerX = player.getXPosition() * TILE_SIZE + (TILE_SIZE - spriteWidth) / 2;
        double playerY = player.getYPosition() * TILE_SIZE + 2;
        graphics.setImageSmoothing(false);
        graphics.drawImage(playerSprite, playerX, playerY, spriteWidth, spriteHeight);
        graphics.restore();
    }

    private String hotbarSlotStyle(boolean selected) {
        return "-fx-background-color: #999999;"
                + "-fx-border-color: " + (selected ? "#ffffff" : "#777777") + ";"
                + "-fx-border-width: " + (selected ? "3px" : "2px") + ";"
                + "-fx-background-radius: 0;"
                + "-fx-border-radius: 0;"
                + "-fx-padding: 1px;";
    }

    private static Image loadDirtTexture() {
        return loadTexture("/textures/dirt.png", "dirt");
    }

    private static Image loadTexture(String resourcePath, String textureName) {
        URL textureResource = GameApplication.class.getResource(resourcePath);
        if (textureResource == null) {
            throw new IllegalStateException("The " + textureName + " texture resource could not be found.");
        }
        return new Image(textureResource.toExternalForm(), false);
    }

    private Optional<Image> textureForBlock(String blockType) {
        return switch (blockType.toLowerCase(Locale.ROOT)) {
            case "dirt" -> Optional.of(DIRT_TEXTURE);
            case "grass" -> Optional.of(GRASS_TEXTURE);
            case "sand" -> Optional.of(SAND_TEXTURE);
            case "stone" -> Optional.of(STONE_TEXTURE);
            case "cobblestone" -> Optional.of(COBBLESTONE_TEXTURE);
            case "coal" -> Optional.of(COAL_TEXTURE);
            case "glass" -> Optional.of(GLASS_TEXTURE);
            case "wood planks" -> Optional.of(WOOD_PLANKS_TEXTURE);
            case "striped wood" -> Optional.of(STRIPED_WOOD_TEXTURE);
            case "leaves" -> Optional.of(LEAVES_TEXTURE);
            case "door" -> Optional.of(DOOR_TEXTURE);
            default -> Optional.empty();
        };
    }

    private String colorForBlock(String blockType) {
        return switch (blockType.toLowerCase(Locale.ROOT)) {
            case "grass" -> "#63a344";
            case "dirt" -> "#8c6239";
            case "stone" -> "#888b8d";
            case "cobblestone" -> "#777777";
            case "sand" -> "#d9c27a";
            case "wood planks" -> "#90602d";
            case "striped wood" -> "#66502d";
            case "leaves" -> "#328220";
            case "door" -> "#8b642e";
            case "coal" -> "#383838";
            case "glass" -> "#b3e4e6";
            case "white" -> "#ffffff";
            default -> "#a46bd1";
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
