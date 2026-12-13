import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;

public class GameObject {
    private static final List<GameObject> INSTANCES = new ArrayList<>();

    private Vector2 position;
    private BoxCollider collider;
    private PhysicsBody physicsBody;
    private boolean solid;
    private boolean oneWay;
    private Sprite sprite;
    private Vector2 spriteOffset;
    private Layer layer;
    private double zOffset;

    /**
     * Create a new GameObject, can potentially have a null collider or sprite
     * @param position A vector that represents the anchor point for the collider and sprite
     * @param layer The layer that the GameObject is on, considered for rendering purposes
     */
    public GameObject(Vector2 position, Layer layer) {
        this.position = Objects.requireNonNull(position, "Position must not be null");
        this.collider = null;
        this.physicsBody = null;
        this.sprite = null;
        this.spriteOffset = Vector2.ZERO;
        this.layer = Objects.requireNonNull(layer, "Layer must not be null");
        this.zOffset = 0;
        INSTANCES.add(this);
    }

    public void destroy() {
        INSTANCES.remove(this);
    }

    public static void clearAll() {
        INSTANCES.clear();
    }

    // Getters
    public Vector2 getPosition() { return this.position; }
    public BoxCollider getWorldCollider() {
        if (hasCollider()) {
            return new BoxCollider(this.position.add(this.collider.position()), this.collider.size());
        }
        // Returns null when the local collider is null, can be checked outside of this class with hasCollider()
        return null;
    }
    public BoxCollider getLocalCollider() { return this.collider; }
    public PhysicsBody getPhysicsBody() { return this.physicsBody; }
    public Sprite getSprite() { return this.sprite; }
    public Vector2 getSpriteOffset() { return this.spriteOffset; }
    public Vector2 getSpritePosition() { return this.position.add(this.spriteOffset); }
    public Layer getLayer() { return this.layer; }
    public double getZ() { return this.layer.z() + this.zOffset; }

    // Setters
    public void setPosition(Vector2 position) {
        this.position = Objects.requireNonNull(position, "Position must not be null");
    }

    public void setPosition(double x, double y) {
        setPosition(new Vector2(x, y));
    }

    public void setCollider(BoxCollider collider) {
        this.collider = collider;
    }

    public void clearCollider() {
        this.collider = null;
    }

    public void setPhysicsBody(PhysicsBody physicsBody) {
        this.physicsBody = physicsBody;
    }

    public void clearPhysicsBody() {
        this.physicsBody = null;
    }

    public void setSolid(boolean solid) { this.solid = solid; }

    public void setOneWay(boolean oneWay) { this.oneWay = oneWay; }

    public void setSprite(Sprite sprite) {
        setSprite(sprite, Vector2.ZERO);
    }

    public void setSprite(Sprite sprite, Vector2 offset) {
        this.sprite = Objects.requireNonNull(sprite, "Sprite must not be null");
        this.spriteOffset = Objects.requireNonNull(offset, "Sprite offset must not be null");
    }

    public void clearSprite() {
        this.sprite = null;
        this.spriteOffset = Vector2.ZERO;
    }

    public void setLayer(Layer layer) {
        this.layer = Objects.requireNonNull(layer, "Layer must not be null");
    }

    public void setZOffset(double zOffset) {
        if (zOffset >= -49 && zOffset <= 49) {
            this.zOffset = zOffset;
        } else {
            throw new IllegalArgumentException("Z Offset values can only be within the range -49 <= Z <= 49");
        }
    }

    // States
    public boolean hasCollider() {
        return collider != null;
    }

    public boolean hasPhysicsBody() {
        return physicsBody != null;
    }

    public boolean isSolid() {
        return solid;
    }

    public boolean isOneWay() {
        return oneWay;
    }

    public boolean hasSprite() {
        return sprite != null;
    }

    public static List<GameObject> all() {
        return List.copyOf(INSTANCES);
    }

    public static List<GameObject> sortByZ() {
        return INSTANCES.stream().sorted(Comparator.comparingDouble(GameObject::getZ)).toList();
    }
}
