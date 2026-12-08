package com.example;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import org.junit.jupiter.api.Test;

class GameInputHandlerTest {
    @Test
    void horizontalKeysMoveAndSpaceJumpsWhileVerticalKeysDoNotMove() {
        World world = new World("Test World", 5, 8);
        world.addBlock(new Block(3, 5, "Stone", 1, true));
        world.addBlock(new Block(1, 7, "Stone", 1, true));
        Player player = new Player("Alex", 2, 5, 1.0, world);
        GameInputHandler handler = new GameInputHandler(player, () -> { });

        handler.handle(keyPressed(KeyCode.D));
        assertEquals("Alex at (2, 5)", player.getPosition());

        handler.handle(keyPressed(KeyCode.A));
        assertEquals("Alex at (1, 5)", player.getPosition());

        handler.handle(keyPressed(KeyCode.W));
        assertEquals(Player.FacingDirection.BACK, player.getFacingDirection());
        assertEquals("Alex at (1, 5)", player.getPosition());
        handler.handle(keyPressed(KeyCode.S));
        assertEquals(Player.FacingDirection.FRONT, player.getFacingDirection());
        assertEquals("Alex at (1, 5)", player.getPosition());

        handler.handle(keyPressed(KeyCode.SPACE));
        assertEquals("Alex at (1, 4)", player.getPosition());
        player.updatePhysics();
        player.updatePhysics();
        assertEquals("Alex at (1, 5)", player.getPosition());
    }

    @Test
    void slowsRepeatedHorizontalMovement() {
        Player player = new Player("Alex", 1, 1, 1.0, new World("Test World", 6, 4));
        long[] now = {0L};
        GameInputHandler handler = new GameInputHandler(
                player,
                () -> { },
                () -> { },
                () -> { },
                () -> false,
                () -> now[0]);

        handler.handle(keyPressed(KeyCode.D));
        assertEquals("Alex at (2, 1)", player.getPosition());

        now[0] = 100_000_000L;
        handler.handle(keyPressed(KeyCode.D));
        assertEquals("Alex at (2, 1)", player.getPosition());

        now[0] = 200_000_000L;
        handler.handle(keyPressed(KeyCode.D));
        assertEquals("Alex at (3, 1)", player.getPosition());
    }

    @Test
    void numberKeysSelectInventorySlots() {
        Player player = new Player("Alex", 0, 0, 1.0, new World("Test World", 3, 3));
        int[] refreshCount = {0};
        GameInputHandler handler = new GameInputHandler(player, () -> refreshCount[0]++);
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

        for (int i = 0; i < Player.HOTBAR_SLOT_COUNT; i++) {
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
    void eOpensAndClosesInventoryAndMovementPausesWhileOpen() {
        World world = new World("Test World", 5, 5);
        Player player = new Player("Alex", 2, 2, 1.0, world);
        boolean[] inventoryOpen = {false};
        int[] refreshCount = {0};
        GameInputHandler handler = new GameInputHandler(
                player,
                () -> refreshCount[0]++,
                () -> inventoryOpen[0] = !inventoryOpen[0],
                () -> inventoryOpen[0] = false,
                () -> inventoryOpen[0]);

        KeyEvent openEvent = keyPressed(KeyCode.E);
        handler.handle(openEvent);
        assertTrue(inventoryOpen[0]);
        assertTrue(openEvent.isConsumed());

        handler.handle(keyPressed(KeyCode.D));
        assertEquals("Alex at (2, 2)", player.getPosition());

        KeyEvent closeEvent = keyPressed(KeyCode.ESCAPE);
        handler.handle(closeEvent);
        assertFalse(inventoryOpen[0]);
        assertTrue(closeEvent.isConsumed());
        assertEquals(2, refreshCount[0]);
    }

    @Test
    void unrelatedKeysDoNotChangePlayerOrConsumeTheEvent() {
        Player player = new Player("Alex", 1, 1, 1.0, new World("Test World", 3, 3));
        GameInputHandler handler = new GameInputHandler(player, () -> {
            throw new AssertionError("Unexpected state refresh.");
        });
        KeyEvent event = keyPressed(KeyCode.ESCAPE);

        handler.handle(event);

        assertEquals("Alex at (1, 1)", player.getPosition());
        assertFalse(event.isConsumed());
    }

    private static KeyEvent keyPressed(KeyCode keyCode) {
        return new KeyEvent(KeyEvent.KEY_PRESSED, "", "", keyCode,
                false, false, false, false);
    }
}
