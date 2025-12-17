package Main;

import Mino.Block;
import Mino.BlockGrid;
import Mino.Mino;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.util.List;

/**
 * Handles all game rendering (SRP).
 * Draws play area, scoreboard, next piece box, controls (with proper line breaks),
 * overlays (pause/game over), and line-clear effects.
 */
public class GameRenderer {

    // Play area geometry (in pixels)
    private final int playAreaLeft;
    private final int playAreaRight;
    private final int playAreaTop;
    private final int playAreaBottom;
    private final int playAreaWidth;
    private final int playAreaHeight;

    // Line clear effect state
    private boolean showLineEffect;
    private int effectCounter;
    private List<Integer> effectLines;

    public GameRenderer(int left, int right, int top, int bottom, int width, int height) {
        this.playAreaLeft = left;
        this.playAreaRight = right;
        this.playAreaTop = top;
        this.playAreaBottom = bottom;
        this.playAreaWidth = width;
        this.playAreaHeight = height;

        this.showLineEffect = false;
        this.effectCounter = 0;
    }

    /**
     * Main draw entry point.
     */
    public void draw(Graphics2D g2, Mino currentMino, Mino nextMino,
                     BlockGrid grid, ScoreManager score, GameState state,
                     HighScoreManager highScore) {

        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                            RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        drawPlayArea(g2);
        drawNextMinoBox(g2);
        drawScoreboard(g2, score, highScore);
        drawTitle(g2);
        drawControls(g2);

        if (currentMino != null) currentMino.draw(g2);
        if (nextMino != null) nextMino.draw(g2);
        grid.draw(g2);

        if (showLineEffect) drawLineEffect(g2);

        if (state.isPaused()) {
            drawPausedOverlay(g2);
        } else if (state.isGameOver()) {
            drawGameOverOverlay(g2, score.getScore(), highScore.getHighScore());
        }
    }

    /**
     * Draw the main play area border.
     */
    private void drawPlayArea(Graphics2D g2) {
        g2.setColor(Color.WHITE);
        g2.setStroke(new BasicStroke(4f));
        g2.drawRect(playAreaLeft - 4, playAreaTop - 4,
                    playAreaWidth + 8, playAreaHeight + 8);
    }

    /**
     * Draw the "Next Mino" preview box and title.
     */
    private void drawNextMinoBox(Graphics2D g2) {
        int x = playAreaRight + GameConfig.NEXT_MINO_OFFSET_X;
        int y = playAreaBottom + GameConfig.NEXT_MINO_OFFSET_Y;

        g2.setColor(Color.WHITE);
        g2.setStroke(new BasicStroke(4f));
        g2.drawRect(x, y, 200, 200);

        g2.setFont(new Font("Arial", Font.PLAIN, 30));
        g2.drawString("NEXT", x + 60, y + 60);
    }

    /**
     * Draw the scoreboard with level, lines, score, and high score.
     */
    private void drawScoreboard(Graphics2D g2, ScoreManager score, HighScoreManager highScore) {
        int x = playAreaRight + GameConfig.NEXT_MINO_OFFSET_X;
        int y = playAreaTop;

        g2.setColor(Color.WHITE);
        g2.setStroke(new BasicStroke(4f));
        g2.drawRect(x, y, GameConfig.SCOREBOARD_WIDTH, GameConfig.SCOREBOARD_HEIGHT);

        Font font = new Font("Arial", Font.PLAIN, 30);
        g2.setFont(font);
        int textX = x + 40;
        int textY = y + 70;

        g2.drawString("LEVEL " + score.getLevel(), textX, textY);
        textY += 60;
        g2.drawString("LINES " + score.getLines(), textX, textY);
        textY += 60;
        g2.drawString("SCORE " + score.getScore(), textX, textY);
        textY += 60;

        // High score
        g2.setColor(Color.YELLOW);
        g2.setFont(new Font("Arial", Font.BOLD, 28));
        g2.drawString("HIGH SCORE", textX , textY);
        textY += 40;
        g2.drawString(String.valueOf(highScore.getHighScore()), textX + 20, textY);
    }

    /**
     * Draw game title.
     */
    private void drawTitle(Graphics2D g2) {
        g2.setColor(Color.WHITE);
        g2.setFont(new Font("Arial", Font.ITALIC, 60));
        g2.drawString("TETRIS", 35, playAreaTop + 320);
    }

    /**
     * Draw control hints at bottom-left using proper line breaks and wrapping.
     */
    private void drawControls(Graphics2D g2) {
        Font font = new Font("Arial", Font.PLAIN, 16);
        g2.setFont(font);
        g2.setColor(Color.LIGHT_GRAY);

        int x = 35;
        int y = playAreaBottom - 110;
        int maxWidth = 480; // wrap width to avoid overlapping the play area

        // Title
        g2.drawString("Controls:", x, y);
        y += g2.getFontMetrics(font).getHeight();

        // Lines with optional wrapping
        y = drawWrappedText(g2,
                "W/Up: Rotate  •  A/Left: Move Left  •  D/Right: Move Right  •  S/Down: Soft Drop",
                x, y, maxWidth, font);
        y = drawWrappedText(g2,
                "SPACE: Pause  •  R: Restart  •  ESC: Exit",
                x, y, maxWidth, font);
        /*y = */drawWrappedText(g2,
                "Lock Delay: You can adjust the piece shortly after it touches the floor.",
                x, y, maxWidth, font);
    }

    /**
     * Helper: draw multi-line text wrapped to maxWidth and return next y.
     */
    private int drawWrappedText(Graphics2D g2, String text, int x, int y, int maxWidth, Font font) {
        FontMetrics fm = g2.getFontMetrics(font);
        int lineHeight = fm.getHeight();
        StringBuilder line = new StringBuilder();

        for (String word : text.split(" ")) {
            String test = (line.length() == 0) ? word : line + " " + word;
            if (fm.stringWidth(test) > maxWidth) {
                g2.drawString(line.toString(), x, y);
                y += lineHeight;
                line = new StringBuilder(word);
            } else {
                line = new StringBuilder(test);
            }
        }
        if (line.length() > 0) {
            g2.drawString(line.toString(), x, y);
            y += lineHeight;
        }
        return y;
    }

    /**
     * Line clear effect animation.
     */
    private void drawLineEffect(Graphics2D g2) {
        if (effectLines == null || effectLines.isEmpty()) return;

        effectCounter++;
        g2.setColor(Color.WHITE);

        for (int y : effectLines) {
            g2.fillRect(playAreaLeft, y, playAreaWidth, Block.SIZE);
        }

        if (effectCounter >= 10) {
            showLineEffect = false;
            effectCounter = 0;
            effectLines = null;
        }
    }

    /**
     * Trigger line clear effect.
     */
    public void showLineClearEffect(List<Integer> lines) {
        this.effectLines = lines;
        this.showLineEffect = lines != null && !lines.isEmpty();
        this.effectCounter = 0;
    }

    /**
     * Draw paused overlay.
     */
    private void drawPausedOverlay(Graphics2D g2) {
        g2.setColor(new Color(0, 0, 0, 150)); // Semi-transparent black
        g2.fillRect(playAreaLeft, playAreaTop, playAreaWidth, playAreaHeight);

        g2.setColor(Color.YELLOW);
        g2.setFont(new Font("Arial", Font.BOLD, 50));
        int x = playAreaLeft + 70;
        int y = playAreaTop + 280;
        g2.drawString("PAUSED", x, y);

        // Hints
        g2.setFont(new Font("Arial", Font.PLAIN, 20));
        g2.setColor(Color.WHITE);
        x = playAreaLeft + 50;
        y += 50;
        g2.drawString("Press SPACE to resume", x, y);
        y += 30;
        g2.drawString("Press R to restart", x, y);
        y += 30;
        g2.drawString("Press ESC to exit", x, y);
    }

    /**
     * Draw game over overlay with final score and high score.
     */
    private void drawGameOverOverlay(Graphics2D g2, int finalScore, int highScore) {
        g2.setColor(new Color(0, 0, 0, 180));
        g2.fillRect(playAreaLeft, playAreaTop, playAreaWidth, playAreaHeight);

        g2.setColor(Color.RED);
        g2.setFont(new Font("Arial", Font.BOLD, 50));
        int x = playAreaLeft + 25;
        int y = playAreaTop + 250;
        g2.drawString("GAME OVER", x, y);

        // Final score
        g2.setColor(Color.WHITE);
        g2.setFont(new Font("Arial", Font.PLAIN, 30));
        y += 60;
        g2.drawString("Final Score: " + finalScore, x + 20, y);

        // High score indicator
        if (finalScore >= highScore && finalScore > 0) {
            g2.setColor(Color.YELLOW);
            g2.setFont(new Font("Arial", Font.BOLD, 28));
            y += 40;
            g2.drawString("NEW HIGH SCORE!", x + 10, y);
        } else {
            g2.setColor(Color.LIGHT_GRAY);
            g2.setFont(new Font("Arial", Font.PLAIN, 24));
            y += 40;
            g2.drawString("High Score: " + highScore, x + 30, y);
        }

        // Restart/Exit hints
        g2.setColor(Color.CYAN);
        g2.setFont(new Font("Arial", Font.PLAIN, 22));
        y += 50;
        g2.drawString("Press R to restart", x + 30, y);
        y += 30;
        g2.drawString("Press ESC to exit", x + 30, y);
    }
}