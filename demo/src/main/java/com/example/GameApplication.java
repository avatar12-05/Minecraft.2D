package com.example;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

/**
 * Displays the nine-slot inventory and lets the player select and place blocks.
 */
public final class GameApplication extends Application {
    /**
     * Creates the inventory demo application.
     */
    public GameApplication() {
    }

    @Override
    public void start(Stage stage) {
        World world = new World("Overworld", 10, 8);
        world.generateWorld();
        Player player = new Player("Steve", 1, 5, 1.0, world);
        String[] blockTypes = {"Dirt", "Stone", "Grass", "Sand", "Wood", "Coal", "Iron", "Gold", "Diamond"};
        for (String blockType : blockTypes) {
            player.collectBlock(new Block(0, 0, blockType, 1, true));
        }

        Label instructions = new Label("Press 1-9 to select a block, then place it.");
        Label inventoryDisplay = new Label();
        Label selectionDisplay = new Label();
        Label statusDisplay = new Label("Overworld ready.");
        inventoryDisplay.setWrapText(true);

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
            selectionDisplay.setText("Selected slot " + selectedSlot + ": " + selectedType);
        };
        refreshInventory.run();

        int[] nextPlacementX = {0};
        Button placeButton = new Button("Place selected block");
        placeButton.setOnAction(event -> {
            int x = nextPlacementX[0];
            try {
                player.placeBlock(world, x, 5);
                nextPlacementX[0]++;
                statusDisplay.setText("Placed " + world.getBlock(x, 5).getBlockType()
                        + " at (" + x + ", 5).");
            } catch (IllegalStateException | IndexOutOfBoundsException exception) {
                statusDisplay.setText(exception.getMessage());
            }
            refreshInventory.run();
        });

        VBox root = new VBox(12, instructions, inventoryDisplay, selectionDisplay, placeButton, statusDisplay);
        root.setPadding(new Insets(20));
        Scene scene = new Scene(root, 420, 390);
        scene.addEventHandler(javafx.scene.input.KeyEvent.KEY_PRESSED,
                new InventoryKeyHandler(player, refreshInventory));

        stage.setTitle("Minecraft 2D Inventory");
        stage.setScene(scene);
        stage.show();
    }
}
