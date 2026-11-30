package com.example;

import java.util.Objects;

public class World {
    private final String worldName;
    private final int width;
    private final int height;
    private final Block[][] blocks;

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

    public void generateWorld() {
        int groundDepth = Math.min(2, height);
        for (int x = 0; x < width; x++) {
            for (int depth = 0; depth < groundDepth; depth++) {
                int y = height - groundDepth + depth;
                String type = depth == 0 ? "Grass" : "Dirt";
                blocks[x][y] = new Block(x, y, type, 1, true);
            }
        }
    }

    public Block getBlock(int x, int y) {
        requireValidPosition(x, y);
        return blocks[x][y];
    }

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

    public void removeBlock(int x, int y) {
        requireValidPosition(x, y);
        blocks[x][y] = null;
    }

    public boolean checkCollision(Player player) {
        Objects.requireNonNull(player, "player");
        int x = player.getXPosition();
        int y = player.getYPosition();
        return !isValidPosition(x, y) || (blocks[x][y] != null && blocks[x][y].isSolid());
    }

    public boolean isValidPosition(int x, int y) {
        return x >= 0 && x < width && y >= 0 && y < height;
    }

    private void requireValidPosition(int x, int y) {
        if (!isValidPosition(x, y)) {
            throw new IndexOutOfBoundsException("Position is outside the world: (" + x + ", " + y + ").");
        }
    }
}
