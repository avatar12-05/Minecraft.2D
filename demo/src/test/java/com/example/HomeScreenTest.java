package com.example;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Path;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class HomeScreenTest {
    @TempDir
    Path temporaryDirectory;

    @Test
    void savedWorldChoiceLoadsTheMostRecentlySavedWorld() throws IOException {
        WorldSaveStore saveStore = new WorldSaveStore(
                temporaryDirectory.resolve("saved-world.properties"));

        World firstWorld = new World("First World", 4, 4);
        Player firstPlayer = new Player("Alex", 0, 0, 1.0, firstWorld);
        saveStore.save(firstWorld, firstPlayer);

        World latestWorld = new World("Latest World", 6, 5);
        latestWorld.generateWorld();
        Player latestPlayer = new Player("Steve", 2, 1, 1.5, latestWorld);
        saveStore.save(latestWorld, latestPlayer);

        assertTrue(saveStore.hasSavedWorld());
        WorldSaveStore.SavedGame loadedGame = saveStore.load().orElseThrow();

        assertEquals("Latest World", loadedGame.world().getWorldName());
        assertEquals(6, loadedGame.world().getWidth());
        assertEquals("Steve at (2, 1)", loadedGame.player().getPosition());
    }
}
