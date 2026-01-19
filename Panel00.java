import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Fully corrected Panel00 based on the analysis:
 * - No use of indexOf(new int[]{...}) for paddle detection.
 * - Physics updated in Timer (not in paintComponent).
 * - Static segments drawn separately from paddles.
 * - Proper damping (< 1) on collisions.
 * - Paddle collisions identified by index (0 and 1).
 * - Panel requests focus so KeyListener works.
 */
public class Panel00 extends JPanel implements ActionListener, KeyListener {

    private final Timer timer = new Timer(16, this); // ~60 FPS
    private final double GRAVITY = 0.15;
    private final int BALL_RADIUS = 10;
    private final int LAUNCHER_X = 280;

    private double ballX, ballY;
    private double velX, velY;

    private int resets = 0;

    // Paddle
    private final double paddleLength = 130;
    private double leftAngle = 0.3;
    private double rightAngle = 0.3;
    private boolean leftPressed = false;
    private boolean rightPressed = false;

    // Launcher spring
    private double springRest = 400, springPos = 450, springVel = 0;
    private boolean springLocked = false;

    // All segments (first two are paddles)
    private final List<int[]> segments = new ArrayList<>();

    private final int[][] presetLines = {
            {0, 400, 135, 450, 1},
            {135, 450, 270, 400, 1},
            {270, 0, 300, 20, 1},
            {291, 0, 291, 150, 1},
            {-1, 0, 270, 0, 1},
            {0, -1, 0, 500, 1}
    };

    private final int[][] ballObstacles = {
            {80, 80, 30, 50},
            {230, 280, 20, 200},
            {50, 200, 25, 100},
            {200, 100, 10, 500}
    };

    private Point leftPivot;
    private Point rightPivot;

    public Panel00() {
        setFocusable(true);
        addKeyListener(this);
        setPreferredSize(new Dimension(600, 500));

        ballX = LAUNCHER_X;
        ballY = 120;
        velX = 0;
        velY = 0;

        for (int[] pl : presetLines) {
            segments.add(new int[]{pl[0], pl[1], pl[2], pl[3]});
        }

        leftPivot = new Point(presetLines[0][0], presetLines[0][1]);
        rightPivot = new Point(presetLines[1][2], presetLines[1][3]);

        int sides = 13;
        for (int[] obs : ballObstacles) {
            int cx = obs[0], cy = obs[1], r = obs[2];
            for (int i = 0; i < sides; i++) {
                double a1 = i * 2 * Math.PI / sides;
                double a2 = (i + 1) * 2 * Math.PI / sides;
                int x1 = cx + (int) (r * Math.cos(a1));
                int y1 = cy + (int) (r * Math.sin(a1));
                int x2 = cx + (int) (r * Math.cos(a2));
                int y2 = cy + (int) (r * Math.sin(a2));
                segments.add(new int[]{x1, y1, x2, y2});
            }
        }

        timer.start();
    }

    @Override
    protected void paintComponent(Graphics g0) {
        super.paintComponent(g0);
        Graphics2D g = (Graphics2D) g0;
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Draw static segments (skip paddles)
        g.setColor(Color.BLACK);
        for (int i = 2; i < segments.size(); i++) {
            int[] s = segments.get(i);
            g.drawLine(s[0], s[1], s[2], s[3]);
        }

        // Update paddle segments
        int lx2 = (int) (leftPivot.x + Math.cos(leftAngle) * paddleLength);
        int ly2 = (int) (leftPivot.y + Math.sin(leftAngle) * paddleLength);
        int rx1 = (int) (rightPivot.x - Math.cos(rightAngle) * paddleLength);
        int ry1 = (int) (rightPivot.y + Math.sin(rightAngle) * paddleLength);

        segments.set(0, new int[]{leftPivot.x, leftPivot.y, lx2, ly2});
        segments.set(1, new int[]{rx1, ry1, rightPivot.x, rightPivot.y});

        g.setStroke(new BasicStroke(4f));
        g.setColor(new Color(30, 120, 200));
        g.drawLine(leftPivot.x, leftPivot.y, lx2, ly2);
        g.drawLine(rx1, ry1, rightPivot.x, rightPivot.y);

        // Draw launcher
        g.setColor(Color.DARK_GRAY);
        g.drawLine(LAUNCHER_X, (int) springRest, LAUNCHER_X, (int) springPos);

        // Draw ball
        g.setColor(Color.BLUE);
        g.fillOval((int) (ballX - BALL_RADIUS), (int) (ballY - BALL_RADIUS), BALL_RADIUS * 2, BALL_RADIUS * 2);

        g.setColor(Color.BLACK);
        g.drawString("Resets: " + resets, 10, 20);
    }

    private void updatePhysics() {
        velY += GRAVITY;
        ballX += velX;
        ballY += velY;

        if (ballX - BALL_RADIUS <= 0) {
            ballX = BALL_RADIUS;
            velX = -velX * 0.9;
        }
        if (ballX + BALL_RADIUS >= getWidth()) {
            ballX = getWidth() - BALL_RADIUS;
            velX = -Math.abs(velX) * 0.9;
        }

        if (ballY > getHeight() + 200) {
            resetBall();
            return;
        }

        if (Math.abs(ballX - LAUNCHER_X) < 6 && ballY > springPos - 1) {
            if (springLocked) {
                ballY = springPos;
                velY = 0;
            } else {
                velY = -Math.max(8, Math.abs(springVel));
            }
        }

        if (!springLocked) {
            springVel *= 0.95;
            springVel -= (springPos - springRest) / 30.0;
            springPos += springVel;
        }

        double angChange = 0.08;
        leftAngle = leftPressed ? Math.max(-0.5, leftAngle - angChange) : Math.min(0.5, leftAngle + angChange);
        rightAngle = rightPressed ? Math.max(-0.5, rightAngle - angChange) : Math.min(0.5, rightAngle + angChange);

        for (int i = 0; i < segments.size(); i++) {
            int[] s = segments.get(i);
            handleSegmentCollision(i, s[0], s[1], s[2], s[3]);
        }

        velX *= 0.999;
        velY *= 0.999;
    }

    private void handleSegmentCollision(int index, int x1, int y1, int x2, int y2) {
        double vx = x2 - x1;
        double vy = y2 - y1;
        double wx = ballX - x1;
        double wy = ballY - y1;
        double len2 = vx * vx + vy * vy;
        if (len2 == 0) return;

        double t = (wx * vx + wy * vy) / len2;
        t = Math.max(0, Math.min(1, t));

        double px = x1 + t * vx;
        double py = y1 + t * vy;

        double dx = ballX - px;
        double dy = ballY - py;
        double dist2 = dx * dx + dy * dy;

        if (dist2 <= BALL_RADIUS * BALL_RADIUS) {
            double dist = Math.sqrt(Math.max(1e-8, dist2));
            double nx = dx / dist;
            double ny = dy / dist;

            double vdotn = velX * nx + velY * ny;
            velX = (velX - 2 * vdotn * nx) * 0.95;
            velY = (velY - 2 * vdotn * ny) * 0.95;

            double push = BALL_RADIUS - dist + 0.5;
            ballX += nx * push;
            ballY += ny * push;

            if (index < 2) { // paddle
                double tangential = 0.6;
                velX += -ny * tangential;
                velY += nx * tangential;
            }
        }
    }

    private void resetBall() {
        ballX = LAUNCHER_X;
        ballY = getHeight() / 2.0;
        velX = 0;
        velY = 0;
        resets++;
    }

    @Override public void keyTyped(KeyEvent e) {}

    @Override
    public void keyPressed(KeyEvent e) {
        switch (e.getKeyCode()) {
            case KeyEvent.VK_DOWN -> { springLocked = true; springVel -= 1.5; }
            case KeyEvent.VK_LEFT -> leftPressed = true;
            case KeyEvent.VK_RIGHT -> rightPressed = true;
            case KeyEvent.VK_R -> resetBall();
        }
    }

    @Override
    public void keyReleased(KeyEvent e) {
        switch (e.getKeyCode()) {
            case KeyEvent.VK_DOWN -> springLocked = false;
            case KeyEvent.VK_LEFT -> leftPressed = false;
            case KeyEvent.VK_RIGHT -> rightPressed = false;
        }
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        updatePhysics();
        repaint();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame f = new JFrame("Pinball Game");
            Panel00 p = new Panel00();
            f.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            f.add(p);
            f.pack();
            f.setLocationRelativeTo(null);
            f.setVisible(true);
            p.requestFocusInWindow();
        });
    }
}
