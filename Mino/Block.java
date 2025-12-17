package Mino;

import java.awt.Color;
import java.awt.Graphics2D;

/**
 * Represents a single block unit in a Tetromino.
 * Follows SRP: only represents block data and rendering.
 */
public class Block {
    
    public static final int SIZE = 30; // 30x30 pixels fixed size
    
    private int x;
    private int y;
    private final Color color;
    
    public Block(Color color) {
        this.color = color;
    }
    
    // Copy constructor
    public Block(Block other) {
        this.x = other.x;
        this. y = other.y;
        this.color = other.color;
    }
    
    // Getters and setters
    public int getX() { return x; }
    public int getY() { return y; }
    public Color getColor() { return color; }
    
    public void setX(int x) { this.x = x; }
    public void setY(int y) { this.y = y; }
    public void setPosition(int x, int y) {
        this.x = x;
        this.y = y;
    }
    
    /**
     * Render this block with a small margin for visual separation.
     */
    public void draw(Graphics2D g2) {
        final int margin = 1;
        g2.setColor(color);
        g2.fillRect(
            x + margin, 
            y + margin, 
            SIZE - (2 * margin), 
            SIZE - (2 * margin)
        );
    }
}