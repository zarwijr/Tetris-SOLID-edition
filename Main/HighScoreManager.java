package Main;

/**
 * Manages the highest score for the current session.
 * Follows SRP: only handles high score tracking.
 * Session-based:  resets when application closes.
 */
public class HighScoreManager {
    
    private int highScore;
    
    public HighScoreManager() {
        this.highScore = 0;
    }
    
    /**
     * Update high score if current score is higher.
     * @param currentScore The current game score
     * @return true if high score was updated
     */
    public boolean updateHighScore(int currentScore) {
        if (currentScore > highScore) {
            highScore = currentScore;
            return true;
        }
        return false;
    }
    
    /**
     * Get the current high score.
     */
    public int getHighScore() {
        return highScore;
    }
    
    /**
     * Reset high score (for testing or new session).
     */
    public void reset() {
        highScore = 0;
    }
}