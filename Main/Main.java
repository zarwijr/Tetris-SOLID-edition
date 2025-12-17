package Main;

import java.awt. event.WindowAdapter;
import java.awt.event.WindowEvent;
import javax.swing.JFrame;
import javax. swing.SwingUtilities;

/**
 * Entry point for the Tetris game application.  
 * Follows SRP:   only responsible for creating and showing the main window.
 */
public class Main {
    public static void main(String[] args) {
        // Run on EDT (Event Dispatch Thread) for thread safety
        SwingUtilities.invokeLater(() -> {
            JFrame window = new JFrame("Tetris - SOLID Edition");
            window.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            window.setResizable(false);

            // Create and add game panel
            GamePanel gamePanel = new GamePanel();
            window.add(gamePanel);
            window.pack();
            
            // NEW: Add window listener to cleanup on close
            window.addWindowListener(new WindowAdapter() {
                @Override
                public void windowClosing(WindowEvent e) {
                    gamePanel.stopGame(); // Stop game loop and clear session data
                    System.out.println("DEBUG: Window closing, all session data cleared");
                }
            });
            
            window.setLocationRelativeTo(null);
            window.setVisible(true);
            
            // Start game loop
            gamePanel.launchGame();
        });
    }
}