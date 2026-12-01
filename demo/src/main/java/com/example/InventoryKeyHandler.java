package com.example;

import java.util.Objects;

import javafx.event.EventHandler;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;

/**
 * Selects inventory slots in response to number-key presses.
 */
public final class InventoryKeyHandler implements EventHandler<KeyEvent> {
    private final Player player;
    private final Runnable selectionChanged;

    /**
     * Creates a key handler for a player's inventory.
     *
     * @param player player whose inventory is selected
     * @param selectionChanged callback to refresh the inventory display
     * @throws NullPointerException if either argument is {@code null}
     */
    public InventoryKeyHandler(Player player, Runnable selectionChanged) {
        this.player = Objects.requireNonNull(player, "player");
        this.selectionChanged = Objects.requireNonNull(selectionChanged, "selectionChanged");
    }

    @Override
    public void handle(KeyEvent event) {
        Objects.requireNonNull(event, "event");
        int slotNumber = slotNumberFor(event.getCode());
        if (slotNumber == 0) {
            return;
        }

        player.selectInventorySlot(slotNumber);
        selectionChanged.run();
        event.consume();
    }

    private static int slotNumberFor(KeyCode keyCode) {
        return switch (keyCode) {
            case DIGIT1, NUMPAD1 -> 1;
            case DIGIT2, NUMPAD2 -> 2;
            case DIGIT3, NUMPAD3 -> 3;
            case DIGIT4, NUMPAD4 -> 4;
            case DIGIT5, NUMPAD5 -> 5;
            case DIGIT6, NUMPAD6 -> 6;
            case DIGIT7, NUMPAD7 -> 7;
            case DIGIT8, NUMPAD8 -> 8;
            case DIGIT9, NUMPAD9 -> 9;
            default -> 0;
        };
    }
}
