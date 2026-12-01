package com.example;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import org.junit.jupiter.api.Test;

class InventoryKeyHandlerTest {
    @Test
    void numberKeysSelectMatchingInventorySlots() {
        Player player = new Player("Alex", 0, 0, 1.0, new World("Test World", 2, 2));
        int[] refreshCount = {0};
        InventoryKeyHandler handler = new InventoryKeyHandler(player, () -> refreshCount[0]++);
        KeyCode[] digitKeys = {
            KeyCode.DIGIT1, KeyCode.DIGIT2, KeyCode.DIGIT3,
            KeyCode.DIGIT4, KeyCode.DIGIT5, KeyCode.DIGIT6,
            KeyCode.DIGIT7, KeyCode.DIGIT8, KeyCode.DIGIT9
        };
        KeyCode[] numberPadKeys = {
            KeyCode.NUMPAD1, KeyCode.NUMPAD2, KeyCode.NUMPAD3,
            KeyCode.NUMPAD4, KeyCode.NUMPAD5, KeyCode.NUMPAD6,
            KeyCode.NUMPAD7, KeyCode.NUMPAD8, KeyCode.NUMPAD9
        };

        for (int i = 0; i < Player.INVENTORY_SLOT_COUNT; i++) {
            KeyEvent digitEvent = keyPressed(digitKeys[i]);
            handler.handle(digitEvent);
            assertEquals(i + 1, player.getSelectedInventorySlot());
            assertTrue(digitEvent.isConsumed());

            KeyEvent numberPadEvent = keyPressed(numberPadKeys[i]);
            handler.handle(numberPadEvent);
            assertEquals(i + 1, player.getSelectedInventorySlot());
            assertTrue(numberPadEvent.isConsumed());
        }

        assertEquals(18, refreshCount[0]);
    }

    @Test
    void unrelatedKeysDoNotChangeTheSelectedSlot() {
        Player player = new Player("Alex", 0, 0, 1.0, new World("Test World", 2, 2));
        int[] refreshCount = {0};
        InventoryKeyHandler handler = new InventoryKeyHandler(player, () -> refreshCount[0]++);
        KeyEvent event = keyPressed(KeyCode.A);

        handler.handle(event);

        assertEquals(1, player.getSelectedInventorySlot());
        assertEquals(0, refreshCount[0]);
        assertFalse(event.isConsumed());
    }

    private static KeyEvent keyPressed(KeyCode keyCode) {
        return new KeyEvent(KeyEvent.KEY_PRESSED, "", "", keyCode,
                false, false, false, false);
    }
}
