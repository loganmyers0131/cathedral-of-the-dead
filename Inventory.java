import java.util.EnumSet;

public class Inventory {
    private final EnumSet<Item> items = EnumSet.noneOf(Item.class);

    public boolean has(Item item) {
        return items.contains(item);
    }

    public void add(Item item) {
        items.add(item);
    }

    public void clear() {
        items.clear();
    }

    public EnumSet<Item> getItems() {
        return EnumSet.copyOf(items);
    }
}
