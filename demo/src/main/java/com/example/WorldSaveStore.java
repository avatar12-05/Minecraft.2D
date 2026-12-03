package com.example;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Base64;
import java.util.Objects;
import java.util.Optional;
import java.util.Properties;

/**
 * Saves and restores the most recent world and player state in a local properties file.
 */
public final class WorldSaveStore {
    private static final String FORMAT_VERSION = "1";
    private static final String BLOCK_COUNT_KEY = "world.block.count";

    private final Path saveFile;

    /**
     * Creates a save store for the specified file.
     *
     * @param saveFile file used to store the saved world
     * @throws NullPointerException if {@code saveFile} is {@code null}
     */
    public WorldSaveStore(Path saveFile) {
        this.saveFile = Objects.requireNonNull(saveFile, "saveFile").toAbsolutePath().normalize();
    }

    /**
     * Indicates whether a saved world file exists.
     *
     * @return {@code true} if the save file exists
     */
    public boolean hasSavedWorld() {
        return Files.isRegularFile(saveFile);
    }

    /**
     * Writes the world, player position, and inventory to the save file.
     *
     * @param world world to save
     * @param player player state to save
     * @throws IOException if the file cannot be written
     * @throws NullPointerException if either argument is {@code null}
     */
    public void save(World world, Player player) throws IOException {
        Objects.requireNonNull(world, "world");
        Objects.requireNonNull(player, "player");

        Properties properties = new Properties();
        properties.setProperty("format.version", FORMAT_VERSION);
        properties.setProperty("world.name", encode(world.getWorldName()));
        properties.setProperty("world.width", Integer.toString(world.getWidth()));
        properties.setProperty("world.height", Integer.toString(world.getHeight()));

        int blockIndex = 0;
        for (int y = 0; y < world.getHeight(); y++) {
            for (int x = 0; x < world.getWidth(); x++) {
                Block block = world.getBlock(x, y);
                if (block != null) {
                    properties.setProperty("world.block." + blockIndex++,
                            serializeBlock(block, 1));
                }
            }
        }
        properties.setProperty(BLOCK_COUNT_KEY, Integer.toString(blockIndex));

        properties.setProperty("player.name", encode(player.getPlayerName()));
        properties.setProperty("player.x", Integer.toString(player.getXPosition()));
        properties.setProperty("player.y", Integer.toString(player.getYPosition()));
        properties.setProperty("player.speed", Double.toString(player.getMovementSpeed()));
        properties.setProperty("player.facing", player.getFacingDirection().name());
        properties.setProperty("player.selected.slot", Integer.toString(player.getSelectedInventorySlot()));
        for (int slot = 1; slot <= Player.INVENTORY_SLOT_COUNT; slot++) {
            int count = player.getInventoryBlockCount(slot);
            if (count > 0) {
                Block block = player.getInventoryBlock(slot).orElseThrow();
                properties.setProperty("player.inventory." + slot, serializeBlock(block, count));
            }
        }

        Files.createDirectories(saveFile.getParent());
        try (OutputStream output = Files.newOutputStream(saveFile)) {
            properties.store(output, "Minecraft.2D saved world");
        }
    }

    /**
     * Loads the saved world and player, if a save file exists.
     *
     * @return the saved game, or an empty optional if there is no save file
     * @throws IOException if the file cannot be read or contains invalid save data
     */
    public Optional<SavedGame> load() throws IOException {
        if (!hasSavedWorld()) {
            return Optional.empty();
        }

        Properties properties = new Properties();
        try (InputStream input = Files.newInputStream(saveFile)) {
            try {
                properties.load(input);
            } catch (IllegalArgumentException exception) {
                throw new IOException("The saved world file is malformed.", exception);
            }
        }

        if (!FORMAT_VERSION.equals(requiredProperty(properties, "format.version"))) {
            throw new IOException("The saved world uses an unsupported format.");
        }

        World world;
        try {
            world = new World(
                    decode(requiredProperty(properties, "world.name")),
                    readInteger(properties, "world.width"),
                    readInteger(properties, "world.height"));
        } catch (IllegalArgumentException exception) {
            throw new IOException("The saved world metadata is invalid.", exception);
        }

        int blockCount = readInteger(properties, BLOCK_COUNT_KEY);
        if (blockCount < 0) {
            throw new IOException("The saved world has an invalid block count.");
        }
        for (int index = 0; index < blockCount; index++) {
            Block block = parseBlock(requiredProperty(properties, "world.block." + index), index);
            int x = block.getXPosition();
            int y = block.getYPosition();
            if (!world.isValidPosition(x, y) || world.getBlock(x, y) != null) {
                throw new IOException("The saved world contains an invalid block position.");
            }
            world.addBlock(block);
        }

        Player player;
        try {
            player = new Player(
                    decode(requiredProperty(properties, "player.name")),
                    readInteger(properties, "player.x"),
                    readInteger(properties, "player.y"),
                    readDouble(properties, "player.speed"),
                    world);
        } catch (IllegalArgumentException exception) {
            throw new IOException("The saved player data is invalid.", exception);
        }

        String savedFacing = properties.getProperty("player.facing");
        if (savedFacing != null) {
            try {
                player.restoreFacingDirection(Player.FacingDirection.valueOf(savedFacing));
            } catch (IllegalArgumentException exception) {
                throw new IOException("The saved player facing direction is invalid.", exception);
            }
        }

        for (int slot = 1; slot <= Player.INVENTORY_SLOT_COUNT; slot++) {
            String savedStack = properties.getProperty("player.inventory." + slot);
            if (savedStack != null) {
                Block block = parseBlock(savedStack, slot);
                try {
                    player.restoreInventoryStack(slot, block, readStackCount(savedStack, slot));
                } catch (IllegalArgumentException exception) {
                    throw new IOException("The saved inventory is invalid.", exception);
                }
            }
        }

        try {
            player.selectInventorySlot(readInteger(properties, "player.selected.slot"));
        } catch (IllegalArgumentException exception) {
            throw new IOException("The saved selected slot is invalid.", exception);
        }
        return Optional.of(new SavedGame(world, player));
    }

    private static String serializeBlock(Block block, int count) {
        return block.getXPosition() + "," + block.getYPosition() + ","
                + encode(block.getBlockType()) + "," + block.getHardness() + ","
                + block.isSolid() + "," + count;
    }

    private static Block parseBlock(String serialized, int recordNumber) throws IOException {
        String[] parts = serialized.split(",", -1);
        if (parts.length != 6) {
            throw new IOException("Saved block record " + recordNumber + " is malformed.");
        }
        try {
            String blockType = decode(parts[2]);
            if ("wood".equalsIgnoreCase(blockType)) {
                blockType = "Wood Planks";
            } else if ("diamond".equalsIgnoreCase(blockType)) {
                blockType = "Leaves";
            } else if ("iron".equalsIgnoreCase(blockType)) {
                blockType = "Glass";
            }
            return new Block(
                    Integer.parseInt(parts[0]),
                    Integer.parseInt(parts[1]),
                    blockType,
                    Integer.parseInt(parts[3]),
                    parseBoolean(parts[4]));
        } catch (IllegalArgumentException exception) {
            throw new IOException("Saved block record " + recordNumber + " is invalid.", exception);
        }
    }

    private static int readStackCount(String serialized, int slot) throws IOException {
        String[] parts = serialized.split(",", -1);
        try {
            int count = Integer.parseInt(parts[5]);
            if (count < 1 || count > Player.MAX_STACK_SIZE) {
                throw new NumberFormatException("Stack count is outside its valid range.");
            }
            return count;
        } catch (NumberFormatException exception) {
            throw new IOException("Saved inventory slot " + slot + " has an invalid stack count.", exception);
        }
    }

    private static int readInteger(Properties properties, String key) throws IOException {
        try {
            return Integer.parseInt(requiredProperty(properties, key));
        } catch (NumberFormatException exception) {
            throw new IOException("Saved property " + key + " is not an integer.", exception);
        }
    }

    private static double readDouble(Properties properties, String key) throws IOException {
        try {
            return Double.parseDouble(requiredProperty(properties, key));
        } catch (NumberFormatException exception) {
            throw new IOException("Saved property " + key + " is not a number.", exception);
        }
    }

    private static String requiredProperty(Properties properties, String key) throws IOException {
        String value = properties.getProperty(key);
        if (value == null) {
            throw new IOException("Saved world is missing property " + key + ".");
        }
        return value;
    }

    private static String encode(String value) {
        return Base64.getUrlEncoder().withoutPadding()
                .encodeToString(value.getBytes(StandardCharsets.UTF_8));
    }

    private static String decode(String value) throws IOException {
        try {
            return new String(Base64.getUrlDecoder().decode(value), StandardCharsets.UTF_8);
        } catch (IllegalArgumentException exception) {
            throw new IOException("Saved text data is malformed.", exception);
        }
    }

    private static boolean parseBoolean(String value) throws IOException {
        if ("true".equals(value)) {
            return true;
        }
        if ("false".equals(value)) {
            return false;
        }
        throw new IOException("Saved block solidity must be true or false.");
    }

    /**
     * A loaded world and its associated player.
     *
     * @param world loaded world
     * @param player loaded player
     */
    public record SavedGame(World world, Player player) {
        /**
         * Creates a loaded game after validating its components.
         *
         * @param world loaded world
         * @param player loaded player
         */
        public SavedGame {
            Objects.requireNonNull(world, "world");
            Objects.requireNonNull(player, "player");
        }
    }
}
