import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

public class Bullet extends GameObject {
    private int life;
    private static final int MAX_LIFE = 60;
    
    public Bullet(double x, double y, double vx, double vy) {
        super(x, y);
        this.vx = vx;
        this.vy = vy;
        this.life = MAX_LIFE;
    }
    
    @Override
    public void update() {
        x += vx;
        y += vy;
        life--;
    }
    
    public void render(GraphicsContext gc) {
        // Main bullet
        gc.setFill(Color.CYAN);
        gc.fillOval(x - 3, y - 3, 6, 6);
        
        // Glow effect
        gc.setFill(Color.rgb(92, 225, 230, 0.3));
        gc.fillOval(x - 5, y - 5, 10, 10);
    }
    
    public boolean isDead() {
        return life <= 0;
    }
}
