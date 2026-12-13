import java.awt.Color;
import java.awt.Graphics2D;
import java.util.List;

public final class Renderer {
    private final Color background = new Color(20,20, 28);
    
    public void render(Graphics2D g2, List<GameObject> sorted, Vector2 camera) {
        g2.setColor(background);
        g2.fillRect(0, 0, Viewport.WIDTH, Viewport.HEIGHT);
        g2.translate(-camera.x(), -camera.y());
        for (GameObject obj : sorted) {
            if (obj.hasSprite()) obj.getSprite().draw(g2, obj.getSpritePosition());
        }
    }
}