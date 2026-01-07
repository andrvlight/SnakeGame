package game;

import db.HighscoreRepository;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class GamePanel extends JPanel implements ActionListener, KeyListener {

    private static final int TILE_SIZE = 20;
    private static final int GRID_WIDTH = 30;
    private static final int GRID_HEIGHT = 20;
    private static final int PANEL_WIDTH = GRID_WIDTH * TILE_SIZE;
    private static final int PANEL_HEIGHT = GRID_HEIGHT * TILE_SIZE;

    private static final int DELAY = 120;

    private static class Segment {
        int x, y;
        Segment(int x, int y) { this.x = x; this.y = y; }
    }

    private final List<Segment> snake = new ArrayList<>();
    private int dirX = 1;
    private int dirY = 0;

    private Segment food;
    private final Random random = new Random();

    private Timer timer;
    private boolean running = false;
    private int score = 0;

    private Level[] allLevels;
    private Level currentLevel;
    
    private int countdown = 0;
    private boolean countdownActive = false;

    public GamePanel() {
        setPreferredSize(new Dimension(PANEL_WIDTH, PANEL_HEIGHT));
        setBackground(Color.BLACK);
        setFocusable(true);
        addKeyListener(this);

        allLevels = Level.createAllLevels(GRID_WIDTH, GRID_HEIGHT);
    }

    public void startGame() {
        snake.clear();
        
        currentLevel = allLevels[random.nextInt(allLevels.length)];
        
        Level.Position spawnPos = currentLevel.findSafeSpawnPosition();
        int startX = spawnPos.x;
        int startY = spawnPos.y;
        
        snake.add(new Segment(startX, startY));
        snake.add(new Segment(startX - 1, startY));

        dirX = 1;
        dirY = 0;

        score = 0;
        running = false;
        countdownActive = true;
        countdown = 3;

        placeFoodSafely();

        if (timer != null) {
            timer.stop();
        }
        timer = new Timer(DELAY, this);
        timer.start();

        requestFocusInWindow();
        repaint();
    }

    private void placeFoodSafely() {
        int attempts = 0;
        int maxAttempts = 500;

        while (attempts < maxAttempts) {
            int fx = random.nextInt(GRID_WIDTH);
            int fy = random.nextInt(GRID_HEIGHT);
            
            boolean onSnake = false;
            for (Segment s : snake) {
                if (s.x == fx && s.y == fy) {
                    onSnake = true;
                    break;
                }
            }
            
            if (!onSnake && currentLevel.isValidPosition(fx, fy)) {
                List<Level.Position> snakePositions = new ArrayList<>();
                for (Segment s : snake) {
                    snakePositions.add(new Level.Position(s.x, s.y));
                }
                
                Segment head = snake.get(0);
                if (currentLevel.isReachable(head.x, head.y, fx, fy, snakePositions)) {
                    food = new Segment(fx, fy);
                    return;
                }
            }
            attempts++;
        }
        
        Segment head = snake.get(0);
        for (int radius = 1; radius < Math.max(GRID_WIDTH, GRID_HEIGHT); radius++) {
            for (int dx = -radius; dx <= radius; dx++) {
                for (int dy = -radius; dy <= radius; dy++) {
                    if (Math.abs(dx) == radius || Math.abs(dy) == radius) {
                        int fx = head.x + dx;
                        int fy = head.y + dy;
                        
                        if (currentLevel.isValidPosition(fx, fy)) {
                            boolean onSnake = false;
                            for (Segment s : snake) {
                                if (s.x == fx && s.y == fy) {
                                    onSnake = true;
                                    break;
                                }
                            }
                            if (!onSnake) {
                                food = new Segment(fx, fy);
                                return;
                            }
                        }
                    }
                }
            }
        }
        
        food = new Segment(GRID_WIDTH / 2, GRID_HEIGHT / 2);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        if (currentLevel != null) {
            g.setColor(new Color(139, 69, 19));
            for (Level.Rock rock : currentLevel.getRocks()) {
                g.fillRect(rock.x * TILE_SIZE, rock.y * TILE_SIZE, 
                          TILE_SIZE, TILE_SIZE);
                g.setColor(new Color(101, 50, 10));
                g.drawRect(rock.x * TILE_SIZE, rock.y * TILE_SIZE, 
                          TILE_SIZE - 1, TILE_SIZE - 1);
                g.setColor(new Color(139, 69, 19));
            }
        }

        if (food != null) {
            g.setColor(Color.RED);
            g.fillOval(food.x * TILE_SIZE + 2, food.y * TILE_SIZE + 2, 
                      TILE_SIZE - 4, TILE_SIZE - 4);
        }

        for (int i = 0; i < snake.size(); i++) {
            Segment s = snake.get(i);
            if (i == 0) {
                g.setColor(new Color(0, 255, 0));
            } else {
                g.setColor(new Color(0, 180, 0));
            }
            g.fillRect(s.x * TILE_SIZE, s.y * TILE_SIZE, TILE_SIZE, TILE_SIZE);
            g.setColor(Color.DARK_GRAY);
            g.drawRect(s.x * TILE_SIZE, s.y * TILE_SIZE, 
                      TILE_SIZE - 1, TILE_SIZE - 1);
        }

        g.setColor(Color.WHITE);
        g.setFont(new Font("Arial", Font.BOLD, 14));
        g.drawString("Score: " + score, 10, 20);
        if (currentLevel != null) {
            g.drawString("Level: " + currentLevel.getLevelNumber(), 
                        PANEL_WIDTH - 80, 20);
        }

        if (countdownActive && countdown > 0) {
            g.setColor(new Color(255, 215, 0)); 
            g.setFont(new Font("Arial", Font.BOLD, 72));
            String countText = String.valueOf(countdown);
            FontMetrics fm = g.getFontMetrics();
            int textWidth = fm.stringWidth(countText);
            int textHeight = fm.getHeight();
            
            g.setColor(new Color(0, 0, 0, 150));
            g.drawString(countText, 
                        (PANEL_WIDTH - textWidth) / 2 + 3, 
                        (PANEL_HEIGHT + textHeight) / 2 + 3);
            
            g.setColor(new Color(255, 215, 0));
            g.drawString(countText, 
                        (PANEL_WIDTH - textWidth) / 2, 
                        (PANEL_HEIGHT + textHeight) / 2);
        } else if (countdownActive && countdown == 0) {
            g.setColor(new Color(0, 255, 0)); 
            g.setFont(new Font("Arial", Font.BOLD, 48));
            String goText = "GO!";
            FontMetrics fm = g.getFontMetrics();
            int textWidth = fm.stringWidth(goText);
            int textHeight = fm.getHeight();
            
            g.setColor(new Color(0, 0, 0, 150));
            g.drawString(goText, 
                        (PANEL_WIDTH - textWidth) / 2 + 2, 
                        (PANEL_HEIGHT + textHeight) / 2 + 2);
            
            g.setColor(new Color(0, 255, 0));
            g.drawString(goText, 
                        (PANEL_WIDTH - textWidth) / 2, 
                        (PANEL_HEIGHT + textHeight) / 2);
        }

        if (!running && timer != null && !countdownActive) {
            g.setColor(Color.RED);
            g.setFont(new Font("Arial", Font.BOLD, 24));
            String gameOverText = "Game Over!";
            FontMetrics fm = g.getFontMetrics();
            int textWidth = fm.stringWidth(gameOverText);
            g.drawString(gameOverText, 
                        (PANEL_WIDTH - textWidth) / 2, 
                        PANEL_HEIGHT / 2);
        }
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (countdownActive) {
            handleCountdown();
        } else if (running) {
            moveSnake();
        }
        repaint();
    }
    
    private void handleCountdown() {
        if (timer.getDelay() != 1000) {
            timer.setDelay(1000); 
        }
        
        if (countdown > 0) {
            countdown--;
        } else {
            countdownActive = false;
            running = true;
            timer.setDelay(DELAY); 
        }
    }

    private void moveSnake() {
        if (snake.isEmpty()) return;

        Segment head = snake.get(0);
        int nx = head.x + dirX;
        int ny = head.y + dirY;

        if (nx < 0 || ny < 0 || nx >= GRID_WIDTH || ny >= GRID_HEIGHT) {
            gameOver();
            return;
        }

        if (currentLevel.isRock(nx, ny)) {
            gameOver();
            return;
        }

        for (Segment s : snake) {
            if (s.x == nx && s.y == ny) {
                gameOver();
                return;
            }
        }

        snake.add(0, new Segment(nx, ny));

        if (food != null && food.x == nx && food.y == ny) {
            score++;
            placeFoodSafely();
        } else {
            snake.remove(snake.size() - 1);
        }
    }

    private void gameOver() {
        running = false;
        if (timer != null) {
            timer.stop();
        }

        String name = JOptionPane.showInputDialog(
                this,
                "Game over! Your score: " + score + "\nEnter your name:",
                "Game Over",
                JOptionPane.PLAIN_MESSAGE
        );

        if (name != null && !name.isBlank()) {
            HighscoreRepository.saveScore(name.trim(), score);
        }
    }

    @Override
    public void keyPressed(KeyEvent e) {
        if (countdownActive) {
            return;
        }
        
        int key = e.getKeyCode();

        if ((key == KeyEvent.VK_W || key == KeyEvent.VK_UP) && dirY != 1) {
            dirX = 0; dirY = -1;
        } else if ((key == KeyEvent.VK_S || key == KeyEvent.VK_DOWN) && dirY != -1) {
            dirX = 0; dirY = 1;
        } else if ((key == KeyEvent.VK_A || key == KeyEvent.VK_LEFT) && dirX != 1) {
            dirX = -1; dirY = 0;
        } else if ((key == KeyEvent.VK_D || key == KeyEvent.VK_RIGHT) && dirX != -1) {
            dirX = 1; dirY = 0;
        }
    }

    @Override public void keyReleased(KeyEvent e) {}
    @Override public void keyTyped(KeyEvent e) {}
}