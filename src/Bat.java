import java.awt.Color;

public class Bat extends Enemy {
    private static final Vector2 SIZE = new Vector2(16, 16);
    private static final int MAX_HEALTH = 20;
    private static final int CONTACT_DAMAGE = 20;
    private static final double TRIGGER_X = 24;
    private static final double SWOOP_DEPTH = 96;
    private static final double SWOOP_DURATION = 1.2;

    private enum State { IDLE, SWOOPING }

    private final Vector2 home;
    private State state = State.IDLE;
    private double progress;
    private double swoopTargetX;

    public Bat(Vector2 position) {
        super(position, MAX_HEALTH, CONTACT_DAMAGE);
        this.home = position;
        setCollider(new BoxCollider(Vector2.ZERO, SIZE));
        setSprite(new Sprite(new Color(90, 60, 120), (int) SIZE.x(), (int) SIZE.y()));
        setSolid(false);
    }

    @Override
    public void update(Vector2 playerCenter, double dt) {
        if (isDead()) {
            destroy();
            return;
        }

        switch (state) {
            case IDLE -> {
                setPosition(home);
                double homeCenterX = home.x() + SIZE.x() / 2;
                boolean below = playerCenter.y() > home.y();
                boolean near = Math.abs(playerCenter.x() - homeCenterX) <= TRIGGER_X;
                if (below && near) {
                    state = State.SWOOPING;
                    progress = 0;
                    swoopTargetX = playerCenter.x() - SIZE.x() / 2;
                }
            }
            case SWOOPING -> {
                progress += dt / SWOOP_DURATION;
                if (progress >= 1) {
                    progress = 1;
                    setPosition(home);
                    state = State.IDLE;
                    return;
                }
                double ease = progress * progress * (3 - 2 * progress);
                double x = home.x() + (swoopTargetX - home.x()) * ease;
                double y = home.y() + Math.sin(Math.PI * progress) * SWOOP_DEPTH;
                setPosition(new Vector2(x, y));
            }
        }
    }

    public static Vector2 getSize() { return SIZE; }
}
