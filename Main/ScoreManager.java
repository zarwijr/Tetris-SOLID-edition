package Main;

/**
 * Manages scoring and level progression.  
 * Follows SRP:   only handles score-related logic.
 */
public class ScoreManager {
    
    private int score;
    private int lines;
    private int level;
    private final HighScoreManager highScoreManager;
    
    public ScoreManager(HighScoreManager highScoreManager) {
        this.score = 0;
        this. lines = 0;
        this.level = 1;
        this.highScoreManager = highScoreManager; // NEW:  Inject dependency
    }
    
    /**
     * Add score for cleared lines and update level.
     * @param lineCount Number of lines cleared
     * @return New drop interval after level change (or -1 if no change)
     */
    public int addLines(int lineCount) {
        if (lineCount <= 0) return -1;
        
        lines += lineCount;
        int singleLineScore = GameConfig.BASE_SCORE_PER_LINE * level;
        score += singleLineScore * lineCount;
        
        // Update high score whenever score changes
        highScoreManager.updateHighScore(score); 
        
        // Check for level up
        if (lines % GameConfig.LINES_PER_LEVEL == 0) {
            level++;
            return calculateDropInterval();
        }
        
        return -1; // No level change
    }
    
    /**
     * Calculate drop interval based on current level.
     */
    private int calculateDropInterval() {
        int interval = GameConfig.INITIAL_DROP_INTERVAL - 
                      ((level - 1) * GameConfig.DROP_SPEED_DECREASE);
        // Ensure it doesn't go below minimum
        return Math.max(interval, GameConfig.MIN_DROP_INTERVAL);
    }
    
    /**
     * Reset all scores (but NOT high score - that persists across games).
     */
    public void reset() {
        score = 0;
        lines = 0;
        level = 1;
    }
    
    // Getters
    public int getScore() { return score; }
    public int getLines() { return lines; }
    public int getLevel() { return level; }
    public int getCurrentDropInterval() { return calculateDropInterval(); }
}