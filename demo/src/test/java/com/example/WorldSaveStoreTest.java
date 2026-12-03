package com.example;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class WorldSaveStoreTest {
    @TempDir
    Path temporaryDirectory;

    @Test
    void hasNoSavedWorldBeforeTheFirstSave() throws IOException {
        WorldSaveStore store = new WorldSaveStore(temporaryDirectory.resolve("world.properties"));

        assertFalse(store.hasSavedWorld());
        assertTrue(store.load().isEmpty());
    }

    @Test
    void savesAndRestoresWorldPlayerAndInventoryState() throws IOException {
        Path saveFile = temporaryDirectory.resolve("saves").resolve("world.properties");
        WorldSaveStore store = new WorldSaveStore(saveFile);
        World world = new World("My,World", 5, 10);
        world.generateWorld();
        world.addBlock(new Block(4, 0, "Wood", 4, true));
        world.addBlock(new Block(3, 0, "Diamond", 2, true));
        world.addBlock(new Block(0, 0, "Door", 1, true));
        world.addBlock(new Block(0, 1, "Door", 1, true));
        world.addBlock(new Block(1, 0, "Iron", 1, true));

        Player player = new Player("Alex", 2, 1, 1.5, world);
        player.collectBlock(new Block(0, 0, "Dirt", 1, true));
        player.collectBlock(new Block(0, 0, "Dirt", 1, true));
        player.collectBlock(new Block(0, 0, "Sand,Red", 3, false));
        player.collectBlock(new Block(0, 0, "Stone", 2, true));
        player.collectBlock(new Block(0, 0, "Wood", 1, true));
        player.collectBlock(new Block(0, 0, "Diamond", 2, true));
        player.collectBlock(new Block(0, 0, "Door", 1, true));
        player.collectBlock(new Block(0, 0, "Cobblestone", 1, true));
        player.collectBlock(new Block(0, 0, "Iron", 1, true));
        for (int slot = 1; slot <= Player.HOTBAR_SLOT_COUNT; slot++) {
            player.collectBlock(new Block(0, 0, "Hotbar" + slot, 1, true));
        }
        player.collectBlock(new Block(0, 0, "Storage Block", 2, true));
        player.selectInventorySlot(2);
        player.moveRight();
        player.moveLeft();
        player.placeBlock(world, 3, 1);

        store.save(world, player);

        assertTrue(store.hasSavedWorld());
        WorldSaveStore.SavedGame savedGame = store.load().orElseThrow();
        World loadedWorld = savedGame.world();
        Player loadedPlayer = savedGame.player();

        assertEquals("My,World", loadedWorld.getWorldName());
        assertEquals(5, loadedWorld.getWidth());
        assertEquals(10, loadedWorld.getHeight());
        assertEquals("Grass", loadedWorld.getBlock(1, 5).getBlockType());
        assertEquals("Dirt", loadedWorld.getBlock(1, 6).getBlockType());
        assertTrue(java.util.List.of("Stone", "Coal")
                .contains(loadedWorld.getBlock(1, 7).getBlockType()));
        assertEquals("Wood Planks", loadedWorld.getBlock(4, 0).getBlockType());
        assertEquals(4, loadedWorld.getBlock(4, 0).getHardness());
        assertEquals("Leaves", loadedWorld.getBlock(3, 0).getBlockType());
        assertEquals(2, loadedWorld.getBlock(3, 0).getHardness());
        assertEquals("Door", loadedWorld.getBlock(0, 0).getBlockType());
        assertEquals("Door", loadedWorld.getBlock(0, 1).getBlockType());
        assertEquals("Glass", loadedWorld.getBlock(1, 0).getBlockType());
        assertEquals("Sand,Red", loadedWorld.getBlock(3, 1).getBlockType());
        assertEquals(3, loadedWorld.getBlock(3, 1).getHardness());
        assertFalse(loadedWorld.getBlock(3, 1).isSolid());

        assertEquals("Alex at (2, 1)", loadedPlayer.getPosition());
        assertEquals(Player.FacingDirection.LEFT, loadedPlayer.getFacingDirection());
        assertEquals(2, loadedPlayer.getSelectedInventorySlot());
        assertEquals(2, loadedPlayer.getInventoryBlockCount(1));
        assertEquals("Dirt", loadedPlayer.getInventoryBlockType(1).orElseThrow());
        assertEquals(0, loadedPlayer.getInventoryBlockCount(2));
        assertNull(loadedWorld.getBlock(4, 1));
        assertEquals(1, loadedPlayer.getInventoryBlockCount(3));
        assertEquals("Stone", loadedPlayer.getInventoryBlockType(3).orElseThrow());
        assertEquals("Wood Planks", loadedPlayer.getInventoryBlockType(4).orElseThrow());
        assertEquals("Leaves", loadedPlayer.getInventoryBlockType(5).orElseThrow());
        assertEquals("Cobblestone", loadedPlayer.getInventoryBlockType(7).orElseThrow());
        assertEquals("Glass", loadedPlayer.getInventoryBlockType(8).orElseThrow());
        assertEquals("Storage Block", loadedPlayer.getInventoryBlockType(18).orElseThrow());
        assertEquals("Door", loadedPlayer.getInventoryBlockType(6).orElseThrow());
    }

    @Test
    void rejectsUnsupportedSaveFormat() throws IOException {
        Path saveFile = temporaryDirectory.resolve("world.properties");
        Files.writeString(saveFile, "format.version=99\n");
        WorldSaveStore store = new WorldSaveStore(saveFile);

        assertThrows(IOException.class, store::load);
    }
}
