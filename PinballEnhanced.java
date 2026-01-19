import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class PinballEnhanced extends JPanel {

    private Timer timer;
    private final double gravity = 0.15;

    // Ball properties
    private double[] ballPos = {0, 0};
    private double[] ballVel = {0, 0};
    private final int ballRadius = 12;

    // Launcher position
    private final int launcherX = 280;

    // Game state
    private int points = 0;
    private int lives = 3;

    // Paddle parameters
    private double paddleAngleLeft = 0;
    private double paddleAngleRight = 0;
    private boolean leftKeyPressed, rightKeyPressed, boostKeyPressed;

    // Lines for static boundaries and paddles
    private int[][] lines;

    // For smooth paddle control
    private final double paddleRotationSpeed = 0.02;

    // Constructor
    public PinballEnhanced() {
        setPreferredSize(new Dimension(600, 500));
        setBackground(new Color(30, 30, 30));
        setFocusable(true);
        addKeyListener(new KeyHandler());

        initLines();

        // Initialize ball position and velocity
        addNotify(); // called when added to container
        timer = new Timer(16, e -> updateGame());
        timer.start();
    }

    private void initLines() {
        // Initialize boundary lines
        lines = new int[][] {
            {0, 400, 600, 400},   // bottom
            {0, 0, 0, 500},       // left wall
            {600, 0, 600, 500},   // right wall
            {0, 0, 150, 150},     // top left diagonal
            {450, 150, 600, 0},   // top right diagonal
            // Additional lines for paddles
            {150, 150, 250, 250},
            {350, 250, 450, 150}
        };
    }

    @Override
    public void addNotify() {
        super.addNotify();
        resetBall();
    }

    private void resetBall() {
        ballPos[0] = launcherX;
        ballPos[1] = 100;
        ballVel[0] = 0;
        ballVel[1] = 0;
    }

    private void updateGame() {
        // Apply gravity
        ballVel[1] += gravity;

        // Update position
        ballPos[0] += ballVel[0];
        ballPos[1] += ballVel[1];

        // Wall collision detection
        if (ballPos[0] - ballRadius <= 0) {
            ballPos[0] = ballRadius;
            ballVel[0] = -ballVel[0];
        }
        if (ballPos[0] + ballRadius >= getWidth()) {
            ballPos[0] = getWidth() - ballRadius;
            ballVel[0] = -ballVel[0];
        }
        if (ballPos[1] - ballRadius <= 0) {
            ballPos[1] = ballRadius;
            ballVel[1] = -ballVel[1];
        }

        // Collision with lines
        checkLineCollisions();

        // Reset if ball falls below the screen
        if (ballPos[1] - ballRadius > getHeight()) {
            lives--;
            if (lives <= 0) {
                JOptionPane.showMessageDialog(this, "Game Over! Your score: " + points);
                lives = 3;
                points = 0;
            }
            resetBall();
        }

        // Control paddles
        controlPaddles();

        repaint();
    }

    private void checkLineCollisions() {
        for (int[] line : lines) {
            int x1 = line[0], y1 = line[1], x2 = line[2], y2 = line[3];

            // Check for collision with line segment
            if (lineSegmentCollision(x1, y1, x2, y2, ballPos[0], ballPos[1], ballRadius)) {
                // Reflect ball velocity
                double[] normal = getLineNormal(x1, y1, x2, y2);
                double dot = ballVel[0] * normal[0] + ballVel[1] * normal[1];
                ballVel[0] -= 2 * dot * normal[0];
                ballVel[1] -= 2 * dot * normal[1];

                // Slightly move ball out of collision to prevent sticking
                ballPos[0] += normal[0];
                ballPos[1] += normal[1];

                // Increase score on hitting certain lines
                if (points < 9999) points += 10;
            }
        }
    }

    private boolean lineSegmentCollision(double x1, double y1, double x2, double y2, double cx, double cy, double radius) {
        // Find closest point on line segment to circle center
        double t = ((cx - x1) * (x2 - x1) + (cy - y1) * (y2 - y1)) / Math.pow(distance(x1, y1, x2, y2), 2);
        t = Math.max(0, Math.min(1, t));
        double closestX = x1 + t * (x2 - x1);
        double closestY = y1 + t * (y2 - y1);
        double dist = distance(closestX, closestY, cx, cy);
        return dist <= radius;
    }

    private double distance(double x1, double y1, double x2, double y2) {
        return Math.hypot(x2 - x1, y2 - y1);
    }

    private double[] getLineNormal(int x1, int y1, int x2, int y2) {
        double dx = x2 - x1;
        double dy = y2 - y1;
        double length = Math.hypot(dx, dy);
        return new double[]{-dy / length, dx / length}; // normal vector
    }

    private void controlPaddles() {
        // Paddle rotation
        if (leftKeyPressed) {
            paddleAngleLeft -= paddleRotationSpeed;
        } else {
            paddleAngleLeft += paddleRotationSpeed;
        }
        if (rightKeyPressed) {
            paddleAngleRight += paddleRotationSpeed;
        } else {
            paddleAngleRight -= paddleRotationSpeed;
        }

        // Clamp angles for aesthetics
        paddleAngleLeft = Math.max(-0.5, Math.min(0.5, paddleAngleLeft));
        paddleAngleRight = Math.max(-0.5, Math.min(0.5, paddleAngleRight));
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        // Draw background
        g.setColor(new Color(50, 50, 50));
        g.fillRect(0, 0, getWidth(), getHeight());

        // Draw static lines (boundaries and paddles)
        g.setColor(Color.WHITE);
        for (int[] line : lines) {
            g.drawLine(line[0], line[1], line[2], line[3]);
        }

        // Draw ball
        g.setColor(Color.CYAN);
        int bx = (int) ballPos[0];
        int by = (int) ballPos[1];
        g.fillOval(bx - ballRadius, by - ballRadius, ballRadius * 2, ballRadius * 2);

        // Draw launcher
        g.setColor(Color.ORANGE);
        g.fillRect(launcherX - 10, 90, 20, 10);

        // Draw score and lives
        g.setColor(Color.WHITE);
        g.setFont(new Font("Arial", Font.BOLD, 14));
        g.drawString("Score: " + points, 10, 20);
        g.drawString("Lives: " + lives, 10, 40);

        // Draw game over message
        if (lives <= 0) {
            g.setFont(new Font("Arial", Font.BOLD, 36));
            g.drawString("GAME OVER", getWidth() / 2 - 100, getHeight() / 2);
        }
    }

    private class KeyHandler extends KeyAdapter {
        @Override
        public void keyPressed(KeyEvent e) {
            if (e.getKeyCode() == KeyEvent.VK_LEFT) {
                leftKeyPressed = true;
            } else if (e.getKeyCode() == KeyEvent.VK_RIGHT) {
                rightKeyPressed = true;
            } else if (e.getKeyCode() == KeyEvent.VK_SPACE) {
                // Launch the ball with a burst of velocity
                if (ballVel[1] == 0 && ballVel[0] == 0) {
                    ballVel[1] = -8;
                    ballVel[0] = (Math.random() - 0.5) * 4; // Slight variation
                }
            }
        }

        @Override
        public void keyReleased(KeyEvent e) {
            if (e.getKeyCode() == KeyEvent.VK_LEFT) {
                leftKeyPressed = false;
            } else if (e.getKeyCode() == KeyEvent.VK_RIGHT) {
                rightKeyPressed = false;
            }
        }
    }

    public static void main(String[] args) {
        JFrame frame = new JFrame("Pinball Deluxe");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.add(new PinballEnhanced());
        frame.pack();
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }
}