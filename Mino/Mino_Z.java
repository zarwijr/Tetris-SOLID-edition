package Mino;

import java.awt.Color;

/**
 * Z-shaped Tetromino (Z-piece):
 * ◯ ◯
 *   ◯ ◯
 */
public class Mino_Z extends Mino {

    public Mino_Z() {
        create(Color.GREEN);
    }

    @Override
    public void setXY(int x, int y) {
        blocks[0].setPosition(x, y);
        blocks[1].setPosition(x, y - Block.SIZE);
        blocks[2].setPosition(x + Block.SIZE, y);
        blocks[3].setPosition(x - Block.SIZE, y - Block.SIZE);
    }

    @Override
    protected void getDirection1() {
        // ◯ ◯
        //   ◯ ◯
        tempBlocks[0].setPosition(blocks[0].getX(), blocks[0].getY());
        tempBlocks[1].setPosition(blocks[0].getX(), blocks[0].getY() - Block.SIZE);
        tempBlocks[2].setPosition(blocks[0].getX() + Block.SIZE, blocks[0].getY());
        tempBlocks[3].setPosition(blocks[0].getX() - Block.SIZE, blocks[0].getY() - Block.SIZE);
        updateXY(1);
    }

    @Override
    protected void getDirection2() {
        //     ◯
        //   ◯ ◯
        //   ◯
        tempBlocks[0].setPosition(blocks[0].getX(), blocks[0].getY());
        tempBlocks[1].setPosition(blocks[0].getX() + Block.SIZE, blocks[0].getY());
        tempBlocks[2].setPosition(blocks[0].getX(), blocks[0].getY() + Block.SIZE);
        tempBlocks[3].setPosition(blocks[0].getX() + Block.SIZE, blocks[0].getY() - Block.SIZE);
        updateXY(2);
    }

    @Override
    protected void getDirection3() { getDirection1(); }

    @Override
    protected void getDirection4() { getDirection2(); }
}