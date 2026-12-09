import java.awt.Color;

public class Bolt {
    private static final double SPEED = 300;
    private static final double RANGE = 240;
    private static final double SIZE = 4;

    private final GameObject gameObject;
    private final PhysicsBody body = new PhysicsBody();
    private final Vector2 start;

    public Bolt(Vector2 origin, Vector2 direction) {
        if (direction.magnitude() == 0)
            throw new IllegalArgumentException("A bolt needs a direction");
        start = origin.sub(new Vector2(SIZE / 2, SIZE / 2));
        gameObject = new GameObject(start, Layer.PROJECTILE);
        gameObject.setCollider(new BoxCollider(0, 0, SIZE, SIZE));
        gameObject.setSprite(new Sprite(Color.WHITE, (int) SIZE, (int) SIZE));
        body.setGravityScale(0);
        body.setVelocity(direction.normalize().scale(SPEED));
        gameObject.setPhysicsBody(body);
    }

    public boolean update() {
        boolean hitWall = body.isGrounded() || body.isTouchingCeiling() || body.isTouchingLeft() || body.isTouchingRight();
        boolean outOfRange = Vector2.distance(start, gameObject.getPosition()) >= RANGE;
        if (hitWall || outOfRange) {
            gameObject.destroy();
            return false;
        }
        return true;
    }

    public GameObject getGameObject() { return gameObject; }
    public void destroy() { gameObject.destroy(); }

}

