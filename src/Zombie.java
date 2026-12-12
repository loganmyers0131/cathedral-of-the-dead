public class Zombie extends Enemy {
    private static final Vector2 SIZE = new Vector2(16, 32);
    private static final int MAX_HEALTH = 40;
    private static final int CONTACT_DAMAGE = 10;
    private static final double MOVE_SPEED = 50;
    private static final double AGGRO_RANGE = 200;
    private static final double STUN_DURATION = 0.5;

    private static Animation template;
    private final Animation walk;
    private int facing = 1;

    private final PhysicsBody body;
    private double stunTimer;

    public Zombie(Vector2 position) {
        super(position, MAX_HEALTH, CONTACT_DAMAGE);
        setCollider(new BoxCollider(Vector2.ZERO, SIZE));
        body = new PhysicsBody();
        setPhysicsBody(body);
        if (template == null) {
            template = Animation.load("/sprites/ZombieWalk.png", 16, new int[] {0, 1, 2, 1}, 0.2);
        }
        walk = template.copy();
        setSprite(walk.idle(facing));
        setSolid(false);
    }

    @Override
    public void damage(int amount) {
        super.damage(amount);
        stunTimer = STUN_DURATION;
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
            Vector2 myCenter = getPosition().add(SIZE.scale(0.5));
            if (Vector2.distance(myCenter, playerCenter) <= AGGRO_RANGE) {
                facing = playerCenter.x() > myCenter.x() ? 1 : -1;
                body.setVelocity(new Vector2(facing * MOVE_SPEED, body.getVelocity().y()));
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

    public static Vector2 getSize() { return SIZE; }
}
