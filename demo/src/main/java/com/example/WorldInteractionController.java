package com.example;

import java.util.Objects;

/**
 * Applies mining or placement actions to a world cell.
 */
public final class WorldInteractionController {
    private static final int INTERACTION_RANGE_BLOCKS = 4;
    private static final double INTERACTION_RANGE_SQUARED =
            INTERACTION_RANGE_BLOCKS * INTERACTION_RANGE_BLOCKS;
    private static final long HARD_BLOCK_MINING_MILLIS = 1_000;
    private static final long IRON_ORE_MINING_MILLIS = 2_000;

    private final World world;
    private final Player player;

    /**
     * Creates a controller for a player's world interactions.
     *
     * @param world world to modify
     * @param player player performing the action
     * @throws NullPointerException if either argument is {@code null}
     */
    public WorldInteractionController(World world, Player player) {
        this.world = Objects.requireNonNull(world, "world");
        this.player = Objects.requireNonNull(player, "player");
    }

    /**
     * Returns the continuous hold time needed to mine the block in a cell.
     *
     * @param x horizontal world coordinate
     * @param y vertical world coordinate
     * @return the required mining time in milliseconds, or zero for instant-mined blocks and empty cells
     * @throws IndexOutOfBoundsException if the cell is outside the world
     * @throws IllegalStateException if the block is out of reach
     */
    public long getMiningDurationMillis(int x, int y) {
        Block block = world.getBlock(x, y);
        if (block == null) {
            return 0;
        }
        if (!isWithinReach(x, y)) {
            throw new IllegalStateException(
                    "Blocks must be within " + INTERACTION_RANGE_BLOCKS + " blocks to mine or place.");
        }
        return switch (block.getBlockType().toLowerCase(java.util.Locale.ROOT)) {
            case "cobblestone", "stone", "coal", "coal ore", "door",
                    "wood", "wood planks", "striped wood" -> HARD_BLOCK_MINING_MILLIS;
            case "iron ore" -> IRON_ORE_MINING_MILLIS;
            default -> 0;
        };
    }

    /**
     * Mines a block or places the selected block at an empty cell.
     *
     * @param x horizontal world coordinate
     * @param y vertical world coordinate
     * @return a short description of the action performed
     * @throws IndexOutOfBoundsException if the cell is outside the world
     * @throws IllegalStateException if mining or placement cannot be completed
     * @throws IllegalArgumentException if the player belongs to another world
     */
    public String clickCell(int x, int y) {
        Block block = world.getBlock(x, y);
        if (!isWithinReach(x, y)) {
            throw new IllegalStateException(
                    "Blocks must be within " + INTERACTION_RANGE_BLOCKS + " blocks to mine or place.");
        }
        if (block != null) {
            player.breakBlock(block);
            return "Mined " + block.getBlockType() + " at (" + x + ", " + y + ").";
        }
        int placementHeight = player.getInventoryBlockType(player.getSelectedInventorySlot())
                .filter("Door"::equalsIgnoreCase)
                .map(type -> 2)
                .orElse(1);
        for (int offset = 0; offset < placementHeight; offset++) {
            int placementY = y + offset;
            if (x == player.getXPosition()
                    && placementY >= player.getYPosition()
                    && placementY < player.getYPosition() + Player.HEIGHT_IN_BLOCKS) {
                throw new IllegalStateException("Cannot place a block where the player is standing.");
            }
        }

        player.placeBlock(world, x, y);
        return "Placed " + world.getBlock(x, y).getBlockType() + " at (" + x + ", " + y + ").";
    }

    private boolean isWithinReach(int x, int y) {
        double playerCenterX = player.getXPosition() + 0.5;
        double playerCenterY = player.getYPosition() + Player.HEIGHT_IN_BLOCKS / 2.0;
        double blockCenterX = x + 0.5;
        double blockCenterY = y + 0.5;
        double deltaX = blockCenterX - playerCenterX;
        double deltaY = blockCenterY - playerCenterY;
        return deltaX * deltaX + deltaY * deltaY <= INTERACTION_RANGE_SQUARED;
    }
}
