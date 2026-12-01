package com.example;

import java.util.Objects;
import java.util.Optional;

/**
 * A player that moves through a world and manages a block inventory.
 */
public class Player {
    /** The number of selectable inventory slots. */
    public static final int INVENTORY_SLOT_COUNT = 9;
    /** The maximum number of matching blocks in one inventory stack. */
    public static final int MAX_STACK_SIZE = 64;

    private final String playerName;
    private int xPosition;
    private int yPosition;
    private final double movementSpeed;
    private final InventoryStack[] inventory = new InventoryStack[INVENTORY_SLOT_COUNT];
    private int selectedInventorySlot = 1;
    private final World world;

    /**
     * Creates a player at a valid position in the given world.
     *
     * @param playerName non-blank player name
     * @param xPosition initial horizontal coordinate
     * @param yPosition initial vertical coordinate
     * @param movementSpeed positive movement distance per action
     * @param world world the player belongs to
     * @throws IllegalArgumentException if the name is blank, the speed is invalid,
     *         or the initial position is outside the world
     * @throws NullPointerException if {@code playerName} or {@code world} is {@code null}
     */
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
    }

    /**
     * Moves left up to the configured movement distance, stopping at a collision or world edge.
     */
    public void moveLeft() {
        moveHorizontally(-1);
    }

    /**
     * Moves right up to the configured movement distance, stopping at a collision or world edge.
     */
    public void moveRight() {
        moveHorizontally(1);
    }

    /**
     * Moves upward (toward decreasing y coordinates) until the jump distance or a collision.
     */
    public void jump() {
        moveVertically(-1);
    }

    /**
     * Moves up by the configured movement distance, stopping at a collision or world edge.
     */
    public void moveUp() {
        moveVertically(-1);
    }

    /**
     * Moves down by the configured movement distance, stopping at a collision or world edge.
     */
    public void moveDown() {
        moveVertically(1);
    }

    private void moveVertically(int direction) {
        int jumpHeight = movementDistance();
        for (int step = 0; step < jumpHeight; step++) {
            int nextY = yPosition + direction;
            if (!canMoveTo(xPosition, nextY)) {
                break;
            }
            yPosition = nextY;
        }
    }

    /**
     * Adds one block to a matching stack, or to the first empty inventory slot.
     *
     * @param block block being collected
     * @throws NullPointerException if {@code block} is {@code null}
     * @throws IllegalStateException if all slots are occupied by full stacks
     */
    public void collectBlock(Block block) {
        Objects.requireNonNull(block, "block");
        addToInventory(block);
    }

    /**
     * Breaks a solid block in this player's world and adds it to the inventory.
     *
     * @param block block to break
     * @throws IllegalArgumentException if the block is not a solid block in this player's world
     * @throws NullPointerException if {@code block} is {@code null}
     * @throws IllegalStateException if the block cannot fit in the inventory
     */
    public void breakBlock(Block block) {
        Objects.requireNonNull(block, "block");
        int x = block.getXPosition();
        int y = block.getYPosition();
        if (!world.isValidPosition(x, y) || world.getBlock(x, y) != block || !block.isSolid()) {
            throw new IllegalArgumentException("The block is not breakable in this world.");
        }

        addToInventory(block);
        block.breakBlock();
        world.removeBlock(x, y);
    }

    /**
     * Places one block from the selected stack at an empty position.
     *
     * @param world world in which to place the block; must be this player's world
     * @param x horizontal world coordinate
     * @param y vertical world coordinate
     * @throws IllegalArgumentException if {@code world} is not this player's world
     * @throws IndexOutOfBoundsException if the position is outside the world
     * @throws IllegalStateException if the selected slot is empty or the cell is occupied
     * @throws NullPointerException if {@code world} is {@code null}
     */
    public void placeBlock(World world, int x, int y) {
        Objects.requireNonNull(world, "world");
        if (world != this.world) {
            throw new IllegalArgumentException("A player can only place blocks in their own world.");
        }
        if (!world.isValidPosition(x, y)) {
            throw new IndexOutOfBoundsException("Position is outside the world: (" + x + ", " + y + ").");
        }
        InventoryStack stack = inventory[selectedInventorySlot - 1];
        if (stack == null) {
            throw new IllegalStateException("The selected inventory slot is empty.");
        }
        if (world.getBlock(x, y) != null) {
            throw new IllegalStateException("A block already exists at (" + x + ", " + y + ").");
        }

        world.addBlock(new Block(x, y, stack.blockType, stack.hardness, stack.solid));
        stack.count--;
        if (stack.count == 0) {
            inventory[selectedInventorySlot - 1] = null;
        }
    }

    /**
     * Selects an inventory slot using its one-based number.
     *
     * @param slotNumber slot number from 1 through 9
     * @throws IllegalArgumentException if the slot number is outside 1 through 9
     */
    public void selectInventorySlot(int slotNumber) {
        requireValidSlotNumber(slotNumber);
        selectedInventorySlot = slotNumber;
    }

    /**
     * Returns the currently selected slot number.
     *
     * @return the selected slot, from 1 through 9
     */
    public int getSelectedInventorySlot() {
        return selectedInventorySlot;
    }

    /**
     * Returns the block type in the requested slot, if the slot contains a stack.
     *
     * @param slotNumber slot number from 1 through 9
     * @return the block type, or an empty optional if the slot is empty
     * @throws IllegalArgumentException if the slot number is outside 1 through 9
     */
    public Optional<String> getInventoryBlockType(int slotNumber) {
        requireValidSlotNumber(slotNumber);
        InventoryStack stack = inventory[slotNumber - 1];
        return stack == null ? Optional.empty() : Optional.of(stack.blockType);
    }

    /**
     * Returns the number of blocks in the requested slot.
     *
     * @param slotNumber slot number from 1 through 9
     * @return the stack size, or zero if the slot is empty
     * @throws IllegalArgumentException if the slot number is outside 1 through 9
     */
    public int getInventoryBlockCount(int slotNumber) {
        requireValidSlotNumber(slotNumber);
        InventoryStack stack = inventory[slotNumber - 1];
        return stack == null ? 0 : stack.count;
    }

    /**
     * Returns the number of occupied inventory slots.
     *
     * @return the occupied slot count
     */
    public int getOccupiedInventorySlotCount() {
        int occupiedSlots = 0;
        for (InventoryStack stack : inventory) {
            if (stack != null) {
                occupiedSlots++;
            }
        }
        return occupiedSlots;
    }

    /**
     * Returns a copy of the block stored in the requested inventory slot.
     *
     * @param slotNumber slot number from 1 through 9
     * @return the block, or an empty optional if the slot is empty
     * @throws IllegalArgumentException if the slot number is outside 1 through 9
     */
    public Optional<Block> getInventoryBlock(int slotNumber) {
        requireValidSlotNumber(slotNumber);
        InventoryStack stack = inventory[slotNumber - 1];
        return stack == null
                ? Optional.empty()
                : Optional.of(new Block(0, 0, stack.blockType, stack.hardness, stack.solid));
    }

    /**
     * Returns the player's name and current coordinates.
     *
     * @return a readable description of the player's position
     */
    public String getPosition() {
        return playerName + " at (" + xPosition + ", " + yPosition + ")";
    }

    int getXPosition() {
        return xPosition;
    }

    int getYPosition() {
        return yPosition;
    }

    String getPlayerName() {
        return playerName;
    }

    double getMovementSpeed() {
        return movementSpeed;
    }

    void restoreInventoryStack(int slotNumber, Block block, int count) {
        requireValidSlotNumber(slotNumber);
        Objects.requireNonNull(block, "block");
        if (count < 1 || count > MAX_STACK_SIZE) {
            throw new IllegalArgumentException("Stack size must be between 1 and " + MAX_STACK_SIZE + ".");
        }
        if (inventory[slotNumber - 1] != null) {
            throw new IllegalStateException("Inventory slot is already occupied.");
        }
        inventory[slotNumber - 1] = new InventoryStack(block, count);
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

    private void addToInventory(Block block) {
        for (InventoryStack stack : inventory) {
            if (stack != null && stack.matches(block) && stack.count < MAX_STACK_SIZE) {
                stack.count++;
                return;
            }
        }

        for (int i = 0; i < inventory.length; i++) {
            if (inventory[i] == null) {
                inventory[i] = new InventoryStack(block);
                return;
            }
        }

        throw new IllegalStateException("The inventory is full.");
    }

    private static void requireValidSlotNumber(int slotNumber) {
        if (slotNumber < 1 || slotNumber > INVENTORY_SLOT_COUNT) {
            throw new IllegalArgumentException("Inventory slot must be between 1 and 9.");
        }
    }

    private static final class InventoryStack {
        private final String blockType;
        private final int hardness;
        private final boolean solid;
        private int count = 1;

        private InventoryStack(Block block) {
            this(block, 1);
        }

        private InventoryStack(Block block, int count) {
            blockType = block.getBlockType();
            hardness = block.getHardness();
            solid = block.isSolid();
            this.count = count;
        }

        private boolean matches(Block block) {
            return blockType.equals(block.getBlockType())
                    && hardness == block.getHardness()
                    && solid == block.isSolid();
        }
    }
}
