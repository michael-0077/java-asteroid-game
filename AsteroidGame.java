import javafx.animation.AnimationTimer;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Random;
import java.util.Set;

public class AsteroidGame extends Application {

    private static final int WIDTH = 800;
    private static final int HEIGHT = 500;
    
    private Canvas canvas;
    private GraphicsContext gc;
    
    // Game state
    private int score = 0;
    private int lives = 3;
    private int level = 1;
    private boolean gameOver = false;
    private boolean gamePaused = true;
    private boolean gameStarted = false;
    
    // Input
    private Set<KeyCode> keysPressed = new HashSet<>();
    
    // Game objects
    private Ship ship;
    private List<Bullet> bullets = new ArrayList<>();
    private List<Asteroid> asteroids = new ArrayList<>();
    private List<Particle> particles = new ArrayList<>();
    
    // Shooting cooldown
    private boolean canShoot = true;
    private int shootTimer = 0;
    private static final int SHOOT_COOLDOWN = 15;
    
    private Random random = new Random();

    @Override
    public void start(Stage primaryStage) {
        canvas = new Canvas(WIDTH, HEIGHT);
        gc = canvas.getGraphicsContext2D();
        
        StackPane root = new StackPane(canvas);
        Scene scene = new Scene(root, WIDTH, HEIGHT);
        
        // Input handling
        scene.setOnKeyPressed(e -> {
            keysPressed.add(e.getCode());
            
            if (e.getCode() == KeyCode.SPACE && !gamePaused && !gameOver) {
                shoot();
            }
            
            if (e.getCode() == KeyCode.ENTER && gameOver) {
                resetGame();
            }
        });
        
        scene.setOnKeyReleased(e -> keysPressed.remove(e.getCode()));
        
        scene.setOnMouseClicked(e -> {
            if (!gameStarted) {
                gameStarted = true;
                gamePaused = false;
                resetGame();
            } else if (gameOver) {
                resetGame();
            }
        });
        
        // Initialize ship
        ship = new Ship(WIDTH / 2, HEIGHT / 2);
        
        // Game loop
        AnimationTimer gameLoop = new AnimationTimer() {
            @Override
            public void handle(long now) {
                update();
                render();
            }
        };
        gameLoop.start();
        
        primaryStage.setTitle("Asteroid Game");
        primaryStage.setScene(scene);
        primaryStage.setResizable(false);
        primaryStage.show();
    }

    private void update() {
        if (gamePaused || gameOver) return;
        
        // Ship rotation
        if (keysPressed.contains(KeyCode.A) || keysPressed.contains(KeyCode.LEFT)) {
            ship.rotate(-ship.getRotationSpeed());
        }
        if (keysPressed.contains(KeyCode.D) || keysPressed.contains(KeyCode.RIGHT)) {
            ship.rotate(ship.getRotationSpeed());
        }
        
        // Ship thrust forward
        if (keysPressed.contains(KeyCode.W) || keysPressed.contains(KeyCode.UP)) {
            ship.thrust();
            // Thrust particles
            if (random.nextDouble() > 0.5) {
                double particleX = ship.getX() - Math.cos(ship.getAngle()) * ship.getSize();
                double particleY = ship.getY() - Math.sin(ship.getAngle()) * ship.getSize();
                double vx = -Math.cos(ship.getAngle()) * 2 + (random.nextDouble() - 0.5);
                double vy = -Math.sin(ship.getAngle()) * 2 + (random.nextDouble() - 0.5);
                particles.add(new Particle(particleX, particleY, vx, vy, Color.ORANGE, 20));
            }
        }
        
        // Ship thrust backward
        if (keysPressed.contains(KeyCode.S) || keysPressed.contains(KeyCode.DOWN)) {
            ship.thrustBackward();
            if (random.nextDouble() > 0.7) {
                double particleX = ship.getX() + Math.cos(ship.getAngle()) * ship.getSize() * 0.5;
                double particleY = ship.getY() + Math.sin(ship.getAngle()) * ship.getSize() * 0.5;
                double vx = Math.cos(ship.getAngle()) * 1.5 + (random.nextDouble() - 0.5);
                double vy = Math.sin(ship.getAngle()) * 1.5 + (random.nextDouble() - 0.5);
                particles.add(new Particle(particleX, particleY, vx, vy, Color.CYAN, 15));
            }
        }
        
        // Update ship
        ship.update();
        wrapPosition(ship);
        
        // Invincibility timer
        if (ship.isInvincible()) {
            ship.decrementInvincibleTimer();
        }
        
        // Shooting cooldown
        if (!canShoot) {
            shootTimer--;
            if (shootTimer <= 0) canShoot = true;
        }
        
        // Update bullets
        Iterator<Bullet> bulletIterator = bullets.iterator();
        while (bulletIterator.hasNext()) {
            Bullet bullet = bulletIterator.next();
            bullet.update();
            wrapPosition(bullet);
            if (bullet.isDead()) {
                bulletIterator.remove();
            }
        }
        
        // Update asteroids
        for (Asteroid asteroid : asteroids) {
            asteroid.update();
            wrapPosition(asteroid);
        }
        
        // Update particles
        Iterator<Particle> particleIterator = particles.iterator();
        while (particleIterator.hasNext()) {
            Particle particle = particleIterator.next();
            particle.update();
            if (particle.isDead()) {
                particleIterator.remove();
            }
        }
        
        // Bullet-asteroid collisions
        List<Asteroid> newAsteroids = new ArrayList<>();
        Iterator<Asteroid> asteroidIterator = asteroids.iterator();
        while (asteroidIterator.hasNext()) {
            Asteroid asteroid = asteroidIterator.next();
            Iterator<Bullet> bIterator = bullets.iterator();
            while (bIterator.hasNext()) {
                Bullet bullet = bIterator.next();
                if (checkCollision(bullet, asteroid, 3, asteroid.getRadius())) {
                    bIterator.remove();
                    
                    // Create explosion particles
                    for (int i = 0; i < 10; i++) {
                        double angle = random.nextDouble() * Math.PI * 2;
                        double speed = random.nextDouble() * 4 + 1;
                        particles.add(new Particle(
                            asteroid.getX(), asteroid.getY(),
                            Math.cos(angle) * speed, Math.sin(angle) * speed,
                            Color.GRAY, 30 + random.nextInt(20)
                        ));
                    }
                    
                    // Score
                    score += (4 - asteroid.getSize()) * 20;
                    
                    // Split asteroid
                    if (asteroid.getSize() > 1) {
                        newAsteroids.add(new Asteroid(asteroid.getX(), asteroid.getY(), asteroid.getSize() - 1));
                        newAsteroids.add(new Asteroid(asteroid.getX(), asteroid.getY(), asteroid.getSize() - 1));
                    }
                    
                    asteroidIterator.remove();
                    break;
                }
            }
        }
        asteroids.addAll(newAsteroids);
        
        // Level complete
        if (asteroids.isEmpty()) {
            level++;
            spawnAsteroids(3 + level);
        }
        
        // Ship-asteroid collisions
        if (!ship.isInvincible()) {
            for (Asteroid asteroid : asteroids) {
                if (checkCollision(ship, asteroid, ship.getSize(), asteroid.getRadius() * 0.8)) {
                    hitShip();
                    break;
                }
            }
        }
    }

    private void render() {
        // Clear background
        gc.setFill(Color.rgb(5, 5, 8));
        gc.fillRect(0, 0, WIDTH, HEIGHT);
        
        // Draw stars
        gc.setFill(Color.WHITE);
        for (int i = 0; i < 80; i++) {
            double x = (i * 97.3) % WIDTH;
            double y = (i * 53.7) % HEIGHT;
            double size = 0.5 + (i % 2) * 0.5;
            gc.setGlobalAlpha(0.2 + (i % 3) * 0.15);
            gc.fillOval(x, y, size, size);
        }
        gc.setGlobalAlpha(1.0);
        
        // Draw particles
        for (Particle particle : particles) {
            particle.render(gc);
        }
        
        // Draw asteroids
        for (Asteroid asteroid : asteroids) {
            asteroid.render(gc);
        }
        
        // Draw bullets
        for (Bullet bullet : bullets) {
            bullet.render(gc);
        }
        
        // Draw ship
        if (!gameOver) {
            ship.render(gc);
        }
        
        // Draw UI
        drawUI();
    }

    private void drawUI() {
        if (gameOver) {
            gc.setFill(Color.rgb(10, 10, 15, 0.8));
            gc.fillRect(0, 0, WIDTH, HEIGHT);
            
            gc.setFill(Color.CYAN);
            gc.setFont(Font.font("Arial", FontWeight.BOLD, 48));
            gc.fillText("GAME OVER", WIDTH / 2 - 140, HEIGHT / 2 - 30);
            
            gc.setFill(Color.GRAY);
            gc.setFont(Font.font("Monospace", 18));
            gc.fillText("Final Score: " + score, WIDTH / 2 - 80, HEIGHT / 2 + 20);
            gc.fillText("Press ENTER to restart", WIDTH / 2 - 110, HEIGHT / 2 + 60);
        } else if (gamePaused && !gameStarted) {
            gc.setFill(Color.rgb(10, 10, 15, 0.6));
            gc.fillRect(0, 0, WIDTH, HEIGHT);
            
            gc.setFill(Color.CYAN);
            gc.setFont(Font.font("Monospace", 20));
            gc.fillText("Click to Play", WIDTH / 2 - 70, HEIGHT / 2);
        }
        
        // Score display
        gc.setFill(Color.WHITE);
        gc.setFont(Font.font("Monospace", 16));
        gc.fillText("SCORE: " + score, 20, 30);
        gc.fillText("LIVES: " + lives, 20, 50);
        gc.fillText("LEVEL: " + level, 20, 70);
    }

    private void shoot() {
        if (!canShoot) return;
        
        double bulletX = ship.getX() + Math.cos(ship.getAngle()) * ship.getSize();
        double bulletY = ship.getY() + Math.sin(ship.getAngle()) * ship.getSize();
        double bulletVx = Math.cos(ship.getAngle()) * 8 + ship.getVx() * 0.5;
        double bulletVy = Math.sin(ship.getAngle()) * 8 + ship.getVy() * 0.5;
        
        bullets.add(new Bullet(bulletX, bulletY, bulletVx, bulletVy));
        canShoot = false;
        shootTimer = SHOOT_COOLDOWN;
    }

    private void hitShip() {
        lives--;
        
        // Explosion particles
        for (int i = 0; i < 20; i++) {
            double angle = random.nextDouble() * Math.PI * 2;
            double speed = random.nextDouble() * 4 + 1;
            particles.add(new Particle(
                ship.getX(), ship.getY(),
                Math.cos(angle) * speed, Math.sin(angle) * speed,
                Color.CYAN, 30 + random.nextInt(20)
            ));
        }
        
        if (lives <= 0) {
            gameOver = true;
        } else {
            ship.reset(WIDTH / 2, HEIGHT / 2);
            ship.setInvincible(true, 180);
        }
    }

    private void resetGame() {
        score = 0;
        lives = 3;
        level = 1;
        gameOver = false;
        bullets.clear();
        asteroids.clear();
        particles.clear();
        
        ship.reset(WIDTH / 2, HEIGHT / 2);
        ship.setInvincible(true, 120);
        
        spawnAsteroids(4);
    }

    private void spawnAsteroids(int count) {
        for (int i = 0; i < count; i++) {
            double x, y;
            do {
                x = random.nextDouble() * WIDTH;
                y = random.nextDouble() * HEIGHT;
            } while (distance(x, y, ship.getX(), ship.getY()) < 150);
            
            asteroids.add(new Asteroid(x, y, 3));
        }
    }

    private void wrapPosition(GameObject obj) {
        if (obj.getX() < 0) obj.setX(WIDTH);
        if (obj.getX() > WIDTH) obj.setX(0);
        if (obj.getY() < 0) obj.setY(HEIGHT);
        if (obj.getY() > HEIGHT) obj.setY(0);
    }

    private boolean checkCollision(GameObject obj1, GameObject obj2, double r1, double r2) {
        return distance(obj1.getX(), obj1.getY(), obj2.getX(), obj2.getY()) < r1 + r2;
    }

    private double distance(double x1, double y1, double x2, double y2) {
        return Math.sqrt(Math.pow(x2 - x1, 2) + Math.pow(y2 - y1, 2));
    }

    public static void main(String[] args) {
        launch(args);
    }
}
