import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import java.util.EnumSet;

public class InventoryTest {
    @Test
    void newInventoryIsEmpty() {
        Inventory inv = new Inventory();
        assertTrue(inv.getItems().isEmpty());
        for (Item item : Item.values()) assertFalse(inv.has(item));
    }

    @Test
    void addMakesItemPresent() {
        Inventory inv = new Inventory();
        inv.add(Item.CROSSBOW);
        assertTrue(inv.has(Item.CROSSBOW));
        assertFalse(inv.has(Item.LEATHER_ARMOR));
    }

    @Test
    void addingTwiceDoesNotDuplicate() {
        Inventory inv = new Inventory();
        inv.add(Item.CROSSBOW);
        inv.add(Item.CROSSBOW);
        assertEquals(1, inv.getItems().size());
    }

    @Test
    void getItemsReturnsACopy() {
        Inventory inv = new Inventory();
        inv.add(Item.CROSSBOW);
        EnumSet<Item> copy = inv.getItems();
        copy.add(Item.BLOOD_FLASK);
        copy.remove(Item.CROSSBOW);
        assertTrue(inv.has(Item.CROSSBOW));
        assertFalse(inv.has(Item.BLOOD_FLASK));
    }

    @Test
    void clearRemovesEverything() {
        Inventory inv = new Inventory();
        inv.add(Item.CROSSBOW);
        inv.add(Item.LEATHER_ARMOR);
        inv.clear();
        assertTrue(inv.getItems().isEmpty());
    }
}