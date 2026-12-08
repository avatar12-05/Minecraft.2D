package com.example;

import java.util.Objects;

/**
 * A solid or non-solid block stored at a position in a {@link World}.
 */
public class Block {
    private final int xPosition;
    private final int yPosition;
    private final String blockType;
    private final int hardness;
    private boolean solid;

    /**
     * Creates a block with a type, hardness, and solidity.
     *
     * @param xPosition horizontal world coordinate
     * @param yPosition vertical world coordinate
     * @param blockType non-blank block type
     * @param hardness positive block hardness
     * @param solid whether the block currently blocks movement
     * @throws IllegalArgumentException if a coordinate is negative, hardness is not positive,
     *         or the block type is blank
     * @throws NullPointerException if {@code blockType} is {@code null}
     */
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

    /**
     * Returns this block's type.
     *
     * @return the block type
     */
    public String getBlockType() {
        return blockType;
    }

    /**
     * Returns this block's hardness.
     *
     * @return the hardness value
     */
    public int getHardness() {
        return hardness;
    }

    /**
     * Indicates whether this block currently blocks movement.
     *
     * @return {@code true} if the block is solid
     */
    public boolean isSolid() {
        return solid;
    }

    /**
     * Marks this block as non-solid.
     *
     * @throws IllegalStateException if this block is indestructible
     */
    public void breakBlock() {
        if (isIndestructible()) {
            throw new IllegalStateException(blockType + " is indestructible.");
        }
        solid = false;
    }

    boolean isIndestructible() {
        return "bedrock".equalsIgnoreCase(blockType) || "white".equalsIgnoreCase(blockType);
    }

    int getXPosition() {
        return xPosition;
    }

    int getYPosition() {
        return yPosition;
    }
}
