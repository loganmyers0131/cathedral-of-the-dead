import java.util.HashMap;
import java.util.Map;

public class Zombie extends Enemy {
    private static final Vector2 BASE_SIZE = new Vector2(16, 32);
    private static final int MAX_HEALTH = 40;
    private static final int CONTACT_DAMAGE = 10;
    private static final double MOVE_SPEED = 50;
    private static final double AGGRO_RANGE = 200;
    private static final double STUN_DURATION = 0.5;

    private static Animation baseWalk;
    private static final Map<Integer, Animation> TEMPLATES = new HashMap<>();

    private final Vector2 size;
    private final double moveSpeed;
    private final double aggroRange;
    private final double stunDuration;
    private final Animation walk;
    private final PhysicsBody body;
    private int facing = 1;
    private double stunTimer;

    public Zombie(Vector2 position) {
        this(position, 1, MAX_HEALTH, CONTACT_DAMAGE, MOVE_SPEED, AGGRO_RANGE, STUN_DURATION);
    }

    protected Zombie(Vector2 position, int scale, int maxHealth, int contactDamage,
                     double moveSpeed, double aggroRange, double stunDuration) {
        super(position, maxHealth, contactDamage);
        this.size = BASE_SIZE.scale(scale);
        this.moveSpeed = moveSpeed;
        this.aggroRange = aggroRange;
        this.stunDuration = stunDuration;
        setCollider(new BoxCollider(Vector2.ZERO, size));
        body = new PhysicsBody();
        setPhysicsBody(body);
        walk = template(scale).copy();
        setSprite(walk.idle(facing));
        setSolid(false);
    }

    private static Animation template(int scale) {
        if (baseWalk == null) {
            baseWalk = Animation.load("/sprites/ZombieWalk.png", 16, new int[] {0, 1, 2, 1}, 0.2);
        }
        return TEMPLATES.computeIfAbsent(scale, s -> s == 1 ? baseWalk : baseWalk.scaled(s));
    }

    @Override
    public void damage(int amount) {
        super.damage(amount);
        stunTimer = stunDuration;
    }

    @Override
    public void update(Player player, double dt) {
        if (isDead()) {
            destroy();
            return;
        }
        Vector2 playerCenter = player.getCenter();

        boolean moving = false;
        if (stunTimer > 0) {
            stunTimer -= dt;
            body.setVelocity(new Vector2(0, body.getVelocity().y()));
        } else {
            Vector2 myCenter = getPosition().add(size.scale(0.5));
            if (Vector2.distance(myCenter, playerCenter) <= aggroRange) {
                facing = playerCenter.x() > myCenter.x() ? 1 : -1;
                body.setVelocity(new Vector2(facing * moveSpeed, body.getVelocity().y()));
                moving = true;
            } else {
                body.setVelocity(new Vector2(0, body.getVelocity().y()));
            }
        }

        if (moving) {
            walk.update(dt);
            setSprite(walk.current(facing));
        } else {
            walk.reset();
            setSprite(walk.idle(facing));
        }
    }

    public static Vector2 getSize() { return BASE_SIZE; }
}