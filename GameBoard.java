import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.util.ArrayList;
import java.util.Random;
import javax.swing.*;

public class GameBoard extends JPanel implements ActionListener {

    static final int SCREEN_WIDTH = 600;
    static final int SCREEN_HEIGHT = 600;
    static final int UNIT_SIZE = 25;
    static final int GAME_UNITS = (SCREEN_WIDTH * SCREEN_HEIGHT) / (UNIT_SIZE * UNIT_SIZE);
    static final int DELAY = 100;

    final int x[] = new int[GAME_UNITS];
    final int y[] = new int[GAME_UNITS];

    int bodyParts = 6;
    int applesEaten;
    int appleX;
    int appleY;
    char direction = 'R';
    boolean running = false;

    int highScore = 0;
    final String HIGH_SCORE_FILE = "highscore.txt";

    Timer timer;
    Random random;

    JButton restartButton;
    ArrayList<Integer> scoreHistory = new ArrayList<>();

    public GameBoard() {
        random = new Random();
        loadHighScore();

        this.setPreferredSize(new Dimension(SCREEN_WIDTH, SCREEN_HEIGHT));
        this.setBackground(Color.black);
        this.setFocusable(true);
        this.setLayout(null);
        this.addKeyListener(new MyKeyAdapter());

        restartButton = new JButton("Restart");
        restartButton.setBounds(SCREEN_WIDTH / 2 - 60, SCREEN_HEIGHT / 2 + 80, 120, 30);
        restartButton.setFocusable(false);
        restartButton.setVisible(false);
        restartButton.addActionListener(e -> startGame());
        this.add(restartButton);

        startGame();
    }

    public void startGame() {
        newApple();
        running = true;
        bodyParts = 6;
        applesEaten = 0;
        direction = 'R';
        scoreHistory.clear();
        restartButton.setVisible(false);

        // Snake starts below scoreboard area
        int startY = UNIT_SIZE * 4; // ~100px from top
        for (int i = 0; i < bodyParts; i++) {
            x[i] = 100 - (i * UNIT_SIZE);
            y[i] = startY;
        }

        timer = new Timer(DELAY, this);
        timer.start();
    }

    public void paintComponent(Graphics g) {
        super.paintComponent(g);
        draw(g);
    }

    public void draw(Graphics g) {
        if (running) {
            // Background grid lines
            g.setColor(Color.DARK_GRAY);
            for (int i = 0; i < SCREEN_HEIGHT / UNIT_SIZE; i++) {
                g.drawLine(i * UNIT_SIZE, 0, i * UNIT_SIZE, SCREEN_HEIGHT);
                g.drawLine(0, i * UNIT_SIZE, SCREEN_WIDTH, i * UNIT_SIZE);
            }

            // Apple
            g.setColor(Color.green);
            g.fillOval(appleX, appleY, UNIT_SIZE, UNIT_SIZE);

            // Snake
            for (int i = 0; i < bodyParts; i++) {
                if (i == 0) { // Head
                    g.setColor(Color.white);
                    g.fillRoundRect(x[i], y[i], UNIT_SIZE, UNIT_SIZE, 10, 10);
                    g.setColor(Color.black);
                    g.fillOval(x[i] + UNIT_SIZE / 4, y[i] + UNIT_SIZE / 4, UNIT_SIZE / 5, UNIT_SIZE / 5);
                } else { // Body
                    g.setColor(new Color(200, 200, 200));
                    g.fillRoundRect(x[i], y[i], UNIT_SIZE, UNIT_SIZE, 10, 10);
                }
            }

            // Scoreboard at top left
            g.setColor(Color.white);
            g.setFont(new Font("Ink Free", Font.BOLD, 20));
            g.drawString("Score: " + applesEaten, 10, 20);
            g.drawString("High Score: " + highScore, 10, 40);

        } else {
            gameOver(g);
        }
    }

    public void newApple() {
        appleX = random.nextInt(SCREEN_WIDTH / UNIT_SIZE) * UNIT_SIZE;
        appleY = random.nextInt(SCREEN_HEIGHT / UNIT_SIZE) * UNIT_SIZE;
    }

    public void move() {
        for (int i = bodyParts; i > 0; i--) {
            x[i] = x[i - 1];
            y[i] = y[i - 1];
        }
        switch (direction) {
            case 'U' -> y[0] -= UNIT_SIZE;
            case 'D' -> y[0] += UNIT_SIZE;
            case 'L' -> x[0] -= UNIT_SIZE;
            case 'R' -> x[0] += UNIT_SIZE;
        }
    }

    public void checkApple() {
        if (x[0] == appleX && y[0] == appleY) {
            bodyParts++;
            applesEaten++;
            scoreHistory.add(applesEaten);
            if (applesEaten > highScore) {
                highScore = applesEaten;
                saveHighScore();
            }
            newApple();
        }
    }

    public void checkCollisions() {
        for (int i = bodyParts; i > 0; i--) {
            if (x[0] == x[i] && y[0] == y[i]) {
                running = false;
            }
        }
        if (x[0] < 0 || x[0] >= SCREEN_WIDTH || y[0] < 0 || y[0] >= SCREEN_HEIGHT) {
            running = false;
        }
        if (!running) {
            timer.stop();
            restartButton.setVisible(true);
        }
    }

 public void gameOver(Graphics g) {
    g.setColor(Color.red);
    g.setFont(new Font("Ink Free", Font.BOLD, 75));
    FontMetrics metrics = getFontMetrics(g.getFont());
    g.drawString("Game Over", (SCREEN_WIDTH - metrics.stringWidth("Game Over")) / 2, SCREEN_HEIGHT / 2);

    // Motivational line
    g.setFont(new Font("Ink Free", Font.BOLD, 30));
    g.setColor(Color.orange);
    FontMetrics metrics2 = getFontMetrics(g.getFont());
    String motivationalText = "The best players never quit, they restart!.";
    g.drawString(motivationalText, (SCREEN_WIDTH - metrics2.stringWidth(motivationalText)) / 2, SCREEN_HEIGHT / 2 + 50);

    // Scoreboard in top-left
    g.setFont(new Font("Ink Free", Font.BOLD, 20));
    g.setColor(Color.white);
    String scoreText = "Score: " + applesEaten;
    String highScoreText = "High Score: " + highScore;
    g.drawString(scoreText, 10, 20);
    g.drawString(highScoreText, 10, 40);
}


    private void saveHighScore() {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(HIGH_SCORE_FILE))) {
            writer.write(String.valueOf(highScore));
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void loadHighScore() {
        File file = new File(HIGH_SCORE_FILE);
        if (file.exists()) {
            try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
                highScore = Integer.parseInt(reader.readLine());
            } catch (IOException | NumberFormatException e) {
                highScore = 0;
            }
        }
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (running) {
            move();
            checkApple();
            checkCollisions();
        }
        repaint();
    }

    public class MyKeyAdapter extends KeyAdapter {
        @Override
        public void keyPressed(KeyEvent e) {
            switch (e.getKeyCode()) {
                case KeyEvent.VK_LEFT -> { if (direction != 'R') direction = 'L'; }
                case KeyEvent.VK_RIGHT -> { if (direction != 'L') direction = 'R'; }
                case KeyEvent.VK_UP -> { if (direction != 'D') direction = 'U'; }
                case KeyEvent.VK_DOWN -> { if (direction != 'U') direction = 'D'; }
                case KeyEvent.VK_R -> { if (!running) startGame(); } // Restart with R
            }
        }
    }
}
