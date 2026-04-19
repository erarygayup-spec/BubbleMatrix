import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.Point2D;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class BubbleMatrix extends JPanel implements ActionListener, KeyListener {
    // Game Settings
    private int width;
    private int height;
    private int lives = 10;
    private int score = 0;
    private long startTime;
    private boolean isGameOver = false;
    private boolean gameStarted = false;
    private String mode = "EASY"; // EASY, MODERATE, HARD, BOSS, SURVIVAL
    private int spawnRate = 2;

    // Components
    private Timer gameTimer;
    private List<Bubble> bubbles = new ArrayList<>();
    private List<MatrixChar> matrixChars = new ArrayList<>();
    private List<Particle> particles = new ArrayList<>();
    private Monster monster;
    private JTextField inputField;
    private Random random = new Random();
    private StringBuilder currentInput = new StringBuilder();

    // Word Banks
    private String[] shortWords = {"cat", "dog", "sun", "code", "java", "link"};
    private String[] longWords = {"algorithm", "polymorphism", "framework", "interface", "abstract"};

    public BubbleMatrix(int screenWidth, int screenHeight) {
        this.width = screenWidth;
        this.height = screenHeight;
        this.setPreferredSize(new Dimension(width, height));
        this.setBackground(Color.BLACK); // Matrix Black
        this.setLayout(null);

        // Initialize matrix rain
        for (int i = 0; i < 100; i++) {
            spawnMatrixChar();
        }

        // Setup key listener
        this.setFocusable(true);
        this.addKeyListener(this);
        
        inputField = new JTextField();
        inputField.setBounds(300, 530, 200, 30);
        inputField.setEnabled(false);
        inputField.setVisible(false);
        this.add(inputField);

        startTime = System.currentTimeMillis();
        gameTimer = new Timer(20, this); // ~50 FPS
        gameTimer.start();
        
        // Initializing game start
        chooseDifficulty();
    }

    private void chooseDifficulty() {
        String[] options = {"Easy", "Moderate", "Hard", "Boss", "Survival"};
        int choice = JOptionPane.showOptionDialog(null, "Select Difficulty", "BubbleMatrix",
                JOptionPane.DEFAULT_OPTION, JOptionPane.INFORMATION_MESSAGE, null, options, options[0]);
        
        if (choice != -1) {
            mode = options[choice].toUpperCase();
            switch (mode) {
                case "EASY": spawnRate = 1; lives = 10; break;
                case "MODERATE": spawnRate = 2; lives = 10; break;
                case "HARD": spawnRate = 3; lives = 10; break;
                case "BOSS": spawnRate = 2; monster = new Monster(); lives = 15; break;
                case "SURVIVAL": spawnRate = 2; lives = 10; break;
            }
        }
    }

    private void spawnBubble() {
        int speed = 2;
        String word = shortWords[random.nextInt(shortWords.length)];

        // Difficulty Logic
        switch (mode) {
            case "MODERATE": speed = 3; break;
            case "HARD": speed = 5; break;
            case "BOSS": speed = 4; word = longWords[random.nextInt(longWords.length)]; break;
            case "SURVIVAL":
                long elapsed = (System.currentTimeMillis() - startTime) / 1000;
                speed = 2 + (int)(elapsed / 30); // Speed up every 30s
                if (elapsed > 60) word = longWords[random.nextInt(longWords.length)];
                break;
        }

        bubbles.add(new Bubble(random.nextInt(width - 100), 0, word, speed));
    }

    private void spawnMatrixChar() {
        int speed = random.nextInt(3) + 1; // 1 to 3
        Color color = random.nextBoolean() ? Color.GREEN : Color.CYAN;
        matrixChars.add(new MatrixChar(random.nextInt(width), random.nextInt(height), (char)(random.nextInt(26) + 'a'), speed, color));
    }

    private void checkWord(String typed) {
        for (int i = 0; i < bubbles.size(); i++) {
            if (bubbles.get(i).word.equalsIgnoreCase(typed)) {
                Bubble b = bubbles.get(i);
                // Spawn particles
                for (int j = 0; j < 15; j++) {
                    particles.add(new Particle(b.x + 40, b.y + 40, random.nextInt(12) - 6, random.nextInt(12) - 6));
                }
                bubbles.remove(i);
                score += 10;
                currentInput.setLength(0);
                return;
            }
        }
    }
    
    private boolean isValidPrefix(String prefix) {
        for (Bubble b : bubbles) {
            if (b.word.toLowerCase().startsWith(prefix.toLowerCase())) {
                return true;
            }
        }
        return false;
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        if (!gameStarted) {
            drawHomepage(g2);
            return;
        }

        if (isGameOver) {
            drawGameOver(g2);
            return;
        }

        // Draw Gradient Background
        GradientPaint gp = new GradientPaint(0, 0, Color.BLACK, 0, height, new Color(0, 20, 40));
        g2.setPaint(gp);
        g2.fillRect(0, 0, width, height);

        // Draw Matrix Rain Background
        g2.setFont(new Font("Monospaced", Font.PLAIN, 14));
        for (MatrixChar mc : matrixChars) {
            g2.setColor(mc.color);
            g2.drawString(String.valueOf(mc.c), mc.x, mc.y);
        }

        // Draw UI
        g2.setColor(Color.WHITE);
        g2.setFont(new Font("Arial", Font.BOLD, 18));
        g2.drawString("Score: " + score, 20, 30);
        g2.setColor(Color.RED);
        g2.drawString("Lives: " + "❤️".repeat(Math.max(0, lives)), 20, 60);
        g2.setColor(Color.CYAN);
        g2.drawString("Mode: " + mode, 20, 90);
        
        // Draw current input letters as ammo - CENTERED AT BOTTOM
        g2.setColor(Color.YELLOW);
        g2.setFont(new Font("Arial", Font.BOLD, 32));
        String letterText = "Letters: " + currentInput.toString().toUpperCase();
        FontMetrics fm = g2.getFontMetrics();
        int textWidth = fm.stringWidth(letterText);
        int centerX = (width - textWidth) / 2;
        g2.drawString(letterText, centerX, height - 50);

        // Draw Particles
        for (Particle p : particles) {
            g2.setColor(new Color(0, 255, 255, Math.max(0, p.life * 25)));
            g2.fillOval(p.x, p.y, 5, 5);
        }

        // Draw Monster in Boss Mode
        if (monster != null) {
            monster.draw(g2);
        }

        // Draw Bubbles with bubble shape
        for (Bubble b : bubbles) {
            g2.setColor(new Color(0, 150, 255, 100)); // Glow
            g2.fillOval(b.x + (int)b.offsetX - 5, b.y - 5, 90, 90);
            
            // Bubble gradient
            RadialGradientPaint bubblePaint = new RadialGradientPaint(
                new Point2D.Float(b.x + (int)b.offsetX + 40, b.y + 30), 40,
                new float[]{0.0f, 1.0f},
                new Color[]{new Color(100, 200, 255, 200), new Color(0, 100, 200, 150)}
            );
            g2.setPaint(bubblePaint);
            g2.rotate(b.angle, b.x + (int)b.offsetX + 40, b.y + 40);
            g2.fillOval(b.x + (int)b.offsetX, b.y, 80, 80);
            
            // Highlight
            g2.setColor(new Color(255, 255, 255, 150));
            g2.fillOval(b.x + (int)b.offsetX + 15, b.y + 15, 30, 20);
            
            g2.setColor(Color.WHITE);
            g2.drawOval(b.x + (int)b.offsetX, b.y, 80, 80);
            g2.drawString(b.word, b.x + (int)b.offsetX + 15, b.y + 45);
            g2.rotate(-b.angle, b.x + (int)b.offsetX + 40, b.y + 40); // Reset rotation
        }
    }
    
    private void drawHomepage(Graphics2D g2) {
        // Draw multi-layer gradient background
        GradientPaint gp1 = new GradientPaint(0, 0, new Color(0, 10, 30), width, 0, new Color(20, 0, 40));
        g2.setPaint(gp1);
        g2.fillRect(0, 0, width, height);
        
        GradientPaint gp2 = new GradientPaint(0, 0, new Color(0, 0, 0, 0), 0, height, new Color(0, 50, 100, 80));
        g2.setPaint(gp2);
        g2.fillRect(0, 0, width, height);
        
        // Draw animated matrix rain
        long time = System.currentTimeMillis();
        g2.setFont(new Font("Monospaced", Font.PLAIN, 16));
        for (int i = 0; i < 80; i++) {
            int x = (int)((i * width / 10 + time / 20) % width);
            int y = (int)((i * height / 8 + time / 30) % height);
            g2.setColor(new Color(0, 255, 0, (int)(50 + 50 * Math.sin(time / 1000.0 + i))));
            g2.drawString(String.valueOf((char)(Math.random() * 26 + 'a')), x, y);
        }
        
        // Draw decorative circles/bubbles
        for (int i = 0; i < 5; i++) {
            int bubbleX = (int)((width / 6) * (i + 1) + Math.sin(time / 2000.0 + i) * 30);
            int bubbleY = (int)(100 + Math.cos(time / 2500.0 + i) * 40);
            drawDecorativeBubble(g2, bubbleX, bubbleY, 40 + i * 5, time, i);
        }
        
        // Draw title with glow effect
        g2.setFont(new Font("Arial", Font.BOLD, 100));
        String title = "BUBBLE MATRIX";
        FontMetrics fm = g2.getFontMetrics();
        int titleWidth = fm.stringWidth(title);
        int centerX = (width - titleWidth) / 2;
        int titleY = height / 3;
        
        // Glow effect for title
        for (int glow = 20; glow > 0; glow--) {
            g2.setColor(new Color(0, 255, 255, (20 - glow) * 3));
            g2.drawString(title, centerX, titleY);
            centerX--;
        }
        
        g2.setColor(new Color(0, 255, 255));
        g2.drawString(title, centerX + 20, titleY);
        
        // Subtitle with shine effect
        g2.setFont(new Font("Arial", Font.ITALIC, 32));
        String subtitle = "Typing Enhanced - Letter Ammo System";
        int subtitleWidth = fm.stringWidth(subtitle);
        g2.setColor(new Color(100, 255, 100));
        g2.drawString(subtitle, (width - subtitleWidth) / 2, titleY + 100);
        
        // Draw decorative line
        g2.setStroke(new BasicStroke(3));
        g2.setColor(new Color(0, 200, 255, 150));
        g2.drawLine(width / 6, titleY + 130, 5 * width / 6, titleY + 130);
        
        // Instructions with better styling
        g2.setFont(new Font("Arial", Font.PLAIN, 22));
        int instructionY = height / 2 + 50;
        String[] instructions = {
            "✦ Type letters to form words and pop bubbles",
            "✦ Each letter acts like ammo in real-time",
            "✦ Clear all bubbles before they reach the bottom"
        };
        g2.setColor(new Color(200, 255, 200));
        for (int i = 0; i < instructions.length; i++) {
            g2.drawString(instructions[i], (width - fm.stringWidth(instructions[i])) / 2, instructionY + i * 40);
        }
        
        // Start prompt with pulsing effect
        g2.setFont(new Font("Arial", Font.BOLD, 28));
        String startText = ">>> Press any letter to start <<<";
        int alpha = (int)(100 + 155 * Math.sin(time / 500.0));
        g2.setColor(new Color(255, 255, 0, alpha));
        g2.drawString(startText, (width - fm.stringWidth(startText)) / 2, height - 180);
        
        // Difficulty box with border
        g2.setFont(new Font("Arial", Font.BOLD, 20));
        String diffText = "⬛ Current Difficulty: " + mode + " ⬛";
        int diffWidth = fm.stringWidth(diffText);
        int diffX = (width - diffWidth) / 2 - 20;
        int diffY = height - 130;
        
        // Draw box border
        g2.setColor(new Color(255, 200, 0, 150));
        g2.setStroke(new BasicStroke(2));
        g2.drawRect(diffX, diffY - 30, diffWidth + 40, 50);
        g2.setColor(new Color(255, 200, 0, 50));
        g2.fillRect(diffX, diffY - 30, diffWidth + 40, 50);
        
        g2.setColor(new Color(255, 200, 0));
        g2.drawString(diffText, diffX + 20, diffY);
        
        // Change difficulty hint
        g2.setFont(new Font("Arial", Font.PLAIN, 18));
        g2.setColor(new Color(150, 200, 255));
        String changeText = "Press 'D' to change difficulty";
        g2.drawString(changeText, (width - fm.stringWidth(changeText)) / 2, height - 40);
    }
    
    private void drawDecorativeBubble(Graphics2D g2, int x, int y, int size, long time, int index) {
        // Outer glow
        g2.setColor(new Color(0, 150, 255, 50));
        g2.fillOval(x - size - 10, y - size - 10, size * 2 + 20, size * 2 + 20);
        
        // Bubble body
        RadialGradientPaint bubblePaint = new RadialGradientPaint(
            new Point2D.Float(x, y - size / 3), size,
            new float[]{0.0f, 1.0f},
            new Color[]{new Color(100, 200, 255, 200), new Color(0, 100, 200, 150)}
        );
        g2.setPaint(bubblePaint);
        g2.fillOval(x - size, y - size, size * 2, size * 2);
        
        // Highlight
        g2.setColor(new Color(255, 255, 255, 180));
        g2.fillOval(x - size / 2, y - size + 10, size, size / 2);
        
        // Border
        g2.setColor(new Color(100, 200, 255));
        g2.setStroke(new BasicStroke(2));
        g2.drawOval(x - size, y - size, size * 2, size * 2);
    }
    
    private void drawGameOver(Graphics2D g2) {
        // Dark overlay
        g2.setColor(new Color(0, 0, 0, 180));
        g2.fillRect(0, 0, width, height);
        
        g2.setColor(Color.RED);
        g2.setFont(new Font("Arial", Font.BOLD, 100));
        String gameOverText = "GAME OVER";
        FontMetrics fm = g2.getFontMetrics();
        int textWidth = fm.stringWidth(gameOverText);
        g2.drawString(gameOverText, (width - textWidth) / 2, height / 3);
        
        g2.setColor(Color.YELLOW);
        g2.setFont(new Font("Arial", Font.BOLD, 50));
        String scoreText = "Final Score: " + score;
        int scoreWidth = fm.stringWidth(scoreText);
        g2.drawString(scoreText, (width - scoreWidth) / 2, height / 2 + 50);
        
        g2.setColor(Color.WHITE);
        g2.setFont(new Font("Arial", Font.PLAIN, 24));
        String restartText = "Press 'R' to restart or 'M' for menu";
        int restartWidth = fm.stringWidth(restartText);
        g2.drawString(restartText, (width - restartWidth) / 2, height - 100);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (!gameStarted || isGameOver) return;

        // Update Matrix Rain
        for (MatrixChar mc : matrixChars) {
            mc.y += mc.speed;
            if (mc.y > height) {
                mc.y = 0;
                mc.x = random.nextInt(width);
                mc.c = (char)(random.nextInt(26) + 'a');
                mc.speed = random.nextInt(3) + 1;
                mc.color = random.nextBoolean() ? Color.GREEN : Color.CYAN;
            }
        }

        // Update Particles
        for (int i = 0; i < particles.size(); i++) {
            Particle p = particles.get(i);
            p.x += p.vx;
            p.y += p.vy;
            p.life--;
            if (p.life <= 0) {
                particles.remove(i);
                i--;
            }
        }

        // Update Monster
        if (monster != null) {
            monster.update();
        }

        // Spawn logic
        if (random.nextInt(100) < spawnRate) {
            spawnBubble();
        }

        // Move bubbles
        long currentTime = System.currentTimeMillis();
        for (int i = 0; i < bubbles.size(); i++) {
            Bubble b = bubbles.get(i);
            b.y += b.speed;
            b.offsetX = Math.sin(currentTime * 0.005 + b.x * 0.01) * 10;
            b.angle += 0.05; // Rotation

            if (b.y > height - 50) {
                bubbles.remove(i);
                i--; // Adjust index after removal
                lives--;
                if (lives <= 0) isGameOver = true;
            }
        }

        // Survival Mode Adjustments
        if (mode.equals("SURVIVAL")) {
            long elapsed = (currentTime - startTime) / 1000;
            spawnRate = 2 + (int)(elapsed / 60);
            if (elapsed >= 300) isGameOver = true; // 5 Minute limit
        }

        repaint();
    }
    
    @Override
    public void keyPressed(KeyEvent e) {
        if (!gameStarted) {
            if (Character.toLowerCase(e.getKeyChar()) == 'd') {
                chooseDifficulty();
                repaint();
            } else if (Character.isLetter(e.getKeyChar())) {
                startGame();
            }
            return;
        }
        
        if (isGameOver) {
            char c = Character.toLowerCase(e.getKeyChar());
            if (c == 'r') {
                resetGame();
                startGame();
            } else if (c == 'm') {
                gameStarted = false;
                isGameOver = false;
                repaint();
            }
            return;
        }
        
        char c = Character.toLowerCase(e.getKeyChar());
        if (Character.isLetter(c)) {
            currentInput.append(c);
            String current = currentInput.toString();
            checkWord(current);
            if (!isValidPrefix(current)) {
                currentInput.setLength(0);
            }
        } else if (e.getKeyCode() == KeyEvent.VK_BACK_SPACE) {
            if (currentInput.length() > 0) {
                currentInput.deleteCharAt(currentInput.length() - 1);
            }
        } else if (e.getKeyCode() == KeyEvent.VK_SPACE) {
            currentInput.setLength(0);
        }
    }
    
    private void startGame() {
        gameStarted = true;
        isGameOver = false;
        currentInput.setLength(0);
        bubbles.clear();
        particles.clear();
        startTime = System.currentTimeMillis();
        if (gameTimer != null) gameTimer.start();
    }
    
    private void resetGame() {
        lives = mode.equals("BOSS") ? 15 : 10;
        score = 0;
        isGameOver = false;
        currentInput.setLength(0);
        bubbles.clear();
        particles.clear();
    }
    
    @Override
    public void keyReleased(KeyEvent e) {}
    
    @Override
    public void keyTyped(KeyEvent e) {
        e.consume();
    }

    public static void main(String[] args) {
        JFrame frame = new JFrame("BubbleMatrix - Typing Enhanced");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        
        // Get screen dimensions
        Dimension screenSize = Toolkit.getDefaultToolkit().getScreenSize();
        int screenWidth = (int) screenSize.getWidth();
        int screenHeight = (int) screenSize.getHeight();
        
        BubbleMatrix game = new BubbleMatrix(screenWidth, screenHeight);
        frame.add(game);
        
        // Set frame to fullscreen
        frame.setExtendedState(JFrame.MAXIMIZED_BOTH);
        frame.setUndecorated(false);
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }

    // Inner class for Bubble data
    class Bubble {
        int x, y, speed;
        String word;
        double offsetX = 0;
        double angle = 0;
        Bubble(int x, int y, String word, int speed) {
            this.x = x; this.y = y; this.word = word; this.speed = speed;
        }
    }

    // Inner class for Matrix Rain
    class MatrixChar {
        int x, y, speed;
        char c;
        Color color;
        MatrixChar(int x, int y, char c, int speed, Color color) {
            this.x = x; this.y = y; this.c = c; this.speed = speed; this.color = color;
        }
    }

    // Inner class for Monster
    class Monster {
        int x = width / 2, y = 20;
        int direction = 1;
        void update() {
            x += direction * 3;
            if (x > width - 50 || x < 0) direction *= -1;
        }
        void draw(Graphics2D g2) {
            g2.setColor(Color.RED);
            g2.fillOval(x, y, 50, 50);
            g2.setColor(Color.WHITE);
            g2.drawOval(x, y, 50, 50);
            g2.drawString("BOSS", x + 5, y + 30);
        }
    }

    // Inner class for Particles
    class Particle {
        int x, y, vx, vy, life = 20;
        Particle(int x, int y, int vx, int vy) {
            this.x = x; this.y = y; this.vx = vx; this.vy = vy;
        }
    }
}