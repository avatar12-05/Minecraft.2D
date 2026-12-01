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
        World world = new World("My,World", 5, 4);
        world.generateWorld();

        Player player = new Player("Alex", 2, 1, 1.5, world);
        player.collectBlock(new Block(0, 0, "Dirt", 1, true));
        player.collectBlock(new Block(0, 0, "Dirt", 1, true));
        player.collectBlock(new Block(0, 0, "Sand,Red", 3, false));
        player.collectBlock(new Block(0, 0, "Stone", 2, true));
        player.selectInventorySlot(2);
        player.placeBlock(world, 3, 1);

        store.save(world, player);

        assertTrue(store.hasSavedWorld());
        WorldSaveStore.SavedGame savedGame = store.load().orElseThrow();
        World loadedWorld = savedGame.world();
        Player loadedPlayer = savedGame.player();

        assertEquals("My,World", loadedWorld.getWorldName());
        assertEquals(5, loadedWorld.getWidth());
        assertEquals(4, loadedWorld.getHeight());
        assertEquals("Grass", loadedWorld.getBlock(1, 2).getBlockType());
        assertEquals("Sand,Red", loadedWorld.getBlock(3, 1).getBlockType());
        assertEquals(3, loadedWorld.getBlock(3, 1).getHardness());
        assertFalse(loadedWorld.getBlock(3, 1).isSolid());

        assertEquals("Alex at (2, 1)", loadedPlayer.getPosition());
        assertEquals(2, loadedPlayer.getSelectedInventorySlot());
        assertEquals(2, loadedPlayer.getInventoryBlockCount(1));
        assertEquals("Dirt", loadedPlayer.getInventoryBlockType(1).orElseThrow());
        assertEquals(0, loadedPlayer.getInventoryBlockCount(2));
        assertNull(loadedWorld.getBlock(4, 1));
        assertEquals(1, loadedPlayer.getInventoryBlockCount(3));
        assertEquals("Stone", loadedPlayer.getInventoryBlockType(3).orElseThrow());
    }

    @Test
    void rejectsUnsupportedSaveFormat() throws IOException {
        Path saveFile = temporaryDirectory.resolve("world.properties");
        Files.writeString(saveFile, "format.version=99\n");
        WorldSaveStore store = new WorldSaveStore(saveFile);

        assertThrows(IOException.class, store::load);
    }
}
