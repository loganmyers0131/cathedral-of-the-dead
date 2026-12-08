import java.awt.Color;

public class Door extends GameObject {
    private static final Color DOOR_COLOR = new Color(120, 80, 40);

    private final int id;
    private final DoorEdge edge;

    public Door(Vector2 position, int id, DoorEdge edge) {
        super(position, Layer.TILE);
        this.id = id;
        this.edge = edge;
        setCollider(new BoxCollider(Vector2.ZERO, new Vector2(RoomLoader.TILE, RoomLoader.TILE)));
        setSolid(false);
        setSprite(new Sprite(DOOR_COLOR, RoomLoader.TILE, RoomLoader.TILE));
    }

    public int id() { return id; }

    public DoorEdge edge() { return edge; }

    public boolean overlaps(GameObject other) {
        if (!hasCollider() || !other.hasCollider()) return false;
        return getWorldCollider().intersects(other.getWorldCollider());
    }

    public Vector2 arrivalSpawn(Vector2 playerSize) {
        double x = (edge == DoorEdge.RIGHT)
            ? getPosition().x() - playerSize.x()
            : getPosition().x() + RoomLoader.TILE;
        double y = getPosition().y() + RoomLoader.TILE - playerSize.y();
        return new Vector2(x, y);
    }
}
