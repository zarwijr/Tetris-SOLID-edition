package Mino;

import java.awt.Graphics2D;
import java.util.ArrayList;
import java.util.List;

/**
 * Manages the grid of static (locked) blocks.
 * Follows SRP: only manages static block storage and line clearing.
 */
public class BlockGrid {
    
    private final List<Block> staticBlocks; // List of locked blocks
    private final int leftBoundary;
    private final int rightBoundary;
    private final int topBoundary;
    private final int bottomBoundary;
    private final int gridColumns;
    
    public BlockGrid(int left, int right, int top, int bottom, int columns) {
        this.staticBlocks = new ArrayList<>();
        this.leftBoundary = left;
        this.rightBoundary = right;
        this. topBoundary = top;
        this.bottomBoundary = bottom;
        this.gridColumns = columns;
    }
    
    /**
     * Add blocks from a mino to the static grid.
     */
    public void addBlocks(Block[] blocks) {
        for (Block b : blocks) {
            staticBlocks.add(new Block(b)); // Copy to prevent mutation
        }
    }
    
    /**
     * Check and clear completed lines.
     * @return List of Y coordinates of cleared lines (for effects).
     */
    public List<Integer> clearCompletedLines() {
        List<Integer> clearedLines = new ArrayList<>();
        int y = topBoundary;
        
        while (y < bottomBoundary) {
            int blockCount = countBlocksAtLine(y);
            
            if (blockCount == gridColumns) {
                clearedLines.add(y);
                removeBlocksAtLine(y);
                dropBlocksAbove(y);
                // Don't increment y - check same line again
            } else {
                y += Block.SIZE;
            }
        }
        
        return clearedLines;
    }
    
    /**
     * Count blocks at a specific Y coordinate.
     */
    private int countBlocksAtLine(int y) {
        int count = 0;
        for (Block b : staticBlocks) {
            if (b.getY() == y) {
                count++;
            }
        }
        return count;
    }
    
    /**
     * Remove all blocks at a specific Y coordinate. 
     */
    private void removeBlocksAtLine(int y) {
        staticBlocks.removeIf(b -> b.getY() == y);
    }
    
    /**
     * Drop all blocks above a specific Y coordinate.
     */
    private void dropBlocksAbove(int y) {
        for (Block b : staticBlocks) {
            if (b. getY() < y) {
                b.setY(b.getY() + Block.SIZE);
            }
        }
    }
    
    /**
     * Check if a block exists at the starting position
     * (game over check).
     */
    public boolean hasBlockAt(int x, int y) {
        for (Block b : staticBlocks) {
            if (b.getX() == x && b.getY() == y) {
                return true;
            }
        }
        return false;
    }
    
    /**
     * Clear all blocks (for reset).
     * Encapsulated to maintain integrity
     * bc blocks is private
     */
    public void clear() {
        staticBlocks. clear();
    }
    
    /**
     * Render all static blocks.
     * If not the block would drop through them.
     */
    public void draw(Graphics2D g2) {
        for (Block b : staticBlocks) {
            b.draw(g2);
        }
    }
    
    // Getter
    public List<Block> getBlocks() {
        return new ArrayList<>(staticBlocks); // Return copy for safety
    }

    public int getLeftBoundary() {
        return leftBoundary;
    }

    public int getRightBoundary() {
        return rightBoundary;
    }
}