
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class Main extends JPanel implements ActionListener, KeyListener {

    private int ballX = 390;
    private int ballY = 450;
    private int ballSpeedX = 3;
    private int ballSpeedY = -3;

    private int paddleX = 350;
    private final int paddleY = 550;

    private final int paddleWidth = 100;
    private final int ballSize = 15;

    private final int rows = 5;
    private final int cols = 8;

    private final int brickWidth = 85;
    private final int brickHeight = 25;

    private boolean[][] bricks = new boolean[rows][cols];

    private int score = 0;
    private int lives = 3;

    private boolean playing = false;
    private boolean gameOver = false;
    private boolean won = false;

    private Timer timer;

    public Main() {
        setBackground(Color.BLACK);
        setFocusable(true);
        addKeyListener(this);

        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < cols; j++) {
                bricks[i][j] = true;
            }
        }

        timer = new Timer(10, this);
        timer.start();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        Graphics2D g2 = (Graphics2D) g;

        g2.setColor(Color.WHITE);
        g2.setFont(new Font("Arial", Font.BOLD, 18));
        g2.drawString("Score: " + score, 20, 25);
        g2.drawString("Lives: " + lives, 680, 25);

        // Draw bricks
        Color[] colors = {
                Color.RED, Color.ORANGE, Color.YELLOW,
                Color.GREEN, Color.CYAN
        };

        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < cols; j++) {

                if (bricks[i][j]) {
                    g2.setColor(colors[i]);

                    int x = 35 + j * (brickWidth + 5);
                    int y = 60 + i * (brickHeight + 5);

                    g2.fillRect(x, y, brickWidth, brickHeight);
                }
            }
        }

        // Draw paddle
        g2.setColor(Color.WHITE);
        g2.fillRoundRect(
                paddleX, paddleY,
                paddleWidth, 12, 10, 10
        );

        // Draw ball
        g2.setColor(Color.CYAN);
        g2.fillOval(ballX, ballY, ballSize, ballSize);

        if (!playing && !gameOver && !won) {
            showMessage(g2, "Press SPACE to Start");
        }

        if (gameOver) {
            showMessage(g2, "GAME OVER - Press ENTER");
        }

        if (won) {
            showMessage(g2, "YOU WON! - Press ENTER");
        }
    }

    private void showMessage(Graphics2D g2, String message) {
        g2.setColor(Color.WHITE);
        g2.setFont(new Font("Arial", Font.BOLD, 25));

        FontMetrics fm = g2.getFontMetrics();

        int x = (getWidth() - fm.stringWidth(message)) / 2;

        g2.drawString(message, x, 350);
    }

    private void moveBall() {

        ballX += ballSpeedX;
        ballY += ballSpeedY;

        // Left and right boundary
        if (ballX <= 0 || ballX >= getWidth() - ballSize) {
            ballSpeedX = -ballSpeedX;
        }

        // Top boundary
        if (ballY <= 0) {
            ballSpeedY = -ballSpeedY;
        }

        // Paddle collision
        if (ballY + ballSize >= paddleY &&
                ballY + ballSize <= paddleY + 12 &&
                ballX + ballSize >= paddleX &&
                ballX <= paddleX + paddleWidth &&
                ballSpeedY > 0) {

            ballSpeedY = -Math.abs(ballSpeedY);

            int hitPosition =
                    (ballX + ballSize / 2) -
                            (paddleX + paddleWidth / 2);

            ballSpeedX = hitPosition / 10;

            if (ballSpeedX == 0) {
                ballSpeedX = 1;
            }
        }

        // Brick collision
        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < cols; j++) {

                if (bricks[i][j]) {

                    int x = 35 + j * (brickWidth + 5);
                    int y = 60 + i * (brickHeight + 5);

                    Rectangle brick =
                            new Rectangle(x, y, brickWidth, brickHeight);

                    Rectangle ball =
                            new Rectangle(ballX, ballY, ballSize, ballSize);

                    if (ball.intersects(brick)) {

                        bricks[i][j] = false;
                        ballSpeedY = -ballSpeedY;
                        score += 10;
                    }
                }
            }
        }

        // Check win
        boolean remaining = false;

        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < cols; j++) {
                if (bricks[i][j]) {
                    remaining = true;
                }
            }
        }

        if (!remaining) {
            won = true;
            playing = false;
            timer.stop();
        }

        // Ball falls down
        if (ballY > getHeight()) {

            lives--;

            if (lives <= 0) {
                gameOver = true;
                playing = false;
                timer.stop();
            } else {
                resetBall();
            }
        }
    }

    private void resetBall() {
        ballX = 390;
        ballY = 450;
        ballSpeedX = 3;
        ballSpeedY = -3;
        paddleX = 350;
    }

    private void resetGame() {

        score = 0;
        lives = 3;

        ballX = 390;
        ballY = 450;

        ballSpeedX = 3;
        ballSpeedY = -3;

        paddleX = 350;

        gameOver = false;
        won = false;
        playing = false;

        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < cols; j++) {
                bricks[i][j] = true;
            }
        }

        timer.start();
        repaint();
    }

    @Override
    public void actionPerformed(ActionEvent e) {

        if (playing) {
            moveBall();
        }

        repaint();
    }

    @Override
    public void keyPressed(KeyEvent e) {

        int key = e.getKeyCode();

        if (key == KeyEvent.VK_LEFT) {
            paddleX = Math.max(0, paddleX - 25);
        }

        if (key == KeyEvent.VK_RIGHT) {
            paddleX = Math.min(
                    getWidth() - paddleWidth,
                    paddleX + 25
            );
        }

        if (key == KeyEvent.VK_SPACE &&
                !playing && !gameOver && !won) {
            playing = true;
        }

        if (key == KeyEvent.VK_ENTER &&
                (gameOver || won)) {
            resetGame();
        }

        repaint();
    }

    @Override
    public void keyReleased(KeyEvent e) {}

    @Override
    public void keyTyped(KeyEvent e) {}

    public static void main(String[] args) {

        JFrame frame = new JFrame("Brick Breaker Game");

        Main game = new Main();

        frame.add(game);

        frame.setSize(800, 650);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLocationRelativeTo(null);
        frame.setResizable(false);
        frame.setVisible(true);

        game.requestFocusInWindow();
    }
}
