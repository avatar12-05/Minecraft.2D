package com.example;

import java.util.Objects;

/**
 * Applies mining or placement actions to a world cell.
 */
public final class WorldInteractionController {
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
        if (block != null) {
            player.breakBlock(block);
            return "Mined " + block.getBlockType() + " at (" + x + ", " + y + ").";
        }
        if (x == player.getXPosition() && y == player.getYPosition()) {
            throw new IllegalStateException("Cannot place a block where the player is standing.");
        }

        player.placeBlock(world, x, y);
        return "Placed " + world.getBlock(x, y).getBlockType() + " at (" + x + ", " + y + ").";
    }
}
