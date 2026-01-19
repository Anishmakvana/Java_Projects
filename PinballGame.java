import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class PinballGame extends JPanel implements ActionListener, KeyListener {

    private Timer timer;
    private int ballX, ballY, ballSpeedX, ballSpeedY;
    private final int BALL_SIZE = 20;
    private Rectangle paddle;
    private final int PADDLE_WIDTH = 80;
    private final int PADDLE_HEIGHT = 10;
    private boolean leftPressed, rightPressed;

    public PinballGame() {
        setPreferredSize(new Dimension(600, 400));
        setBackground(Color.BLACK);
        setFocusable(true);
        addKeyListener(this);

        // Initialize ball position and speed
        ballX = 300;
        ballY = 200;
        ballSpeedX = 3;
        ballSpeedY = -3;

        // Initialize paddle position
        paddle = new Rectangle(260, 370, PADDLE_WIDTH, PADDLE_HEIGHT);

        // Timer for game loop
        timer = new Timer(10, this);
        timer.start();
    }

    @Override
    public void paintComponent(Graphics g) {
        super.paintComponent(g);

        // Draw ball
        g.setColor(Color.WHITE);
        g.fillOval(ballX, ballY, BALL_SIZE, BALL_SIZE);

        // Draw paddle
        g.setColor(Color.GREEN);
        g.fillRect(paddle.x, paddle.y, paddle.width, paddle.height);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        // Move ball
        ballX += ballSpeedX;
        ballY += ballSpeedY;

        // Wall collision detection
        if (ballX <= 0 || ballX + BALL_SIZE >= getWidth()) {
            ballSpeedX = -ballSpeedX;
        }
        if (ballY <= 0) {
            ballSpeedY = -ballSpeedY;
        }

        // Paddle collision detection
        Rectangle ballRect = new Rectangle(ballX, ballY, BALL_SIZE, BALL_SIZE);
        if (ballRect.intersects(paddle)) {
            ballSpeedY = -ballSpeedY;
            ballY = paddle.y - BALL_SIZE; // prevent sticking
        }

        // Bottom of screen (missed paddle)
        if (ballY + BALL_SIZE >= getHeight()) {
            // Reset ball position
            ballX = 300;
            ballY = 200;
        }

        // Move paddle
        if (leftPressed && paddle.x > 0) {
            paddle.x -= 5;
        }
        if (rightPressed && paddle.x + paddle.width < getWidth()) {
            paddle.x += 5;
        }

        repaint();
    }

    @Override
    public void keyPressed(KeyEvent e) {
        if (e.getKeyCode() == KeyEvent.VK_LEFT) {
            leftPressed = true;
        } else if (e.getKeyCode() == KeyEvent.VK_RIGHT) {
            rightPressed = true;
        }
    }

    @Override
    public void keyReleased(KeyEvent e) {
        if (e.getKeyCode() == KeyEvent.VK_LEFT) {
            leftPressed = false;
        } else if (e.getKeyCode() == KeyEvent.VK_RIGHT) {
            rightPressed = false;
        }
    }

    @Override
    public void keyTyped(KeyEvent e) {
        // Not used
    }

    public static void main(String[] args) {
        JFrame frame = new JFrame("Simple Pinball Game");
        PinballGame game = new PinballGame();
        frame.add(game);
        frame.pack();
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }
}