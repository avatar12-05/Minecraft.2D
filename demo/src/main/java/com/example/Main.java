package com.example;

/**
 * Runs a console demonstration of the world, player, and block operations.
 */
public class Main {
    /**
     * Creates the demonstration entry point.
     */
    public Main() {
    }

    /**
     * Builds a sample world and exercises its basic gameplay operations.
     *
     * @param args command-line arguments (not used)
     */
    public static void main(String[] args) {
        World world = new World("Overworld", 10, 8);
        world.generateWorld();
        System.out.println("Generated Overworld (10 x 8)");
        System.out.println("Position (3, 6) is valid: " + world.isValidPosition(3, 6));

        Player player = new Player("Steve", 2, 5, 1.0, world);
        System.out.println("\nStarting position: " + player.getPosition());
        System.out.println("Starting collision: " + world.checkCollision(player));

        Block surfaceBlock = world.getBlock(3, 6);
        System.out.println("Surface block: " + surfaceBlock.getBlockType()
                + ", hardness " + surfaceBlock.getHardness()
                + ", solid " + surfaceBlock.isSolid());

        player.moveRight();
        System.out.println("After moving right: " + player.getPosition());
        player.jump();
        System.out.println("After jumping: " + player.getPosition());
        player.moveLeft();
        System.out.println("After moving left: " + player.getPosition());

        player.breakBlock(surfaceBlock);
        System.out.println("Block removed from world: " + (world.getBlock(3, 6) == null));
        System.out.println("Broken block is solid: " + surfaceBlock.isSolid());

        Block collectedBlock = new Block(0, 0, "Stone", 3, true);
        player.collectBlock(collectedBlock);
        System.out.println("Collected block: " + collectedBlock.getBlockType());
        player.placeBlock(world, 4, 5);
        System.out.println("Placed block: " + world.getBlock(4, 5).getBlockType());

        Block temporaryBlock = new Block(8, 4, "Sand", 1, true);
        world.addBlock(temporaryBlock);
        System.out.println("Added block: " + world.getBlock(8, 4).getBlockType());
        world.removeBlock(8, 4);
        System.out.println("Block removed: " + (world.getBlock(8, 4) == null));
        System.out.println("Final collision: " + world.checkCollision(player));
    }
}
