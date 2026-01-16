import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import java.util.Random;

public class Asteroid extends GameObject {
    private int size; // 3 = large, 2 = medium, 1 = small
    private double radius;
    private double rotation;
    private double rotationSpeed;
    private double[] verticesX;
    private double[] verticesY;
    private int numVertices;
    
    private static final Random random = new Random();
    
    public Asteroid(double x, double y, int size) {
        super(x, y);
        this.size = size;
        
        // Set radius based on size
        switch (size) {
            case 3: radius = 40; break;
            case 2: radius = 25; break;
            case 1: radius = 15; break;
            default: radius = 40;
        }
        
        // Random velocity
        double angle = random.nextDouble() * Math.PI * 2;
        double speed = (4 - size) * 0.5 + random.nextDouble() * 1.5;
        vx = Math.cos(angle) * speed;
        vy = Math.sin(angle) * speed;
        
        // Random rotation
        rotation = random.nextDouble() * Math.PI * 2;
        rotationSpeed = (random.nextDouble() - 0.5) * 0.04;
        
        // Generate random vertices for irregular shape
        generateVertices();
    }
    
    private void generateVertices() {
        numVertices = 8 + random.nextInt(4);
        verticesX = new double[numVertices];
        verticesY = new double[numVertices];
        
        for (int i = 0; i < numVertices; i++) {
            double angle = (double) i / numVertices * Math.PI * 2;
            double r = radius * (0.7 + random.nextDouble() * 0.3);
            verticesX[i] = Math.cos(angle) * r;
            verticesY[i] = Math.sin(angle) * r;
        }
    }
    
    @Override
    public void update() {
        x += vx;
        y += vy;
        rotation += rotationSpeed;
    }
    
    public void render(GraphicsContext gc) {
        gc.save();
        gc.translate(x, y);
        gc.rotate(Math.toDegrees(rotation));
        
        gc.beginPath();
        gc.moveTo(verticesX[0], verticesY[0]);
        for (int i = 1; i < numVertices; i++) {
            gc.lineTo(verticesX[i], verticesY[i]);
        }
        gc.closePath();
        
        gc.setFill(Color.rgb(26, 26, 36));
        gc.fill();
        gc.setStroke(Color.rgb(74, 74, 90));
        gc.setLineWidth(2);
        gc.stroke();
        
        gc.restore();
    }
    
    public int getSize() { return size; }
    public double getRadius() { return radius; }
}
