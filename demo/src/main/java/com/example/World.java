package com.example;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.ThreadLocalRandom;

/**
 * A rectangular grid containing blocks.
 */
public class World {
    private static final String[] CLOUD_PATTERN = {
        " XXX ",
        "XXXXX",
        " XXX "
    };
    private static final String[][] TREE_CANOPY_PATTERNS = {
        {"  L  ", " LLL "},
        {" LLL ", "LLLLL"}
    };
    private static final long LEAF_DECAY_DELAY_NANOS = TimeUnit.SECONDS.toNanos(5);

    private final String worldName;
    private final int width;
    private final int height;
    private final Block[][] blocks;
    private final Map<Block, Long> leafDecayStartedAtNanos = new HashMap<>();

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
     * Generates a grass and dirt surface with stone and ore deposits above a bedrock floor.
     */
    public void generateWorld() {
        int groundDepth = Math.min(5, height);
        int baseSurfaceY = height - groundDepth;
        for (int x = 0; x < width; x++) {
            int surfaceY = Math.max(0, baseSurfaceY - hillHeightAt(x));
            for (int y = surfaceY; y < height - 1; y++) {
                int depth = y - surfaceY;
                String type = switch (depth) {
                    case 0 -> "Grass";
                    case 1 -> "Dirt";
                    default -> depth >= 2 && y >= height - 3
                            ? bottomLayerOreType()
                            : "Stone";
                };
                blocks[x][y] = new Block(x, y, type, 1, true);
            }
        }
        generateClouds(height - groundDepth);
        generateTrees(baseSurfaceY);
        ensureBedrockFloor();
    }

    void ensureBedrockFloor() {
        int y = height - 1;
        for (int x = 0; x < width; x++) {
            blocks[x][y] = new Block(x, y, "Bedrock", 1, true);
        }
    }

    private String bottomLayerOreType() {
        int oreRoll = ThreadLocalRandom.current().nextInt(10);
        if (oreRoll == 0) {
            return "Iron Ore";
        }
        return oreRoll == 1 ? "Coal" : "Stone";
    }

    private int hillHeightAt(int x) {
        if (width < 18 || height < 12) {
            return 0;
        }

        int firstDistance = Math.abs(x - width / 3);
        int secondDistance = Math.abs(x - 2 * width / 3);
        int firstHill = firstDistance <= 5 ? 2 : firstDistance <= 9 ? 1 : 0;
        int secondHill = secondDistance <= 3 ? 2 : secondDistance <= 7 ? 1 : 0;
        return Math.max(firstHill, secondHill);
    }

    private void generateTrees(int baseSurfaceY) {
        if (width < 12 || height < 12) {
            return;
        }

        ThreadLocalRandom random = ThreadLocalRandom.current();
        List<Integer> treePositions = new ArrayList<>();
        for (int x = random.nextInt(2, 5); x < width - 2; x += random.nextInt(3, 7)) {
            treePositions.add(x);
        }
        int treesToRemove = treePositions.size() / 2;
        for (int i = 0; i < treesToRemove; i++) {
            treePositions.remove(random.nextInt(treePositions.size()));
        }

        for (int x : treePositions) {
            String[] canopy = TREE_CANOPY_PATTERNS[random.nextInt(TREE_CANOPY_PATTERNS.length)];
            int trunkHeight = random.nextInt(2, 4);
            int surfaceY = baseSurfaceY - hillHeightAt(x);
            int canopyTop = surfaceY - trunkHeight - canopy.length;
            if (canPlaceTree(x, surfaceY, trunkHeight, canopy)) {
                for (int y = 0; y < canopy.length; y++) {
                    for (int column = 0; column < canopy[y].length(); column++) {
                        if (canopy[y].charAt(column) == 'L') {
                            int leafX = x + column - canopy[y].length() / 2;
                            int leafY = canopyTop + y;
                            blocks[leafX][leafY] = new Block(leafX, leafY, "Leaves", 1, true);
                        }
                    }
                }
                for (int y = surfaceY - trunkHeight; y < surfaceY; y++) {
                    blocks[x][y] = new Block(x, y, "Striped Wood", 1, true);
                }
            }
        }
    }

    private boolean canPlaceTree(int x, int surfaceY, int trunkHeight, String[] canopy) {
        int canopyTop = surfaceY - trunkHeight - canopy.length;
        for (int y = surfaceY - trunkHeight; y < surfaceY; y++) {
            if (y < 0 || blocks[x][y] != null) {
                return false;
            }
        }
        for (int y = 0; y < canopy.length; y++) {
            for (int column = 0; column < canopy[y].length(); column++) {
                if (canopy[y].charAt(column) != 'L') {
                    continue;
                }
                int leafX = x + column - canopy[y].length() / 2;
                int leafY = canopyTop + y;
                if (!isValidPosition(leafX, leafY)
                        || (blocks[leafX][leafY] != null
                                && !"Leaves".equals(blocks[leafX][leafY].getBlockType()))) {
                    return false;
                }
            }
        }
        return true;
    }

    void beginLeafDecay(int x, int y) {
        long startedAtNanos = System.nanoTime();
        for (int leafX = Math.max(0, x - 2); leafX <= Math.min(width - 1, x + 2); leafX++) {
            for (int leafY = Math.max(0, y - 5); leafY <= Math.min(height - 1, y + 1); leafY++) {
                Block block = blocks[leafX][leafY];
                if (block != null && "Leaves".equalsIgnoreCase(block.getBlockType())) {
                    leafDecayStartedAtNanos.putIfAbsent(block, startedAtNanos);
                }
            }
        }
    }

    boolean updateLeafDecay() {
        return updateLeafDecay(System.nanoTime());
    }

    boolean updateLeafDecay(long currentTimeNanos) {
        boolean removedLeaves = false;
        int removalLimit = ThreadLocalRandom.current().nextInt(1, 3);
        Iterator<Map.Entry<Block, Long>> iterator = leafDecayStartedAtNanos.entrySet().iterator();
        int removedCount = 0;
        while (iterator.hasNext()) {
            Map.Entry<Block, Long> scheduledLeaf = iterator.next();
            if (currentTimeNanos - scheduledLeaf.getValue() < LEAF_DECAY_DELAY_NANOS) {
                continue;
            }

            Block leaf = scheduledLeaf.getKey();
            int x = leaf.getXPosition();
            int y = leaf.getYPosition();
            if (isValidPosition(x, y) && blocks[x][y] == leaf) {
                blocks[x][y] = null;
                removedLeaves = true;
                removedCount++;
            }
            iterator.remove();
            if (removedCount >= removalLimit) {
                break;
            }
        }
        return removedLeaves;
    }

    private void generateClouds(int skyHeight) {
        if (width < 25 || skyHeight < 11) {
            return;
        }

        int[] cloudXPositions = {width / 12, width / 3, width * 7 / 12, width * 5 / 6};
        int[] cloudYPositions = {0, 5, 0, 8};
        for (int cloud = 0; cloud < cloudXPositions.length; cloud++) {
            int xStart = cloudXPositions[cloud];
            int yStart = cloudYPositions[cloud];
            for (int y = 0; y < CLOUD_PATTERN.length; y++) {
                for (int x = 0; x < CLOUD_PATTERN[y].length(); x++) {
                    if (CLOUD_PATTERN[y].charAt(x) == 'X') {
                        int worldX = xStart + x;
                        int worldY = yStart + y;
                        blocks[worldX][worldY] = new Block(worldX, worldY, "White", 1, true);
                    }
                }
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
