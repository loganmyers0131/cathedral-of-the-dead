import java.awt.Color;

public class Pickup extends GameObject {
    private static final int SIZE = 16;
    private static final int HEAL_AMOUNT = 20;

    private static Sprite leatherSprite;
    private static Sprite chainSprite;
    private static Sprite flaskSprite;
    private static Sprite healthSprite;

    private final Item item;
    private final int healAmount;
    private boolean collected;

    private Pickup(Vector2 position, Item item, int healAmount, Sprite sprite) {
        super(position, Layer.ITEM);
        this.item = item;
        this.healAmount = healAmount;
        setCollider(new BoxCollider(Vector2.ZERO, new Vector2(SIZE, SIZE)));
        setSprite(sprite);
        setSolid(false);
    }

    public static Pickup item(Vector2 position, Item item) {
        Sprite sprite = switch (item) {
            case LEATHER_ARMOR -> {
                if (leatherSprite == null) leatherSprite = Sprite.load("/sprites/LeatherArmor.png");
                yield leatherSprite;
            }
            case CHAINMAIL_ARMOR -> {
                if (chainSprite == null) chainSprite = Sprite.load("/sprites/ChainArmor.png");
                yield chainSprite;
            }
            case BLOOD_FLASK -> {
                if (flaskSprite == null) flaskSprite = Sprite.load("/sprites/BloodVial.png");
                yield flaskSprite;
            }
            case CROSSBOW -> new Sprite(new Color(120, 80, 40), SIZE, SIZE);
        };
        return new Pickup(position, item, 0, sprite);
    }

    public static Pickup health(Vector2 position) {
        if (healthSprite == null) healthSprite = Sprite.load("/sprites/BloodPickup.png");
        return new Pickup(position, null, HEAL_AMOUNT, healthSprite);
    }

    public boolean overlaps(GameObject other) {
        if (collected || !hasCollider() || !other.hasCollider()) return false;
        return getWorldCollider().intersects(other.getWorldCollider());
    }

    public void collect(Player player) {
        if (collected) return;
        collected = true;
        if (item != null) {
            player.getInventory().add(item);
        } else if (healAmount > 0) {
            player.heal(healAmount);
        }
        destroy();
    }

    public Item getItem() { return item; }
    public boolean isCollected() { return collected; }
}
