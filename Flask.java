import java.awt.Color;

public class Flask {
    private static final double THROW_SPEED_X = 180;
    private static final double THROW_SPEED_Y = -220;
    private static final double GRAVITY_SCALE = 0.6;
    private static final double SIZE = 12;
    private static final double BURST_RADIUS = 48;
    private static final int BURST_DAMAGE = 50;
    private static final double BURST_DURATION = 0.15;
    private static final Color BURST_COLOR = new Color(220, 60, 70, 140);

    private static Sprite flaskSprite;

    private final GameObject gameObject;
    private final PhysicsBody body = new PhysicsBody();
    private boolean bursting;
    private double burstTimer;

    public Flask(Vector2 origin, int facing) {
        if (flaskSprite == null) {
            flaskSprite = new Sprite(Sprite.load("/sprites/BloodVial.png").getImage(), (int) SIZE, (int) SIZE);
        }
        Vector2 start = origin.sub(new Vector2(SIZE / 2, SIZE / 2));
        gameObject = new GameObject(start, Layer.PROJECTILE);
        gameObject.setCollider(new BoxCollider(0, 0, SIZE, SIZE));
        gameObject.setSprite(flaskSprite);
        body.setGravityScale(GRAVITY_SCALE);
        body.setVelocity(new Vector2(facing * THROW_SPEED_X, THROW_SPEED_Y));
        gameObject.setPhysicsBody(body);
    }

    public boolean update(double dt) {
        if (bursting) {
            burstTimer -= dt;
            if (burstTimer <= 0) {
                gameObject.destroy();
                return false;
            }
            return true;
        }
        boolean hitSurface = body.isGrounded() || body.isTouchingCeiling()
            || body.isTouchingLeft() || body.isTouchingRight();
        if (hitSurface) {
            burst();
        }
        return true;
    }

    public void burst() {
        if (bursting) return;
        bursting = true;
        burstTimer = BURST_DURATION;

        Vector2 center = gameObject.getWorldCollider().center();
        for (GameObject obj : GameObject.all()) {
            if (obj instanceof Enemy enemy && !enemy.isDead() && enemy.hasCollider()) {
                if (Vector2.distance(center, enemy.getWorldCollider().center()) <= BURST_RADIUS) {
                    enemy.damage(BURST_DAMAGE);
                }
            }
        }

        gameObject.clearPhysicsBody();
        gameObject.clearCollider();
        gameObject.setLayer(Layer.EFFECTS);
        int diameter = (int) (BURST_RADIUS * 2);
        gameObject.setPosition(center.sub(new Vector2(BURST_RADIUS, BURST_RADIUS)));
        gameObject.setSprite(new Sprite(BURST_COLOR, diameter, diameter));
    }

    public GameObject getGameObject() { return gameObject; }
    public boolean isBursting() { return bursting; }
    public void destroy() { gameObject.destroy(); }
}
