package Mino;

import java.awt.Color;

/**
 * I-shaped Tetromino : ████
 * Follows LSP: fully substitutable for Mino base class.
 */
public class Mino_I extends Mino {
    
    public Mino_I() {
        create(Color. CYAN);
    }
    
    @Override
    public void setXY(int x, int y) {
        // Horizontal bar:  ◯ ◯ ◯ ◯
        blocks[0].setPosition(x, y);
        blocks[1].setPosition(x - Block.SIZE, y);
        blocks[2].setPosition(x + Block.SIZE, y);
        blocks[3].setPosition(x + 2 * Block.SIZE, y);
    }
    
    @Override
    protected void getDirection1() {
        // Horizontal:  ◯ ◯ ◯ ◯
        tempBlocks[0].setPosition(blocks[0].getX(), blocks[0].getY());
        tempBlocks[1].setPosition(blocks[0].getX() - Block.SIZE, blocks[0].getY());
        tempBlocks[2]. setPosition(blocks[0].getX() + Block.SIZE, blocks[0].getY());
        tempBlocks[3].setPosition(blocks[0].getX() + 2 * Block.SIZE, blocks[0].getY());
        updateXY(1);
    }
    
    @Override
    protected void getDirection2() {
        // Vertical: 
        //   ◯
        //   ◯
        //   ◯
        //   ◯
        tempBlocks[0].setPosition(blocks[0].getX(), blocks[0].getY());
        tempBlocks[1].setPosition(blocks[0].getX(), blocks[0].getY() - Block.SIZE);
        tempBlocks[2].setPosition(blocks[0].getX(), blocks[0].getY() + Block.SIZE);
        tempBlocks[3].setPosition(blocks[0].getX(), blocks[0].getY() + 2 * Block.SIZE);
        updateXY(2);
    }
    
    @Override
    protected void getDirection3() {
        getDirection1(); // Same as direction 1
    }
    
    @Override
    protected void getDirection4() {
        getDirection2(); // Same as direction 2
    }
}