import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

public class Ship extends GameObject {
    private double angle;
    private double rotationSpeed = 0.08;
    private double thrustPower = 0.12;
    private double friction = 0.99;
    private double size = 15;
    
    private boolean invincible = false;
    private int invincibleTimer = 0;
    
    public Ship(double x, double y) {
        super(x, y);
        this.angle = -Math.PI / 2; // Pointing up
    }
    
    @Override
    public void update() {
        // Apply friction
        vx *= friction;
        vy *= friction;
        
        // Update position
        x += vx;
        y += vy;
    }
    
    public void rotate(double delta) {
        angle += delta;
    }
    
    public void thrust() {
        vx += Math.cos(angle) * thrustPower;
        vy += Math.sin(angle) * thrustPower;
    }
    
    public void thrustBackward() {
        vx -= Math.cos(angle) * thrustPower * 0.6;
        vy -= Math.sin(angle) * thrustPower * 0.6;
    }
    
    public void render(GraphicsContext gc) {
        gc.save();
        gc.translate(x, y);
        gc.rotate(Math.toDegrees(angle));
        
        // Flicker when invincible
        if (invincible && (invincibleTimer / 5) % 2 == 0) {
            gc.setGlobalAlpha(0.3);
        }
        
        // Draw ship body
        gc.beginPath();
        gc.moveTo(size, 0);
        gc.lineTo(-size * 0.8, -size * 0.6);
        gc.lineTo(-size * 0.4, 0);
        gc.lineTo(-size * 0.8, size * 0.6);
        gc.closePath();
        
        gc.setFill(Color.rgb(18, 18, 26));
        gc.fill();
        gc.setStroke(Color.CYAN);
        gc.setLineWidth(2);
        gc.stroke();
        
        gc.restore();
    }
    
    public void reset(double x, double y) {
        this.x = x;
        this.y = y;
        this.vx = 0;
        this.vy = 0;
        this.angle = -Math.PI / 2;
    }
    
    public double getAngle() { return angle; }
    public double getSize() { return size; }
    public double getRotationSpeed() { return rotationSpeed; }
    
    public boolean isInvincible() { return invincible; }
    
    public void setInvincible(boolean invincible, int timer) {
        this.invincible = invincible;
        this.invincibleTimer = timer;
    }
    
    public void decrementInvincibleTimer() {
        invincibleTimer--;
        if (invincibleTimer <= 0) {
            invincible = false;
        }
    }
}
