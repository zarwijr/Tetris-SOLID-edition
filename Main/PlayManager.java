package Main;

import Mino.Block;
import Mino.BlockGrid;
import Mino.Mino;
import Mino.MinoFactory;
import java.awt.Graphics2D;
import java.util.List;

/**
 * Main game logic coordinator.
 * Orchestrates game flow, delegates specific tasks.
 */
public class PlayManager {

    // Play area boundaries in pixels
    private final int leftX;
    private final int rightX;
    private final int topY;
    private final int bottomY;

    // Mino spawn positions (pixels)
    private final int minoStartX;
    private final int minoStartY;
    private final int nextMinoX;
    private final int nextMinoY;

    // Components
    private final MinoFactory minoFactory;
    private final BlockGrid blockGrid;
    private final ScoreManager scoreManager;
    private final GameState gameState;
    private final GameRenderer renderer;
    private final InputHandler inputHandler;
    private final HighScoreManager highScoreManager;

    // State
    private Mino currentMino;
    private Mino nextMino;
    private int dropInterval;

    public PlayManager(InputHandler inputHandler) {
        // Compute play area rectangle centered horizontally, top at fixed y
        this.leftX = (GamePanel.SCREEN_WIDTH / 2) - (GameConfig.PLAY_WIDTH / 2);
        this.rightX = leftX + GameConfig.PLAY_WIDTH;
        this.topY = 50;
        this.bottomY = topY + GameConfig.PLAY_HEIGHT;

        // Spawn positions
        this.minoStartX = leftX + (GameConfig.PLAY_WIDTH / 2) - Block.SIZE;
        this.minoStartY = topY + Block.SIZE;
        this.nextMinoX = rightX + 175;
        this.nextMinoY = topY + 510;

        // Init components
        this.minoFactory = new MinoFactory();
        this.blockGrid = new BlockGrid(leftX, rightX, topY, bottomY, GameConfig.GRID_COLUMNS);
        this.highScoreManager = new HighScoreManager();
        this.scoreManager = new ScoreManager(highScoreManager);
        this.gameState = new GameState();
        // FIX: pass PLAY_WIDTH and PLAY_HEIGHT in pixels (not GRID columns/rows)
        this.renderer = new GameRenderer(leftX, rightX, topY, bottomY,
                                         GameConfig.PLAY_WIDTH, GameConfig.PLAY_HEIGHT);
        this.inputHandler = inputHandler;
        this.dropInterval = GameConfig.INITIAL_DROP_INTERVAL;

        // Initial pieces
        spawnNewMino();
        spawnNextMino();
    }

    public void update() {
        if (inputHandler.isSpaceJustPressed()) {
            gameState.togglePause();
            inputHandler.consumeSpace();
        }
        if (inputHandler.isRestartJustPressed()) {
            restart();
            inputHandler.consumeRestart();
            return;
        }
        if (!gameState.isPlaying()) return;

        if (currentMino.isActive()) {
            currentMino.update(inputHandler, dropInterval, blockGrid);
        } else {
            handleMinoDeactivation();
        }
    }

    private void handleMinoDeactivation() {
        blockGrid.addBlocks(currentMino.getBlocks());

        // Game over check at spawn
        if (blockGrid.hasBlockAt(minoStartX, minoStartY)) {
            gameState.gameOver();
            highScoreManager.updateHighScore(scoreManager.getScore());
            return;
        }

        List<Integer> clearedLines = blockGrid.clearCompletedLines();
        if (!clearedLines.isEmpty()) {
            renderer.showLineClearEffect(clearedLines);
            int newDropInterval = scoreManager.addLines(clearedLines.size());
            if (newDropInterval > 0) dropInterval = newDropInterval;
        }

        currentMino = nextMino;
        currentMino.setXY(minoStartX, minoStartY);
        currentMino.setBoundaries(leftX, rightX, bottomY);

        spawnNextMino();
    }

    private void spawnNewMino() {
        currentMino = minoFactory.createRandomMino();
        currentMino.setXY(minoStartX, minoStartY);
        currentMino.setBoundaries(leftX, rightX, bottomY);
    }

    private void spawnNextMino() {
        nextMino = minoFactory.createRandomMino();
        nextMino.setXY(nextMinoX, nextMinoY);
    }

    public void draw(Graphics2D g2) {
        renderer.draw(g2, currentMino, nextMino, blockGrid, scoreManager, gameState, highScoreManager);
    }

    public void restart() {
        blockGrid.clear();
        scoreManager.reset();
        gameState.reset();
        dropInterval = GameConfig.INITIAL_DROP_INTERVAL;
        spawnNewMino();
        spawnNextMino();
        System.out.println("DEBUG: Game restarted");
    }

    public void reset() { restart(); }
}