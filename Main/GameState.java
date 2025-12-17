package Main;

/**
 * Represents the current state of the game.
 * Follows SRP: only manages game state. 
 */
public class GameState {
    
    public enum State {
        PLAYING,
        PAUSED,
        GAME_OVER
    }
    
    private State currentState;
    
    public GameState() {
        this.currentState = State. PLAYING;
    }
    
    public void pause() {
        if (currentState == State.PLAYING) {
            currentState = State.PAUSED;
        }
    }
    
    public void resume() {
        if (currentState == State.PAUSED) {
            currentState = State.PLAYING;
        }
    }
    
    public void togglePause() {
        if (currentState == State.PLAYING) {
            pause();
        } else if (currentState == State.PAUSED) {
            resume();
        }
    }
    
    public void gameOver() {
        currentState = State.GAME_OVER;
    }
    
    public void reset() {
        currentState = State.PLAYING;
    }
    
    public boolean isPlaying() {
        return currentState == State. PLAYING;
    }
    
    public boolean isPaused() {
        return currentState == State.PAUSED;
    }
    
    public boolean isGameOver() {
        return currentState == State.GAME_OVER;
    }
    
    public State getState() {
        return currentState;
    }
}