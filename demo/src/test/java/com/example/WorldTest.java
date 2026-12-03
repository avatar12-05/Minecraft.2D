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
    void generatesGrassDirtAndThreeStoneOrCoalLayers() {
        World world = new World("Test World", 3, 4);

        world.generateWorld();

        assertEquals("Grass", world.getBlock(1, 0).getBlockType());
        assertEquals("Dirt", world.getBlock(1, 1).getBlockType());
        assertEquals("Stone", world.getBlock(1, 2).getBlockType());
        assertTrue(java.util.List.of("Stone", "Coal").contains(world.getBlock(1, 3).getBlockType()));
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
    void generatesCoalAtApproximatelyTwentyPercentOfStoneLayer() {
        World world = new World("Large Test World", 1_000, 6);

        world.generateWorld();

        int coalCount = 0;
        int stoneCount = 0;
        for (int x = 0; x < world.getWidth(); x++) {
            assertEquals("Stone", world.getBlock(x, 3).getBlockType());
            for (int y = 4; y < 6; y++) {
                String type = world.getBlock(x, y).getBlockType();
                if ("Coal".equals(type)) {
                    coalCount++;
                } else if ("Stone".equals(type)) {
                    stoneCount++;
                }
            }
        }

        assertEquals(world.getWidth() * 2, coalCount + stoneCount);
        assertTrue(coalCount >= 350 && coalCount <= 450, "Coal should average about 20% in the bottom two rows.");
    }

    @Test
    void generatesSmallFloatingAndRoofAttachedCloudsAboveTerrain() {
        World world = new World("Cloud World", 40, 20);

        world.generateWorld();

        assertEquals("White", world.getBlock(4, 0).getBlockType());
        assertEquals("White", world.getBlock(14, 6).getBlockType());
        assertEquals("White", world.getBlock(24, 0).getBlockType());
        assertEquals("White", world.getBlock(34, 9).getBlockType());
        assertNull(world.getBlock(14, 0));
        assertNull(world.getBlock(1, 14));
        assertEquals("Grass", world.getBlock(1, 15).getBlockType());
    }

    @Test
    void generatesShortWideHillsWithBroadTopsAndGentleSlopes() {
        World world = new World("Hilly World", 40, 20);

        world.generateWorld();

        assertEquals("Grass", world.getBlock(12, 13).getBlockType());
        assertEquals("Grass", world.getBlock(13, 13).getBlockType());
        assertEquals("Grass", world.getBlock(18, 13).getBlockType());
        assertEquals("Grass", world.getBlock(23, 13).getBlockType());
        assertEquals("Dirt", world.getBlock(13, 14).getBlockType());
        assertEquals("Stone", world.getBlock(13, 15).getBlockType());
        assertEquals("Grass", world.getBlock(7, 14).getBlockType());
        assertEquals("Grass", world.getBlock(19, 14).getBlockType());
        assertEquals("Grass", world.getBlock(1, 15).getBlockType());
        for (int x = 0; x < world.getWidth(); x++) {
            for (int y = 0; y < world.getHeight() - 2; y++) {
                Block block = world.getBlock(x, y);
                assertFalse(block != null && "Coal".equals(block.getBlockType()));
            }
        }
    }

    @Test
    void generatesTreesWithLeafCanopiesAndWoodTrunks() {
        World world = new World("Tree World", 40, 20);

        world.generateWorld();

        int leafCount = 0;
        int trunkCount = 0;
        for (int x = 0; x < world.getWidth(); x++) {
            for (int y = 0; y < world.getHeight(); y++) {
                Block block = world.getBlock(x, y);
                if (block == null) {
                    continue;
                }
                if ("Leaves".equals(block.getBlockType())) {
                    leafCount++;
                } else if ("Striped Wood".equals(block.getBlockType())) {
                    trunkCount++;
                }
            }
        }
        assertTrue(leafCount > 0);
        assertTrue(trunkCount >= 2);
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
