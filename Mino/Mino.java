package Mino;

import Main.GameConfig;
import Main.InputHandler;
import java.awt.Color;
import java.awt.Graphics2D;

/**
 * Abstract base class for all Tetromino pieces.
 * Adds lock delay (grace period) when touching floor or stacked blocks.
 */
public abstract class Mino {

    protected Block[] blocks = new Block[4];
    protected Block[] tempBlocks = new Block[4];

    protected int direction = 1;
    protected boolean active = true;

    protected boolean leftCollision;
    protected boolean rightCollision;
    protected boolean bottomCollision;

    protected int autoDropCounter = 0;

    // Boundaries
    protected int leftBoundary;
    protected int rightBoundary;
    protected int bottomBoundary;

    private BlockGrid currentGrid;

    // NEW: Lock delay window to allow shifting/rotation before locking
    private boolean inLockDelay = false;
    private int lockDelayCounter = 0;

    protected void create(Color color) {
        for (int i = 0; i < 4; i++) {
            blocks[i] = new Block(color);
            tempBlocks[i] = new Block(color);
        }
    }
    // Set initial position
    public abstract void setXY(int x, int y);
    // Rotation states
    protected abstract void getDirection1();
    protected abstract void getDirection2();
    protected abstract void getDirection3();
    protected abstract void getDirection4();

    public void setBoundaries(int left, int right, int bottom) {
        this.leftBoundary = left;
        this.rightBoundary = right;
        this.bottomBoundary = bottom;
    }

    protected void updateXY(int newDirection) {
        checkRotationCollision();
        if (!leftCollision && !rightCollision && !bottomCollision) {
            this.direction = newDirection;
            for (int i = 0; i < 4; i++) {
                blocks[i].setPosition(tempBlocks[i].getX(), tempBlocks[i].getY());
            }
        }
    }

    /**
     * Update with lock delay support:
     * - When bottomCollision is true, enter lock delay and allow lateral/rotation.
     * - If piece lifts off, reset lock delay.
     * - If lock delay expires while still bottom-colliding, lock (active=false).
     */
    public void update(InputHandler input, int dropInterval, BlockGrid grid) {
        this.currentGrid = grid;

        // Rotation input
        if (input.isUpPressed()) {
            rotate();
            input.consumeUp();
        }

        checkMovementCollision(grid);

        // Horizontal movement
        if (input.isLeftPressed()) {
            if (!leftCollision) {
                moveLeft();
            }
            input.consumeLeft();
        }
        if (input.isRightPressed()) {
            if (!rightCollision) {
                moveRight();
            }
            input.consumeRight();
        }

        // Manual soft drop
        if (input.isDownPressed()) {
            if (!bottomCollision) {
                moveDown();
                autoDropCounter = 0;
            }
            input.consumeDown();
        }

        // Auto-drop if not in lock delay, or if not touching bottom
        if (!bottomCollision) {
            // Not touching bottom: normal auto drop
            autoDropCounter++;
            if (autoDropCounter >= dropInterval) {
                moveDown();
                autoDropCounter = 0;
            }
            // Reset lock delay if we lifted off
            inLockDelay = false;
            lockDelayCounter = 0;
        } else {
            // Touching bottom: start or continue lock delay
            if (!inLockDelay) {
                inLockDelay = true;
                lockDelayCounter = 0;
            } else {
                lockDelayCounter++;
                // If we are still in lock delay and user moved/rotated, we already applied changes above.
                // If lock delay expires while still bottom-colliding, lock piece.
                if (lockDelayCounter >= GameConfig.LOCK_DELAY_FRAMES) { // 30 frames = 0.5s at 60 FPS
                    // Final check in case we lifted off exactly this frame
                    checkMovementCollision(grid);
                    if (bottomCollision) {
                        active = false; // Lock piece
                    } else {
                        // lifted off due to adjustment; reset delay
                        inLockDelay = false;
                        lockDelayCounter = 0;
                    }
                }
            }
        }
    }

    private void rotate() {
        switch (direction) {
            case 1 -> getDirection2();
            case 2 -> getDirection3();
            case 3 -> getDirection4();
            case 4 -> getDirection1();
        }
    }

    private void moveDown() {
        for (Block b : blocks) {
            b.setY(b.getY() + Block.SIZE);
        }
    }
    private void moveLeft() {
        for (Block b : blocks) {
            b.setX(b.getX() - Block.SIZE);
        }
    }
    private void moveRight() {
        for (Block b : blocks) {
            b.setX(b.getX() + Block.SIZE);
        }
    }

    private void checkMovementCollision(BlockGrid grid) {
        leftCollision = false;
        rightCollision = false;
        bottomCollision = false;

        for (Block b : blocks) {
            if (b.getX() <= leftBoundary) leftCollision = true;
            if (b.getX() + Block.SIZE >= rightBoundary) rightCollision = true;
            if (b.getY() + Block.SIZE >= bottomBoundary) bottomCollision = true;
        }
        // Check against static blocks in grid
        if (grid != null) {
            checkStaticBlockCollision(grid);
        }
    }

    private void checkRotationCollision() {
        leftCollision = false;
        rightCollision = false;
        bottomCollision = false;

        for (Block b : tempBlocks) {
            if (b.getX() < leftBoundary) leftCollision = true;
            if (b.getX() + Block.SIZE > rightBoundary) rightCollision = true;
            if (b.getY() + Block.SIZE > bottomBoundary) bottomCollision = true;
        }
        // check against static blocks in grid
        if (currentGrid != null) {
            checkRotationStaticBlockCollision();
        }
    }

    private void checkStaticBlockCollision(BlockGrid grid) {
        for (Block staticBlock : grid.getBlocks()) {
            int targetX = staticBlock.getX();
            int targetY = staticBlock.getY();

            for (Block b : blocks) {
                if (b.getX() == targetX && b.getY() + Block.SIZE == targetY) {
                    bottomCollision = true;
                }
                if (b.getX() - Block.SIZE == targetX && b.getY() == targetY) {
                    leftCollision = true;
                }
                if (b.getX() + Block.SIZE == targetX && b.getY() == targetY) {
                    rightCollision = true;
                }
            }
        }
    }

    private void checkRotationStaticBlockCollision() {
        for (Block staticBlock : currentGrid.getBlocks()) {
            int targetX = staticBlock.getX();
            int targetY = staticBlock.getY();
            for (Block b : tempBlocks) {
                if (b.getX() == targetX && b.getY() == targetY) {
                    bottomCollision = true;
                    leftCollision = true;
                    rightCollision = true;
                    return;
                }
            }
        }
    }

    public void draw(Graphics2D g2) {
        for (Block b : blocks) {
            b.draw(g2);
        }
    }

    public boolean isActive() { return active; }
    public Block[] getBlocks() { return blocks; }
}