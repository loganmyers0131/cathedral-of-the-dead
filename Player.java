import java.awt.event.KeyEvent;
import java.util.ArrayList;
import java.util.List;

public class Player {
    private static final Vector2 SIZE = new Vector2(16, 32);
    private static final double MOVE_SPEED = 120;
    private static final double JUMP_SPEED = 400;
    private static final int MAX_HEALTH = 100;
    private static final int MAX_BLOOD = 100;
    private static final double MUZZLE_Y = 10;
    private static final double INVULN_TIME = 1.0;
    private static final double KNOCKBACK_TIME = 0.2;
    private static final double KNOCKBACK_SPEED_X = 160;
    private static final double KNOCKBACK_SPEED_Y = 180;

    private double invulnTimer;
    private double knockbackTimer;

    private final Animation walk;
    private GameObject gameObject;
    private PhysicsBody body;

    private final Inventory inventory = new Inventory();
    private final Crossbow crossbow = new Crossbow();
    private final List<Flask> flasks = new ArrayList<>();
    private int health = MAX_HEALTH;
    private int blood = 0;
    private int facing = 1; // 1 is right -1 is left

    public Player(Animation walk) {
        this.walk = walk;
    }

    public Player(Sprite sprite) {
        this(Animation.single(sprite));
    }

    public void enterRoom(Vector2 spawn) {
        gameObject = new GameObject(spawn, Layer.PLAYER);
        gameObject.setCollider(new BoxCollider(Vector2.ZERO, SIZE));
        body = new PhysicsBody();
        gameObject.setPhysicsBody(body);
        gameObject.setSprite(walk.idle(facing));
    }

    public void update(InputManager input, double dt) {
        invulnTimer = Math.max(0, invulnTimer - dt);
        knockbackTimer = Math.max(0, knockbackTimer - dt);

        boolean visible = invulnTimer <= 0 || ((int) (invulnTimer * 10) % 2 == 0);

        boolean up = input.isDown(KeyEvent.VK_W);
        boolean down = input.isDown(KeyEvent.VK_S);
        boolean left = input.isDown(KeyEvent.VK_A);
        boolean right = input.isDown(KeyEvent.VK_D);

        int dir = (right ? 1 : 0) - (left ? 1 : 0);
        if (dir != 0) facing = dir;

        if (knockbackTimer <= 0) {
            double vy = body.getVelocity().y();
            if (input.wasPressed(KeyEvent.VK_SPACE) && body.isGrounded()) {
                vy = -JUMP_SPEED;
            }
            body.setVelocity(new Vector2(dir * MOVE_SPEED, vy));
        }

        crossbow.update(dt);
        if (input.isDown(KeyEvent.VK_J) && inventory.has(Item.CROSSBOW)) {
            boolean crouching = down && body.isGrounded();
            Vector2 muzzle = gameObject.getPosition().add(new Vector2(SIZE.x() / 2, MUZZLE_Y));
            crossbow.fire(muzzle, direction(up, down, left, right, crouching, facing));
        }

        flasks.removeIf(flask -> !flask.update(dt));
        if (input.wasPressed(KeyEvent.VK_K) && inventory.has(Item.BLOOD_FLASK) && blood >= MAX_BLOOD) {
            blood = 0;
            Vector2 muzzle = gameObject.getPosition().add(new Vector2(SIZE.x() / 2, MUZZLE_Y));
            flasks.add(new Flask(muzzle, facing));
        }

        updateSprite(dir != 0 && knockbackTimer <= 0, visible, dt);
    }

    public GameObject getGameObject() { return gameObject; }
    public Vector2 getSize() { return SIZE; }
    public Vector2 getCenter() { return gameObject.getPosition().add(SIZE.scale(0.5)); }
    public Inventory getInventory() { return inventory; }
    public int getHealth() { return health; }
    public int getMaxHealth() { return MAX_HEALTH; }
    public int getBlood() { return blood; }
    public int getMaxBlood() { return MAX_BLOOD; }
    public int getFacing() { return facing; }
    public boolean isDead() { return health <= 0; }

    public Crossbow getCrossbow() { return crossbow; }
    public List<Flask> getFlasks() { return List.copyOf(flasks); }

    public void clearFlasks() {
        for (Flask flask : flasks) flask.destroy();
        flasks.clear();
    }

    public void setHealth(int health) {
        this.health = Math.max(0, Math.min(MAX_HEALTH, health));
    }

    public void setBlood(int blood) {
        this.blood = Math.max(0, Math.min(MAX_BLOOD, blood));
    }

    public void damage(int amount) {
        int reduced = amount;
        if (inventory.has(Item.LEATHER_ARMOR)) reduced = (reduced + 1) / 2;
        if (inventory.has(Item.CHAINMAIL_ARMOR)) reduced = (reduced + 1) / 2;
        health = Math.max(0, health - reduced);
    }

    public boolean takeHit(int amount, Vector2 sourceCenter) {
        if (invulnTimer > 0 || isDead()) return false;
        damage(amount);
        invulnTimer = INVULN_TIME;
        knockbackTimer = KNOCKBACK_TIME;
        double away = getCenter().x() >= sourceCenter.x() ? 1 : -1;
        body.setVelocity(new Vector2(away * KNOCKBACK_SPEED_X, -KNOCKBACK_SPEED_Y));
        return true;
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

    public static Vector2 direction(boolean up, boolean down, boolean left, boolean right, boolean crouching, int facing) {
        if (crouching) return new Vector2(facing, 0);
        int ax = (right ? 1 : 0) - (left ? 1 : 0);
        int ay = (down ? 1 : 0) - (up ? 1 : 0);
        if (ax == 0 && ay == 0) return new Vector2(facing, 0);
        return new Vector2(ax, ay).normalize();
    }

    private void updateSprite(boolean walking, boolean visible, double dt) {
        Sprite frame;
        if (!body.isGrounded()) {
            frame = walk.pose(2, facing);
        } else if (walking) {
            walk.update(dt);
            frame = walk.current(facing);
        } else {
            walk.reset();
            frame = walk.idle(facing);
        }
        if (visible) gameObject.setSprite(frame);
        else gameObject.clearSprite();
    }
}
