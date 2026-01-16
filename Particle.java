import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

public class Particle extends GameObject {
    private int life;
    private int maxLife;
    private double size;
    private Color color;
    
    public Particle(double x, double y, double vx, double vy, Color color, int life) {
        super(x, y);
        this.vx = vx;
        this.vy = vy;
        this.color = color;
        this.life = life;
        this.maxLife = life;
        this.size = Math.random() * 3 + 1;
    }
    
    @Override
    public void update() {
        x += vx;
        y += vy;
        vx *= 0.98;
        vy *= 0.98;
        life--;
    }
    
    public void render(GraphicsContext gc) {
        double alpha = (double) life / maxLife;
        double currentSize = size * alpha;
        
        gc.setGlobalAlpha(alpha);
        gc.setFill(color);
        gc.fillOval(x - currentSize / 2, y - currentSize / 2, currentSize, currentSize);
        gc.setGlobalAlpha(1.0);
    }
    
    public boolean isDead() {
        return life <= 0;
    }
}
