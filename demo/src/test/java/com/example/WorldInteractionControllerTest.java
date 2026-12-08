package com.example;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class WorldInteractionControllerTest {
    @Test
    void miningDurationsMatchBlockTypes() {
        String[] instantBlocks = {"Dirt", "Grass", "Sand", "Glass", "Leaves"};
        String[] hardBlocks = {
            "Cobblestone", "Stone", "Coal", "Coal Ore", "Door", "Wood", "Wood Planks", "Striped Wood"
        };

        for (String blockType : instantBlocks) {
            assertEquals(0, miningDurationFor(blockType), blockType + " should break instantly.");
        }
        for (String blockType : hardBlocks) {
            assertEquals(1_000, miningDurationFor(blockType), blockType + " should take one second.");
        }
        assertEquals(2_000, miningDurationFor("Iron Ore"));
    }

    private long miningDurationFor(String blockType) {
        World world = new World("Test World", 3, 3);
        Player player = new Player("Alex", 0, 0, 1.0, world);
        world.addBlock(new Block(1, 1, blockType, 1, true));

        return new WorldInteractionController(world, player).getMiningDurationMillis(1, 1);
    }

    @Test
    void clickingBlockMinesItAndClickingEmptyCellPlacesSelectedBlock() {
        World world = new World("Test World", 4, 4);
        Player player = new Player("Alex", 0, 0, 1.0, world);
        Block stone = new Block(1, 0, "Stone", 3, true);
        world.addBlock(stone);
        WorldInteractionController controller = new WorldInteractionController(world, player);

        assertEquals("Mined Stone at (1, 0).", controller.clickCell(1, 0));
        assertNull(world.getBlock(1, 0));
        assertEquals("Cobblestone", player.getInventoryBlockType(1).orElseThrow());
        assertEquals(1, player.getInventoryBlockCount(1));

        assertEquals("Placed Cobblestone at (2, 0).", controller.clickCell(2, 0));
        assertEquals("Cobblestone", world.getBlock(2, 0).getBlockType());
        assertEquals(3, world.getBlock(2, 0).getHardness());
        assertEquals(0, player.getInventoryBlockCount(1));
    }

    @Test
    void rejectsPlacementOnEitherPlayerCellAndClickOutsideWorld() {
        World world = new World("Test World", 3, 4);
        Player player = new Player("Alex", 1, 1, 1.0, world);
        player.collectBlock(new Block(0, 0, "Dirt", 1, true));
        WorldInteractionController controller = new WorldInteractionController(world, player);

        assertThrows(IllegalStateException.class, () -> controller.clickCell(1, 1));
        assertThrows(IllegalStateException.class, () -> controller.clickCell(1, 2));
        assertEquals(1, player.getInventoryBlockCount(1));
        assertThrows(IndexOutOfBoundsException.class, () -> controller.clickCell(3, 0));
        assertThrows(IndexOutOfBoundsException.class, () -> controller.clickCell(-1, 0));
    }

    @Test
    void allowsMiningAndPlacementWithinFourBlocksButRejectsActionsBeyondReach() {
        World world = new World("Test World", 7, 5);
        Player player = new Player("Alex", 1, 1, 1.0, world);
        Block inRange = new Block(4, 1, "Stone", 1, true);
        Block outOfRange = new Block(5, 1, "Stone", 1, true);
        world.addBlock(inRange);
        world.addBlock(outOfRange);
        player.collectBlock(new Block(0, 0, "Dirt", 1, true));
        WorldInteractionController controller = new WorldInteractionController(world, player);

        assertEquals("Mined Stone at (4, 1).", controller.clickCell(4, 1));
        assertEquals(1, player.getInventoryBlockCount(1));
        assertThrows(IllegalStateException.class, () -> controller.clickCell(5, 1));
        assertEquals(outOfRange, world.getBlock(5, 1));

        assertEquals("Placed Dirt at (4, 2).", controller.clickCell(4, 2));
        assertEquals(0, player.getInventoryBlockCount(1));
        player.collectBlock(new Block(0, 0, "Dirt", 1, true));
        assertThrows(IllegalStateException.class, () -> controller.clickCell(5, 2));
        assertNull(world.getBlock(5, 2));
        assertEquals(1, player.getInventoryBlockCount(1));
    }

    @Test
    void placesFromSelectedSlotWithoutChangingOtherStacks() {
        World world = new World("Test World", 4, 4);
        Player player = new Player("Alex", 0, 0, 1.0, world);
        player.collectBlock(new Block(0, 0, "Dirt", 1, true));
        player.collectBlock(new Block(0, 0, "Stone", 3, true));
        player.selectInventorySlot(2);
        WorldInteractionController controller = new WorldInteractionController(world, player);

        assertEquals("Placed Stone at (2, 2).", controller.clickCell(2, 2));
        assertEquals("Stone", world.getBlock(2, 2).getBlockType());
        assertEquals(1, player.getInventoryBlockCount(1));
        assertEquals(0, player.getInventoryBlockCount(2));
    }

    @Test
    void failedMineOrPlacementLeavesWorldAndInventoryUnchanged() {
        World world = new World("Test World", 3, 3);
        Player player = new Player("Alex", 0, 0, 1.0, world);
        Block stone = new Block(1, 1, "Stone", 1, true);
        world.addBlock(stone);
        WorldInteractionController controller = new WorldInteractionController(world, player);

        assertThrows(IllegalStateException.class, () -> controller.clickCell(2, 2));
        player.collectBlock(new Block(0, 0, "Dirt", 1, true));
        for (int slot = 2; slot <= Player.INVENTORY_SLOT_COUNT; slot++) {
            player.collectBlock(new Block(0, 0, "Type" + slot, 1, true));
        }

        assertThrows(IllegalStateException.class, () -> controller.clickCell(1, 1));
        assertEquals(stone, world.getBlock(1, 1));
        assertEquals(Player.INVENTORY_SLOT_COUNT, player.getOccupiedInventorySlotCount());
    }
}
