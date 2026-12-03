package com.example;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class WorldTest {
    @Test
    void generatesGrassDirtAndOneStoneLayer() {
        World world = new World("Test World", 3, 4);

        world.generateWorld();

        assertNull(world.getBlock(1, 0));
        assertEquals("Grass", world.getBlock(1, 1).getBlockType());
        assertEquals("Dirt", world.getBlock(1, 2).getBlockType());
        assertEquals("Stone", world.getBlock(1, 3).getBlockType());
    }

    @Test
    void generatesAsManyTerrainLayersAsSmallWorldCanHold() {
        World world = new World("Small World", 2, 3);

        world.generateWorld();

        assertEquals("Grass", world.getBlock(0, 0).getBlockType());
        assertEquals("Dirt", world.getBlock(0, 1).getBlockType());
        assertEquals("Stone", world.getBlock(0, 2).getBlockType());
    }

    @Test
    void addsAndRemovesBlocksAtValidPositions() {
        World world = new World("Test World", 3, 3);
        Block block = new Block(1, 1, "Stone", 2, true);

        world.addBlock(block);

        assertSame(block, world.getBlock(1, 1));
        assertThrows(IllegalStateException.class, () -> world.addBlock(block));

        world.removeBlock(1, 1);

        assertNull(world.getBlock(1, 1));
    }

    @Test
    void validatesCoordinatesAndCollision() {
        World world = new World("Test World", 3, 3);
        Player player = new Player("Alex", 1, 1, 1.0, world);
        Block block = new Block(1, 1, "Stone", 2, true);

        assertTrue(world.isValidPosition(0, 0));
        assertFalse(world.isValidPosition(3, 0));
        assertFalse(world.checkCollision(player));

        world.addBlock(block);
        assertTrue(world.checkCollision(player));
        world.removeBlock(1, 1);
        assertFalse(world.checkCollision(player));

        assertThrows(IndexOutOfBoundsException.class, () -> world.getBlock(-1, 0));
        assertThrows(IndexOutOfBoundsException.class, () -> world.removeBlock(3, 0));
        assertThrows(NullPointerException.class, () -> world.checkCollision(null));
    }

    @Test
    void detectsCollisionInEitherCellOfTwoBlockTallPlayer() {
        World world = new World("Test World", 3, 4);
        Player player = new Player("Alex", 1, 1, 1.0, world);

        assertFalse(world.checkCollision(player));
        world.addBlock(new Block(1, 2, "Stone", 1, true));

        assertTrue(world.checkCollision(player));
    }

    @Test
    void rejectsInvalidWorldConfiguration() {
        assertThrows(IllegalArgumentException.class, () -> new World("Test", 0, 1));
        assertThrows(IllegalArgumentException.class, () -> new World(" ", 1, 1));
        assertThrows(NullPointerException.class, () -> new World(null, 1, 1));
    }
}
