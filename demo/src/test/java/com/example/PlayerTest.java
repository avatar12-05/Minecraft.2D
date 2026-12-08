package com.example;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class PlayerTest {
    @Test
    void facingDirectionTracksHorizontalMovementAndJump() {
        World world = new World("Test World", 3, 3);
        world.addBlock(new Block(2, 1, "Stone", 1, true));
        Player player = new Player("Alex", 1, 1, 1.0, world);

        assertEquals(Player.FacingDirection.FRONT, player.getFacingDirection());

        player.moveRight();
        assertEquals(Player.FacingDirection.RIGHT, player.getFacingDirection());
        assertEquals("Alex at (1, 1)", player.getPosition());

        player.moveLeft();
        assertEquals(Player.FacingDirection.LEFT, player.getFacingDirection());
        assertEquals("Alex at (0, 1)", player.getPosition());

        player.jump();
        assertEquals(Player.FacingDirection.BACK, player.getFacingDirection());
        assertEquals("Alex at (0, 0)", player.getPosition());
    }

    @Test
    void jumpRaisesPlayerOneBlockThenGravityReturnsThemToGround() {
        World world = new World("Test World", 6, 8);
        world.addBlock(new Block(1, 7, "Stone", 1, true));
        Player player = new Player("Alex", 1, 5, 1.0, world);

        player.jump();

        assertEquals("Alex at (1, 4)", player.getPosition());
        assertFalse(player.updatePhysics());
        assertEquals("Alex at (1, 4)", player.getPosition());
        assertTrue(player.updatePhysics());
        assertEquals("Alex at (1, 5)", player.getPosition());
        assertFalse(player.updatePhysics());
        assertEquals("Alex at (1, 5)", player.getPosition());
    }

    @Test
    void gravityDropsPlayerUntilItReachesSolidGround() {
        World world = new World("Test World", 3, 8);
        world.addBlock(new Block(1, 7, "Stone", 1, true));
        Player player = new Player("Alex", 1, 1, 1.0, world);

        assertTrue(player.updatePhysics());
        assertEquals("Alex at (1, 2)", player.getPosition());
        assertTrue(player.updatePhysics());
        assertEquals("Alex at (1, 3)", player.getPosition());
        assertTrue(player.updatePhysics());
        assertEquals("Alex at (1, 4)", player.getPosition());
        assertTrue(player.updatePhysics());
        assertEquals("Alex at (1, 5)", player.getPosition());
        assertFalse(player.updatePhysics());
        assertEquals("Alex at (1, 5)", player.getPosition());
    }

    @Test
    void breakingAndCollectingBlocksAllowsPlacement() {
        World world = new World("Test World", 5, 5);
        Player player = new Player("Alex", 0, 0, 1.0, world);
        Block mined = new Block(1, 1, "Stone", 2, true);
        world.addBlock(mined);

        player.breakBlock(mined);

        assertFalse(mined.isSolid());
        assertNull(world.getBlock(1, 1));
        assertEquals("Cobblestone", player.getInventoryBlockType(1).orElseThrow());
        player.placeBlock(world, 2, 1);
        assertEquals("Cobblestone", world.getBlock(2, 1).getBlockType());
        assertEquals(2, world.getBlock(2, 1).getHardness());

        player.collectBlock(new Block(0, 0, "Sand", 1, true));
        player.placeBlock(world, 3, 1);
        assertEquals("Sand", world.getBlock(3, 1).getBlockType());
    }

    @Test
    void breakingGrassDropsDirtInsteadOfGrass() {
        World world = new World("Test World", 4, 4);
        Player player = new Player("Alex", 0, 0, 1.0, world);
        Block grass = new Block(1, 1, "Grass", 1, true);
        world.addBlock(grass);

        player.breakBlock(grass);

        assertNull(world.getBlock(1, 1));
        assertEquals("Dirt", player.getInventoryBlockType(1).orElseThrow());
        assertEquals(1, player.getInventoryBlockCount(1));
    }

    @Test
    void bedrockCannotBeBrokenOrAddedToInventory() {
        World world = new World("Bedrock World", 3, 3);
        Player player = new Player("Alex", 0, 0, 1.0, world);
        Block bedrock = new Block(1, 1, "Bedrock", 1, true);
        world.addBlock(bedrock);

        assertThrows(IllegalStateException.class, () -> player.breakBlock(bedrock));
        assertThrows(IllegalArgumentException.class, () -> player.collectBlock(bedrock));
        assertThrows(IllegalArgumentException.class, () -> player.restoreInventoryStack(1, bedrock, 1));
        assertThrows(IllegalStateException.class, bedrock::breakBlock);

        assertSame(bedrock, world.getBlock(1, 1));
        assertTrue(bedrock.isSolid());
        assertEquals(0, player.getOccupiedInventorySlotCount());
    }

    @Test
    void cloudBlocksCannotBeBrokenOrAddedToInventory() {
        World world = new World("Cloud World", 3, 3);
        Player player = new Player("Alex", 0, 0, 1.0, world);
        Block cloud = new Block(1, 1, "White", 1, true);
        world.addBlock(cloud);

        assertThrows(IllegalStateException.class, () -> player.breakBlock(cloud));
        assertThrows(IllegalArgumentException.class, () -> player.collectBlock(cloud));
        assertThrows(IllegalArgumentException.class, () -> player.restoreInventoryStack(1, cloud, 1));
        assertThrows(IllegalStateException.class, cloud::breakBlock);

        assertSame(cloud, world.getBlock(1, 1));
        assertTrue(cloud.isSolid());
        assertEquals(0, player.getOccupiedInventorySlotCount());
    }

    @Test
    void leavesDecayFiveSecondsAfterTheirTreeTrunkIsBroken() {
        World world = new World("Tree World", 8, 8);
        Player player = new Player("Alex", 0, 0, 1.0, world);
        Block trunk = new Block(4, 3, "Striped Wood", 1, true);
        Block[] nearbyLeaves = {
            new Block(2, 2, "Leaves", 1, true),
            new Block(3, 2, "Leaves", 1, true),
            new Block(4, 2, "Leaves", 1, true),
            new Block(5, 2, "Leaves", 1, true),
            new Block(6, 2, "Leaves", 1, true)
        };
        Block distantLeaf = new Block(7, 2, "Leaves", 1, true);
        world.addBlock(trunk);
        for (Block leaf : nearbyLeaves) {
            world.addBlock(leaf);
        }
        world.addBlock(distantLeaf);

        player.breakBlock(trunk);

        assertSame(nearbyLeaves[1], world.getBlock(3, 2));
        assertFalse(world.updateLeafDecay(System.nanoTime() + 4_000_000_000L));
        assertSame(nearbyLeaves[2], world.getBlock(4, 2));
        long decayTime = System.nanoTime() + 6_000_000_000L;
        assertTrue(world.updateLeafDecay(decayTime));
        int remainingLeaves = 0;
        for (int x = 2; x <= 6; x++) {
            if (world.getBlock(x, 2) != null) {
                remainingLeaves++;
            }
        }
        assertTrue(remainingLeaves >= 3 && remainingLeaves <= 4);
        for (int tick = 1; tick <= 4; tick++) {
            world.updateLeafDecay(decayTime + tick * 200_000_000L);
        }
        for (int x = 2; x <= 6; x++) {
            assertNull(world.getBlock(x, 2));
        }
        assertSame(distantLeaf, world.getBlock(7, 2));
    }

    @Test
    void inventoryStacksMatchingBlocksAndConsumesOnePerPlacement() {
        World world = new World("Test World", 5, 5);
        Player player = new Player("Alex", 0, 0, 1.0, world);

        player.collectBlock(new Block(0, 0, "Stone", 2, true));
        player.collectBlock(new Block(0, 0, "Stone", 2, true));
        player.collectBlock(new Block(0, 0, "Sand", 1, true));

        assertEquals(2, player.getOccupiedInventorySlotCount());
        assertEquals(2, player.getInventoryBlockCount(1));
        assertEquals("Stone", player.getInventoryBlockType(1).orElseThrow());

        player.placeBlock(world, 1, 1);
        assertEquals(1, player.getInventoryBlockCount(1));
        player.placeBlock(world, 2, 1);

        assertEquals("Stone", world.getBlock(1, 1).getBlockType());
        assertEquals("Stone", world.getBlock(2, 1).getBlockType());
        assertEquals(1, player.getInventoryBlockCount(2));

        player.selectInventorySlot(2);
        player.placeBlock(world, 3, 1);
        assertEquals("Sand", world.getBlock(3, 1).getBlockType());
        assertEquals(0, player.getOccupiedInventorySlotCount());
        assertThrows(IllegalStateException.class, () -> player.placeBlock(world, 4, 1));
    }

    @Test
    void failedPlacementDoesNotConsumeInventory() {
        World world = new World("Test World", 3, 3);
        Player player = new Player("Alex", 0, 0, 1.0, world);
        world.addBlock(new Block(1, 1, "Stone", 1, true));
        player.collectBlock(new Block(0, 0, "Dirt", 2, false));

        assertThrows(IllegalStateException.class, () -> player.placeBlock(world, 1, 1));

        player.placeBlock(world, 2, 1);
        assertEquals("Dirt", world.getBlock(2, 1).getBlockType());
        assertEquals(2, world.getBlock(2, 1).getHardness());
        assertFalse(world.getBlock(2, 1).isSolid());
        assertThrows(IllegalStateException.class, () -> player.placeBlock(world, 2, 2));
    }

    @Test
    void inventoryUsesThirtySixSlotsAndRejectsAnUnstorableBlockWithoutBreakingIt() {
        World world = new World("Test World", 40, 4);
        Player player = new Player("Alex", 0, 0, 1.0, world);
        for (int i = 1; i <= Player.INVENTORY_SLOT_COUNT; i++) {
            player.collectBlock(new Block(0, 0, "Type" + i, 1, true));
        }
        Block thirtySeventhType = new Block(38, 1, "Type37", 1, true);
        world.addBlock(thirtySeventhType);

        assertEquals(Player.INVENTORY_SLOT_COUNT, player.getOccupiedInventorySlotCount());
        assertThrows(IllegalStateException.class, () -> player.collectBlock(thirtySeventhType));
        assertThrows(IllegalStateException.class, () -> player.breakBlock(thirtySeventhType));
        assertSame(thirtySeventhType, world.getBlock(38, 1));
        assertTrue(thirtySeventhType.isSolid());

        for (int slot = 1; slot <= Player.HOTBAR_SLOT_COUNT; slot++) {
            player.selectInventorySlot(slot);
            assertEquals(slot, player.getSelectedInventorySlot());
            assertEquals("Type" + slot, player.getInventoryBlockType(slot).orElseThrow());
        }
        assertThrows(IllegalArgumentException.class, () -> player.selectInventorySlot(0));
        assertThrows(IllegalArgumentException.class, () -> player.selectInventorySlot(10));
        assertThrows(IllegalArgumentException.class, () -> player.getInventoryBlockType(0));
        assertEquals("Type36", player.getInventoryBlockType(36).orElseThrow());
        assertThrows(IllegalArgumentException.class, () -> player.getInventoryBlockType(37));
    }

    @Test
    void swapsStorageAndHotbarStacksWithoutChangingStackCounts() {
        World world = new World("Test World", 2, 2);
        Player player = new Player("Alex", 0, 0, 1.0, world);
        for (int i = 1; i <= Player.HOTBAR_SLOT_COUNT; i++) {
            player.collectBlock(new Block(0, 0, "Type" + i, 1, true));
        }
        player.collectBlock(new Block(0, 0, "Storage Type", 2, true));

        assertEquals("Type1", player.getInventoryBlockType(1).orElseThrow());
        assertEquals("Storage Type", player.getInventoryBlockType(10).orElseThrow());
        player.swapInventorySlots(1, 10);

        assertEquals("Storage Type", player.getInventoryBlockType(1).orElseThrow());
        assertEquals("Type1", player.getInventoryBlockType(10).orElseThrow());
        assertEquals(1, player.getInventoryBlockCount(1));
        assertEquals(1, player.getInventoryBlockCount(10));
        assertThrows(IllegalArgumentException.class, () -> player.swapInventorySlots(0, 1));
    }

    @Test
    void storageSlotsAlsoSupportStacksOfSixtyFour() {
        World world = new World("Test World", 2, 2);
        Player player = new Player("Alex", 0, 0, 1.0, world);
        for (int i = 1; i <= Player.HOTBAR_SLOT_COUNT; i++) {
            player.collectBlock(new Block(0, 0, "Type" + i, 1, true));
        }
        for (int i = 0; i < Player.MAX_STACK_SIZE; i++) {
            player.collectBlock(new Block(0, 0, "Storage Type", 1, true));
        }

        assertEquals("Storage Type", player.getInventoryBlockType(10).orElseThrow());
        assertEquals(Player.MAX_STACK_SIZE, player.getInventoryBlockCount(10));
    }

    @Test
    void doorPlacementUsesTwoCellsAndMiningEitherHalfReturnsOneDoor() {
        World world = new World("Test World", 5, 5);
        Player player = new Player("Alex", 0, 0, 1.0, world);
        player.collectBlock(new Block(0, 0, "Door", 1, true));

        player.placeBlock(world, 2, 1);

        assertEquals("Door", world.getBlock(2, 1).getBlockType());
        assertEquals("Door", world.getBlock(2, 2).getBlockType());
        assertEquals(0, player.getInventoryBlockCount(1));

        WorldInteractionController controller = new WorldInteractionController(world, player);
        assertEquals("Mined Door at (2, 2).", controller.clickCell(2, 2));
        assertNull(world.getBlock(2, 1));
        assertNull(world.getBlock(2, 2));
        assertEquals(1, player.getInventoryBlockCount(1));
    }

    @Test
    void doorPlacementRequiresBothCellsToBeAvailable() {
        World world = new World("Test World", 3, 3);
        Player player = new Player("Alex", 0, 0, 1.0, world);
        player.collectBlock(new Block(0, 0, "Door", 1, true));
        world.addBlock(new Block(1, 2, "Stone", 1, true));

        assertThrows(IllegalStateException.class, () -> player.placeBlock(world, 1, 1));
        assertNull(world.getBlock(1, 1));
        assertEquals(1, player.getInventoryBlockCount(1));
        assertThrows(IndexOutOfBoundsException.class, () -> player.placeBlock(world, 2, 2));
        assertEquals(1, player.getInventoryBlockCount(1));
    }

    @Test
    void fullStacksContinueIntoAnAvailableSlot() {
        World world = new World("Test World", 2, 2);
        Player player = new Player("Alex", 0, 0, 1.0, world);

        for (int i = 0; i <= Player.MAX_STACK_SIZE; i++) {
            player.collectBlock(new Block(0, 0, "Stone", 1, true));
        }

        assertEquals(Player.MAX_STACK_SIZE, player.getInventoryBlockCount(1));
        assertEquals(1, player.getInventoryBlockCount(2));
        assertEquals(2, player.getOccupiedInventorySlotCount());
    }

    @Test
    void everyInventoryBlockTypeCanStackToSixtyFour() {
        World world = new World("Test World", 2, 2);
        Player player = new Player("Alex", 0, 0, 1.0, world);
        String[] blockTypes = {
            "Dirt", "Stone", "Grass", "Sand", "Wood Planks",
            "Coal", "Iron Ore", "Glass", "Striped Wood", "Leaves", "Door", "Cobblestone"
        };

        for (String blockType : blockTypes) {
            for (int count = 0; count < Player.MAX_STACK_SIZE; count++) {
                player.collectBlock(new Block(0, 0, blockType, 1, true));
            }
        }

        assertEquals(blockTypes.length, player.getOccupiedInventorySlotCount());
        for (int slot = 1; slot <= blockTypes.length; slot++) {
            assertEquals(blockTypes[slot - 1], player.getInventoryBlockType(slot).orElseThrow());
            assertEquals(Player.MAX_STACK_SIZE, player.getInventoryBlockCount(slot));
        }
    }

    @Test
    void rejectsInvalidMovementInventoryAndBlockOperations() {
        World world = new World("Test World", 3, 3);
        World otherWorld = new World("Other World", 3, 3);
        Player player = new Player("Alex", 1, 1, 1.0, world);
        Block solid = new Block(1, 1, "Stone", 1, true);
        world.addBlock(solid);

        assertThrows(IllegalStateException.class, () -> player.placeBlock(world, 0, 0));
        assertThrows(IllegalArgumentException.class, () -> player.placeBlock(otherWorld, 0, 0));
        assertThrows(IndexOutOfBoundsException.class, () -> player.placeBlock(world, 3, 0));
        player.collectBlock(solid);
        assertThrows(IllegalStateException.class, () -> player.placeBlock(world, 1, 1));
        assertThrows(IllegalArgumentException.class, () -> player.breakBlock(new Block(2, 2, "Stone", 1, true)));
        assertThrows(NullPointerException.class, () -> player.collectBlock(null));
        assertThrows(NullPointerException.class, () -> player.breakBlock(null));

        Player atEdge = new Player("Edge", 0, 0, 1.0, world);
        atEdge.moveLeft();
        atEdge.jump();
        assertEquals("Edge at (0, 0)", atEdge.getPosition());
    }

    @Test
    void rejectsInvalidPlayerConfiguration() {
        World world = new World("Test World", 2, 2);

        assertThrows(IllegalArgumentException.class, () -> new Player(" ", 0, 0, 1.0, world));
        assertThrows(IllegalArgumentException.class, () -> new Player("Alex", 2, 0, 1.0, world));
        assertThrows(IllegalArgumentException.class, () -> new Player("Alex", 0, 0, 0.0, world));
        assertThrows(IllegalArgumentException.class, () -> new Player("Alex", 0, 0, Double.NaN, world));
        assertThrows(NullPointerException.class, () -> new Player("Alex", 0, 0, 1.0, null));
    }
}
