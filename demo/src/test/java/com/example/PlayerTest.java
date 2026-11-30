package com.example;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class PlayerTest {
    @Test
    void movesAndJumpsWithinWorldAndStopsAtSolidBlocks() {
        World world = new World("Test World", 6, 5);
        world.addBlock(new Block(4, 2, "Stone", 1, true));
        world.addBlock(new Block(3, 0, "Stone", 1, true));
        Player player = new Player("Alex", 1, 2, 2.0, world);

        player.moveRight();
        assertEquals("Alex at (3, 2)", player.getPosition());

        player.jump();
        assertEquals("Alex at (3, 1)", player.getPosition());

        player.moveLeft();
        assertEquals("Alex at (1, 1)", player.getPosition());
        assertFalse(world.checkCollision(player));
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
        player.placeBlock(world, 2, 1);
        assertEquals("Dirt", world.getBlock(2, 1).getBlockType());

        player.collectBlock(new Block(0, 0, "Sand", 1, true));
        player.placeBlock(world, 3, 1);
        assertEquals("Dirt", world.getBlock(3, 1).getBlockType());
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
