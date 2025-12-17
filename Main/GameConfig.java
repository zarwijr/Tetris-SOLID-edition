package Main;

/**
 * Central configuration for game constants.
 * Follows SRP: manages configuration only.
 */
public class GameConfig {

    // Play area dimensions
    public static final int PLAY_WIDTH = 360;
    public static final int PLAY_HEIGHT = 600;

    // Grid settings
    public static final int GRID_COLUMNS = 12;
    public static final int GRID_ROWS = 20;

    // Timing
    public static final int INITIAL_DROP_INTERVAL = 60; // frames
    public static final int DEACTIVATION_DELAY = 45;    // legacy (unused if lock delay enabled)
    public static final int LOCK_DELAY_FRAMES = 30;     // NEW: grace period to adjust on floor

    // Scoring
    public static final int BASE_SCORE_PER_LINE = 10;
    public static final int LINES_PER_LEVEL = 10;
    public static final int DROP_SPEED_DECREASE = 10;
    public static final int MIN_DROP_INTERVAL = 1;

    // UI positions
    public static final int NEXT_MINO_OFFSET_X = 100;
    public static final int NEXT_MINO_OFFSET_Y = -200;
    public static final int SCOREBOARD_WIDTH = 250;
    public static final int SCOREBOARD_HEIGHT = 300;

    private GameConfig() {}
}