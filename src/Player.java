import java.awt.event.KeyEvent;

public class Player {
    private static final Vector2 SIZE = new Vector2(16, 32);
    private static final double MOVE_SPEED = 120;
    private static final double JUMP_SPEED = 400;
    private static final int MAX_HEALTH = 100;
    private static final int MAX_BLOOD = 100;

    private final Sprite sprite;
    private GameObject gameObject;
    private PhysicsBody body;

    private int health = MAX_HEALTH;
    private int blood = 0;
    private int facing = 1; // 1 is right -1 is left

    public Player(Sprite sprite) {
        this.sprite = sprite;
    }

    public void enterRoom(Vector2 spawn) {
        gameObject = new GameObject(spawn, Layer.PLAYER);
        gameObject.setCollider(new BoxCollider(Vector2.ZERO, SIZE));
        body = new PhysicsBody();
        gameObject.setPhysicsBody(body);
        gameObject.setSprite(sprite);
    }

    public void update(InputManager input) {
        int dir = (input.isDown(KeyEvent.VK_D) ? 1 : 0) - (input.isDown(KeyEvent.VK_A) ? 1 : 0);
        if (dir != 0) facing = dir;

        double vy = body.getVelocity().y();
        if (input.wasPressed(KeyEvent.VK_SPACE) && body.isGrounded()) {
            vy = -JUMP_SPEED;
        }
        body.setVelocity(new Vector2(dir * MOVE_SPEED, vy));
    }

    public GameObject getGameObject() { return gameObject; }
    public Vector2 getSize() { return SIZE; }
    public Vector2 getCenter() { return gameObject.getPosition().add(SIZE.scale(0.5)); }
    public int getHealth() { return health; }
    public int getBlood() { return blood; }
    public int getFacing() { return facing; }
    public boolean isDead() { return health <= 0; }

    public void damage(int amount) {
        health = Math.max(0, health - amount);
    }

    public void heal(int amount) {
        health = Math.min(MAX_HEALTH, health + amount);
    }

    public void restoreHealth() {
        health = MAX_HEALTH;
    }

    public void addBlood(int amount) {
        blood = Math.min(MAX_BLOOD, blood + amount);
    }
}