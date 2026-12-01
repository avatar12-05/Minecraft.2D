package com.example;

import java.util.Objects;

import javafx.event.EventHandler;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;

/**
 * Handles movement and hotbar selection keyboard input.
 */
public final class GameInputHandler implements EventHandler<KeyEvent> {
    private final Player player;
    private final Runnable stateChanged;

    /**
     * Creates a keyboard handler for a player.
     *
     * @param player player to control
     * @param stateChanged callback to refresh the game display
     * @throws NullPointerException if either argument is {@code null}
     */
    public GameInputHandler(Player player, Runnable stateChanged) {
        this.player = Objects.requireNonNull(player, "player");
        this.stateChanged = Objects.requireNonNull(stateChanged, "stateChanged");
    }

    @Override
    public void handle(KeyEvent event) {
        Objects.requireNonNull(event, "event");
        switch (event.getCode()) {
            case W -> player.moveUp();
            case A -> player.moveLeft();
            case S -> player.moveDown();
            case D -> player.moveRight();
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
}
