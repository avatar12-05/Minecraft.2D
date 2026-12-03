package com.example;

import java.util.Objects;

/**
 * A rectangular grid containing blocks.
 */
public class World {
    private final String worldName;
    private final int width;
    private final int height;
    private final Block[][] blocks;

    /**
     * Creates an empty world with the given name and dimensions.
     *
     * @param worldName non-blank world name
     * @param width number of horizontal cells
     * @param height number of vertical cells
     * @throws IllegalArgumentException if the name is blank or a dimension is not positive
     * @throws NullPointerException if {@code worldName} is {@code null}
     */
    public World(String worldName, int width, int height) {
        this.worldName = Objects.requireNonNull(worldName, "worldName");
        if (worldName.isBlank()) {
            throw new IllegalArgumentException("World name must not be blank.");
        }
        if (width < 1 || height < 1) {
            throw new IllegalArgumentException("World dimensions must be positive.");
        }
        this.width = width;
        this.height = height;
        this.blocks = new Block[width][height];
    }

    /**
     * Returns this world's name.
     *
     * @return the world name
     */
    public String getWorldName() {
        return worldName;
    }

    /**
     * Returns this world's horizontal dimension.
     *
     * @return the width in cells
     */
    public int getWidth() {
        return width;
    }

    /**
     * Returns this world's vertical dimension.
     *
     * @return the height in cells
     */
    public int getHeight() {
        return height;
    }

    /**
     * Generates a grass surface, a dirt layer, and one stone layer beneath it.
     */
    public void generateWorld() {
        int groundDepth = Math.min(3, height);
        for (int x = 0; x < width; x++) {
            for (int depth = 0; depth < groundDepth; depth++) {
                int y = height - groundDepth + depth;
                String type = switch (depth) {
                    case 0 -> "Grass";
                    case 1 -> "Dirt";
                    default -> "Stone";
                };
                blocks[x][y] = new Block(x, y, type, 1, true);
            }
        }
    }

    /**
     * Returns the block at the given position, or {@code null} if the cell is empty.
     *
     * @param x horizontal world coordinate
     * @param y vertical world coordinate
     * @return the block at the position, or {@code null}
     * @throws IndexOutOfBoundsException if the position is outside this world
     */
    public Block getBlock(int x, int y) {
        requireValidPosition(x, y);
        return blocks[x][y];
    }

    /**
     * Adds a block to its own coordinates in this world.
     *
     * @param block block to add
     * @throws NullPointerException if {@code block} is {@code null}
     * @throws IndexOutOfBoundsException if the block's position is outside this world
     * @throws IllegalStateException if the target cell is already occupied
     */
    public void addBlock(Block block) {
        Objects.requireNonNull(block, "block");
        int x = block.getXPosition();
        int y = block.getYPosition();
        requireValidPosition(x, y);
        if (blocks[x][y] != null) {
            throw new IllegalStateException("A block already exists at (" + x + ", " + y + ").");
        }
        blocks[x][y] = block;
    }

    /**
     * Removes any block at the given position.
     *
     * @param x horizontal world coordinate
     * @param y vertical world coordinate
     * @throws IndexOutOfBoundsException if the position is outside this world
     */
    public void removeBlock(int x, int y) {
        requireValidPosition(x, y);
        blocks[x][y] = null;
    }

    /**
     * Checks whether the player's two-cell-tall space is outside the world or occupied by a solid block.
     *
     * @param player player whose position is checked
     * @return {@code true} if any part of the player is outside the world or in a solid block
     * @throws NullPointerException if {@code player} is {@code null}
     */
    public boolean checkCollision(Player player) {
        Objects.requireNonNull(player, "player");
        return !canOccupyPlayerAt(player.getXPosition(), player.getYPosition());
    }

    boolean canOccupyPlayerAt(int x, int y) {
        for (int height = 0; height < Player.HEIGHT_IN_BLOCKS; height++) {
            int occupiedY = y + height;
            if (!isValidPosition(x, occupiedY)
                    || (blocks[x][occupiedY] != null && blocks[x][occupiedY].isSolid())) {
                return false;
            }
        }
        return true;
    }

    /**
     * Checks whether a coordinate lies inside this world's bounds.
     *
     * @param x horizontal world coordinate
     * @param y vertical world coordinate
     * @return {@code true} if the position is inside the world
     */
    public boolean isValidPosition(int x, int y) {
        return x >= 0 && x < width && y >= 0 && y < height;
    }

    private void requireValidPosition(int x, int y) {
        if (!isValidPosition(x, y)) {
            throw new IndexOutOfBoundsException("Position is outside the world: (" + x + ", " + y + ").");
        }
    }
}
