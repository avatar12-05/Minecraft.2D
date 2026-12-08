package com.example;

import java.util.Objects;
import java.util.function.BooleanSupplier;
import java.util.function.LongSupplier;

import javafx.event.EventHandler;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;

/**
 * Handles movement, inventory visibility, and hotbar selection keyboard input.
 */
public final class GameInputHandler implements EventHandler<KeyEvent> {
    private static final long MOVEMENT_COOLDOWN_NANOS = 200_000_000L;

    private final Player player;
    private final Runnable stateChanged;
    private final Runnable toggleInventory;
    private final Runnable closeInventory;
    private final BooleanSupplier inventoryOpen;
    private final LongSupplier nanoTime;
    private long lastMovementNanos;
    private boolean hasMoved;

    /**
     * Creates a keyboard handler for a player.
     *
     * @param player player to control
     * @param stateChanged callback to refresh the game display
     * @throws NullPointerException if either argument is {@code null}
     */
    public GameInputHandler(Player player, Runnable stateChanged) {
        this(player, stateChanged, () -> { }, () -> { }, () -> false);
    }

    /**
     * Creates a keyboard handler with inventory visibility controls.
     *
     * @param player player to control
     * @param stateChanged callback to refresh the game display
     * @param toggleInventory callback to toggle the inventory
     * @param closeInventory callback to close the inventory
     * @param inventoryOpen indicates whether the inventory is visible
     * @throws NullPointerException if any argument is {@code null}
     */
    public GameInputHandler(
            Player player,
            Runnable stateChanged,
            Runnable toggleInventory,
            Runnable closeInventory,
            BooleanSupplier inventoryOpen) {
        this(player, stateChanged, toggleInventory, closeInventory, inventoryOpen, System::nanoTime);
    }

    GameInputHandler(
            Player player,
            Runnable stateChanged,
            Runnable toggleInventory,
            Runnable closeInventory,
            BooleanSupplier inventoryOpen,
            LongSupplier nanoTime) {
        this.player = Objects.requireNonNull(player, "player");
        this.stateChanged = Objects.requireNonNull(stateChanged, "stateChanged");
        this.toggleInventory = Objects.requireNonNull(toggleInventory, "toggleInventory");
        this.closeInventory = Objects.requireNonNull(closeInventory, "closeInventory");
        this.inventoryOpen = Objects.requireNonNull(inventoryOpen, "inventoryOpen");
        this.nanoTime = Objects.requireNonNull(nanoTime, "nanoTime");
    }

    /**
     * Processes a keyboard event and updates the player or inventory state.
     *
     * @param event keyboard event to handle
     * @throws NullPointerException if {@code event} is {@code null}
     */
    @Override
    public void handle(KeyEvent event) {
        Objects.requireNonNull(event, "event");
        if (event.getCode() == KeyCode.E) {
            toggleInventory.run();
            stateChanged.run();
            event.consume();
            return;
        }
        if (event.getCode() == KeyCode.ESCAPE && inventoryOpen.getAsBoolean()) {
            closeInventory.run();
            stateChanged.run();
            event.consume();
            return;
        }
        if (inventoryOpen.getAsBoolean() && !isHotbarSelection(event.getCode())) {
            return;
        }
        switch (event.getCode()) {
            case W -> player.faceBack();
            case A -> movePlayer(player::moveLeft);
            case S -> player.faceFront();
            case D -> movePlayer(player::moveRight);
            case SPACE -> player.jump();
            case DIGIT1, NUMPAD1 -> player.selectInventorySlot(1);
            case DIGIT2, NUMPAD2 -> player.selectInventorySlot(2);
            case DIGIT3, NUMPAD3 -> player.selectInventorySlot(3);
            case DIGIT4, NUMPAD4 -> player.selectInventorySlot(4);
            case DIGIT5, NUMPAD5 -> player.selectInventorySlot(5);
            case DIGIT6, NUMPAD6 -> player.selectInventorySlot(6);
            case DIGIT7, NUMPAD7 -> player.selectInventorySlot(7);
            case DIGIT8, NUMPAD8 -> player.selectInventorySlot(8);
            case DIGIT9, NUMPAD9 -> player.selectInventorySlot(9);
            default -> {
                return;
            }
        }
        stateChanged.run();
        event.consume();
    }

    private void movePlayer(Runnable movement) {
        long now = nanoTime.getAsLong();
        if (hasMoved && now - lastMovementNanos < MOVEMENT_COOLDOWN_NANOS) {
            return;
        }

        int previousX = player.getXPosition();
        movement.run();
        if (player.getXPosition() != previousX) {
            lastMovementNanos = now;
            hasMoved = true;
        }
    }

    private boolean isHotbarSelection(KeyCode code) {
        return switch (code) {
            case DIGIT1, NUMPAD1, DIGIT2, NUMPAD2, DIGIT3, NUMPAD3,
                    DIGIT4, NUMPAD4, DIGIT5, NUMPAD5, DIGIT6, NUMPAD6,
                    DIGIT7, NUMPAD7, DIGIT8, NUMPAD8, DIGIT9, NUMPAD9 -> true;
            default -> false;
        };
    }
}
