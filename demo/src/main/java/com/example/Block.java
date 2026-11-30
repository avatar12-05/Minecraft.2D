package com.example;

import java.util.Objects;

public class Block {
    private final int xPosition;
    private final int yPosition;
    private final String blockType;
    private final int hardness;
    private boolean solid;

    public Block(int xPosition, int yPosition, String blockType, int hardness, boolean solid) {
        if (xPosition < 0 || yPosition < 0) {
            throw new IllegalArgumentException("Block coordinates must be non-negative.");
        }
        if (hardness < 1) {
            throw new IllegalArgumentException("Block hardness must be positive.");
        }
        this.xPosition = xPosition;
        this.yPosition = yPosition;
        this.blockType = Objects.requireNonNull(blockType, "blockType");
        if (blockType.isBlank()) {
            throw new IllegalArgumentException("Block type must not be blank.");
        }
        this.hardness = hardness;
        this.solid = solid;
    }

    public String getBlockType() {
        return blockType;
    }

    public int getHardness() {
        return hardness;
    }

    public boolean isSolid() {
        return solid;
    }

    public void breakBlock() {
        solid = false;
    }

    int getXPosition() {
        return xPosition;
    }

    int getYPosition() {
        return yPosition;
    }
}
