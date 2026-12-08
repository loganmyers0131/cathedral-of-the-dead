package src;
import java.awt.Color;
import javax.swing.Timer;

public final class Game {
    private final GamePanel panel = new GamePanel();
    private final Timer timer = new Timer(16, e -> tick());
    private long lastTime;
    private final InputManager input = new InputManager();
    private Player player;

    public void start() {
        GameObject.clearAll();
        panel.addKeyListener(input);
        loadScene();
        GameWindow.show("Cathedral of the Dead", panel);
        lastTime = System.nanoTime();
        timer.start();
    }

    private void tick() {
        long now = System.nanoTime();
        double dt = (now - lastTime) / 1e9;
        lastTime = now;

        player.update(input);
        Physics.step(dt);
        input.endFrame();
        panel.repaint();
    }

    // Will be updated later to support save and load
    private void loadScene() {
        Color gray = new Color(60, 60, 80);
        block(0, 400, 640, 80, gray);           // floor
        block(0, 0, 16, 400, gray);             // left wall
        block(624, 0, 16, 400, gray);           // right wall
        block(200, 352, 96, 16, gray);          // low platform, 48 above floor: jumpable
        block(330, 300, 96, 16, gray);          // high ledge, 100 above floor: not reachable from the floor, reachable from the platform
        block(80, 330, 80, 16, gray);           // low ceiling: 22px of headroom, for head bumps

        player = new Player(new Vector2(300, 200),
                            Sprite.load("/test-player.png"));
    }

    // only for testing
    private GameObject block(double x, double y, double w, double h, Color c) {
        GameObject o = new GameObject(new Vector2(x, y), Layer.TILE);
        o.setSprite(new Sprite(c, (int) w, (int) h));
        o.setCollider(new BoxCollider(0, 0, w, h));
        o.setSolid(true);                       // if you've added the solid flag
        return o;
    }
}
