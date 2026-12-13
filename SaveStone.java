public class SaveStone extends GameObject {
    private static final int WIDTH = 32;
    private static final int HEIGHT = 32;

    private static Sprite sprite;

    public SaveStone(Vector2 position) {
        super(position, Layer.ITEM);
        if (sprite == null) sprite = Sprite.load("/sprites/SaveStone.png");
        setCollider(new BoxCollider(Vector2.ZERO, new Vector2(WIDTH, HEIGHT)));
        setSprite(sprite);
        setSolid(false);
    }

    public boolean overlaps(GameObject other) {
        if (!hasCollider() || !other.hasCollider()) return false;
        return getWorldCollider().intersects(other.getWorldCollider());
    }
}
