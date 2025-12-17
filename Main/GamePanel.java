package Main;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;

/**
 * Main game panel hosting loop and rendering.
 * Adds ESC exit handling via ExitRequest flag checked in update().
 */
public class GamePanel extends JPanel implements Runnable {

    public static final int SCREEN_WIDTH = 1500;
    public static final int SCREEN_HEIGHT = 720;
    private static final int FPS = 60;

    private Thread gameThread;
    private final PlayManager playManager;
    private final InputHandler inputHandler;
    private volatile boolean running;

    public GamePanel() {
        this.setPreferredSize(new Dimension(SCREEN_WIDTH, SCREEN_HEIGHT));
        this.setBackground(Color.BLACK);
        this.setLayout(null);
        this.setFocusable(true);

        this.inputHandler = new InputHandler();
        this.playManager = new PlayManager(inputHandler);
        this.addKeyListener(inputHandler);

        this.running = false;
    }

    public void launchGame() {
        if (gameThread == null || !gameThread.isAlive()) {
            running = true;
            gameThread = new Thread(this);
            gameThread.start();
        }
    }

    public void stopGame() {
        running = false;
        if (gameThread != null) {
            try {
                gameThread.join(1000);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
        System.out.println("DEBUG: Game stopped, session data cleared");
    }

    @Override
    public void run() {
        double drawInterval = 1_000_000_000.0 / FPS;
        double delta = 0;
        long lastTime = System.nanoTime();

        while (running) {
            long currentTime = System.nanoTime();
            delta += (currentTime - lastTime) / drawInterval;
            lastTime = currentTime;

            if (delta >= 1) {
                update();
                repaint();
                delta--;
            }
        }
    }

    private void update() {
        // ESC handling: exit immediately
        if (inputHandler.isEscapeJustPressed()) {
            inputHandler.consumeEscape();
            // Stop loop and exit on EDT
            stopGame();
            SwingUtilities.getWindowAncestor(this).dispose();
            System.exit(0);
            return;
        }

        playManager.update();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        playManager.draw(g2);
    }
}