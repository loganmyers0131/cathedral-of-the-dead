public class Bat extends Enemy {
    private static final Vector2 SIZE = new Vector2(16, 16);
    private static final int TILE = RoomLoader.TILE;
    private static final int MAX_HEALTH = 20;
    private static final int CONTACT_DAMAGE = 20;
    private static final double SEARCH_RADIUS = 144;
    private static final double SWOOP_SPEED = 90;
    private static final double REST_DURATION = 0.4;
    private static final int ARC_SAMPLES = 64;

    private static Animation template;

    private enum State { IDLE, SWOOPING }

    private Vector2 home;
    private State state = State.IDLE;
    private double traveled;
    private double arcLength;
    private Vector2[] arcPoints;
    private double[] arcCum;
    private double cooldown;
    private int facing = 1;
    private double anchorX;
    private double landX;
    private double startY;
    private double vertexY;
    private Vector2 lastSafe;
    private final Animation anim;

    public Bat(Vector2 position) {
        super(position, MAX_HEALTH, CONTACT_DAMAGE);
        this.home = position;
        this.lastSafe = position;
        setCollider(new BoxCollider(Vector2.ZERO, SIZE));
        if (template == null) {
            template = Animation.load("/sprites/Bat.png", TILE, new int[] {0, 1, 2, 1}, 0.12);
        }
        anim = template.copy();
        setSprite(anim.idle(facing));
        setSolid(false);
    }

    @Override
    public void update(Player player, double dt) {
        if (isDead()) {
            destroy();
            return;
        }

        anim.update(dt);
        setSprite(anim.current(facing));

        switch (state) {
            case IDLE -> updateIdle(player, dt);
            case SWOOPING -> updateSwoop(dt);
        }
    }

    private void updateIdle(Player player, double dt) {
        setPosition(home);
        cooldown = Math.max(0, cooldown - dt);
        Vector2 playerTopLeft = player.getGameObject().getPosition();
        Vector2 playerCenter = playerTopLeft.add(player.getSize().scale(0.5));
        Vector2 batCenter = home.add(SIZE.scale(0.5));
        boolean inRange = Vector2.distance(batCenter, playerCenter) <= SEARCH_RADIUS;
        boolean below = playerTopLeft.y() > home.y() + SIZE.y();
        if (cooldown <= 0 && inRange && below) {
            startSwoop(playerTopLeft);
        }
    }

    private void startSwoop(Vector2 playerTopLeft) {
        state = State.SWOOPING;
        traveled = 0;
        anchorX = home.x();
        startY = home.y();
        vertexY = playerTopLeft.y();
        landX = 2 * playerTopLeft.x() - anchorX;
        facing = playerTopLeft.x() >= anchorX ? 1 : -1;
        lastSafe = home;
        buildArc();
    }

    private void buildArc() {
        arcPoints = new Vector2[ARC_SAMPLES + 1];
        arcCum = new double[ARC_SAMPLES + 1];
        for (int i = 0; i <= ARC_SAMPLES; i++) {
            double p = (double) i / ARC_SAMPLES;
            double x = anchorX + (landX - anchorX) * p;
            double y = startY + (vertexY - startY) * 4 * p * (1 - p);
            arcPoints[i] = new Vector2(x, y);
        }
        arcCum[0] = 0;
        for (int i = 1; i <= ARC_SAMPLES; i++) {
            arcCum[i] = arcCum[i - 1] + Vector2.distance(arcPoints[i - 1], arcPoints[i]);
        }
        arcLength = arcCum[ARC_SAMPLES];
    }

    private void updateSwoop(double dt) {
        traveled += SWOOP_SPEED * dt;
        Vector2 pos = pointAtLength(traveled);
        if (collides(pos)) {
            finishSwoop();
            return;
        }
        lastSafe = pos;
        setPosition(pos);
        if (traveled >= arcLength) {
            finishSwoop();
        }
    }

    private Vector2 pointAtLength(double distance) {
        if (distance <= 0) {
            return arcPoints[0];
        }
        if (distance >= arcLength) {
            return arcPoints[ARC_SAMPLES];
        }
        int i = 1;
        while (arcCum[i] < distance) {
            i++;
        }
        double segStart = arcCum[i - 1];
        double segLen = arcCum[i] - segStart;
        double t = segLen == 0 ? 0 : (distance - segStart) / segLen;
        return arcPoints[i - 1].add(arcPoints[i].sub(arcPoints[i - 1]).scale(t));
    }

    private void finishSwoop() {
        Vector2 snapped = snapToFreeGrid(lastSafe);
        home = snapped;
        setPosition(snapped);
        state = State.IDLE;
        cooldown = REST_DURATION;
        anim.reset();
    }

    private Vector2 snapToFreeGrid(Vector2 pos) {
        double gx = Math.round(pos.x() / TILE) * TILE;
        double gy = Math.round(pos.y() / TILE) * TILE;
        Vector2 candidate = new Vector2(gx, gy);
        int guard = 0;
        while (collides(candidate) && guard < 4) {
            candidate = candidate.add(new Vector2(0, TILE));
            guard++;
        }
        return candidate;
    }

    private boolean collides(Vector2 pos) {
        BoxCollider batBox = new BoxCollider(pos, SIZE);
        for (GameObject obj : GameObject.all()) {
            if (obj.isSolid() && obj.hasCollider() && batBox.intersects(obj.getWorldCollider())) {
                return true;
            }
        }
        return false;
    }

    public static Vector2 getSize() { return SIZE; }
}
