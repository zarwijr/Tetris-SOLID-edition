package Main;

import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;

/**
 * Handles keyboard input (SRP).
 * Adds ESC (exit) and R (restart).
 */
public class InputHandler extends KeyAdapter {

    private boolean upPressed;
    private boolean downPressed;
    private boolean leftPressed;
    private boolean rightPressed;

    private boolean spaceJustPressed;
    private boolean restartJustPressed;
    private boolean escapeJustPressed; // NEW

    private boolean spaceWasPressed;
    private boolean restartWasPressed;
    private boolean escapeWasPressed; // NEW

    @Override
    public void keyPressed(KeyEvent e) {
        int code = e.getKeyCode();

        switch (code) {
            case KeyEvent.VK_W, KeyEvent.VK_UP -> upPressed = true;
            case KeyEvent.VK_S, KeyEvent.VK_DOWN -> downPressed = true;
            case KeyEvent.VK_A, KeyEvent.VK_LEFT -> leftPressed = true;
            case KeyEvent.VK_D, KeyEvent.VK_RIGHT -> rightPressed = true;
            case KeyEvent.VK_SPACE -> {
                if (!spaceWasPressed) {
                    spaceJustPressed = true;
                    spaceWasPressed = true;
                }
            }
            case KeyEvent.VK_R -> {
                if (!restartWasPressed) {
                    restartJustPressed = true;
                    restartWasPressed = true;
                }
            }
            case KeyEvent.VK_ESCAPE -> {
                // NEW: Exit
                if (!escapeWasPressed) {
                    escapeJustPressed = true;
                    escapeWasPressed = true;
                }
            }
        }
    }

    @Override
    public void keyReleased(KeyEvent e) {
        int code = e.getKeyCode();
        switch (code) {
            case KeyEvent.VK_SPACE -> spaceWasPressed = false;
            case KeyEvent.VK_R -> restartWasPressed = false;
            case KeyEvent.VK_ESCAPE -> escapeWasPressed = false;
            default -> {
            }
        }
    }

    public boolean isUpPressed() { return upPressed; }
    public boolean isDownPressed() { return downPressed; }
    public boolean isLeftPressed() { return leftPressed; }
    public boolean isRightPressed() { return rightPressed; }

    public boolean isSpaceJustPressed() { return spaceJustPressed; }
    public boolean isRestartJustPressed() { return restartJustPressed; }
    public boolean isEscapeJustPressed() { return escapeJustPressed; } // NEW

    public void consumeUp() { upPressed = false; }
    public void consumeDown() { downPressed = false; }
    public void consumeLeft() { leftPressed = false; }
    public void consumeRight() { rightPressed = false; }

    public void consumeSpace() { spaceJustPressed = false; }
    public void consumeRestart() { restartJustPressed = false; }
    public void consumeEscape() { escapeJustPressed = false; } // NEW
}