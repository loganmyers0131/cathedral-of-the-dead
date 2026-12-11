import java.awt.Color;

public class Zombie extends Enemy {
    private static final Vector2 SIZE = new Vector2(16, 32);
    private static final int MAX_HEALTH = 40;
    private static final int CONTACT_DAMAGE = 10;
    private static final double MOVE_SPEED = 50;
    private static final double AGGRO_RANGE = 200;
    private static final double STUN_DURATION = 0.5;

    private final PhysicsBody body;
    private double stunTimer;

    public Zombie(Vector2 position) {
        super(position, MAX_HEALTH, CONTACT_DAMAGE);
        setCollider(new BoxCollider(Vector2.ZERO, SIZE));
        body = new PhysicsBody();
        setPhysicsBody(body);
        setSprite(new Sprite(new Color(80, 140, 60), (int) SIZE.x(), (int) SIZE.y()));
        setSolid(false);
    }

    @Override
    public void damage(int amount) {
        super.damage(amount);
        stunTimer = STUN_DURATION;
    }

    @Override
    public void update(Vector2 playerCenter, double dt) {
        if (isDead()) {
            destroy();
            return;
        }

        if (stunTimer > 0) {
            stunTimer -= dt;
            body.setVelocity(new Vector2(0, body.getVelocity().y()));
            return;
        }

        Vector2 myCenter = getPosition().add(SIZE.scale(0.5));
        double dist = Vector2.distance(myCenter, playerCenter);

        if (dist <= AGGRO_RANGE) {
            double dir = playerCenter.x() > myCenter.x() ? 1 : -1;
            body.setVelocity(new Vector2(dir * MOVE_SPEED, body.getVelocity().y()));
        } else {
            body.setVelocity(new Vector2(0, body.getVelocity().y()));
        }
    }

    public static Vector2 getSize() { return SIZE; }
}
