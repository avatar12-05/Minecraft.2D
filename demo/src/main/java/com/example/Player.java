package com.example;

import java.util.Objects;

public class Player {
    private final String playerName;
    private int xPosition;
    private int yPosition;
    private final double movementSpeed;
    private int inventory;
    private final World world;

    public Player(String playerName, int xPosition, int yPosition, double movementSpeed, World world) {
        this.playerName = Objects.requireNonNull(playerName, "playerName");
        if (playerName.isBlank()) {
            throw new IllegalArgumentException("Player name must not be blank.");
        }
        if (!Double.isFinite(movementSpeed) || movementSpeed <= 0 || movementSpeed > Integer.MAX_VALUE) {
            throw new IllegalArgumentException("Movement speed must be positive and finite.");
        }
        this.world = Objects.requireNonNull(world, "world");
        if (!world.isValidPosition(xPosition, yPosition)) {
            throw new IllegalArgumentException("Player must start inside the world.");
        }
        this.xPosition = xPosition;
        this.yPosition = yPosition;
        this.movementSpeed = movementSpeed;
        this.inventory = 0;
    }

    public void moveLeft() {
        moveHorizontally(-1);
    }

    public void moveRight() {
        moveHorizontally(1);
    }

    public void jump() {
        int jumpHeight = movementDistance();
        for (int step = 0; step < jumpHeight; step++) {
            int nextY = yPosition - 1;
            if (!canMoveTo(xPosition, nextY)) {
                break;
            }
            yPosition = nextY;
        }
    }

    public void collectBlock(Block block) {
        Objects.requireNonNull(block, "block");
        inventory = Math.incrementExact(inventory);
    }

    public void breakBlock(Block block) {
        Objects.requireNonNull(block, "block");
        int x = block.getXPosition();
        int y = block.getYPosition();
        if (!world.isValidPosition(x, y) || world.getBlock(x, y) != block || !block.isSolid()) {
            throw new IllegalArgumentException("The block is not breakable in this world.");
        }

        int updatedInventory = Math.incrementExact(inventory);
        block.breakBlock();
        world.removeBlock(x, y);
        inventory = updatedInventory;
    }

    public void placeBlock(World world, int x, int y) {
        Objects.requireNonNull(world, "world");
        if (world != this.world) {
            throw new IllegalArgumentException("A player can only place blocks in their own world.");
        }
        if (!world.isValidPosition(x, y)) {
            throw new IndexOutOfBoundsException("Position is outside the world: (" + x + ", " + y + ").");
        }
        if (inventory == 0) {
            throw new IllegalStateException("The player has no blocks to place.");
        }
        if (world.getBlock(x, y) != null) {
            throw new IllegalStateException("A block already exists at (" + x + ", " + y + ").");
        }

        world.addBlock(new Block(x, y, "Dirt", 1, true));
        inventory--;
    }

    public String getPosition() {
        return playerName + " at (" + xPosition + ", " + yPosition + ")";
    }

    int getXPosition() {
        return xPosition;
    }

    int getYPosition() {
        return yPosition;
    }

    private void moveHorizontally(int direction) {
        int distance = movementDistance();
        for (int step = 0; step < distance; step++) {
            int nextX = xPosition + direction;
            if (!canMoveTo(nextX, yPosition)) {
                break;
            }
            xPosition = nextX;
        }
    }

    private boolean canMoveTo(int x, int y) {
        return world.isValidPosition(x, y)
                && (world.getBlock(x, y) == null || !world.getBlock(x, y).isSolid());
    }

    private int movementDistance() {
        return Math.max(1, (int) Math.round(movementSpeed));
    }
}
