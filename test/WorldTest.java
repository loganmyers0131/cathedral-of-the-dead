import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

public class WorldTest {
    @Test
    void partnerIsSymmetricFromWorldFile() {
        World world = World.load();
        assertEquals(new World.DoorKey("hall", 1), world.partner("start", 1));
        assertEquals(new World.DoorKey("start", 1), world.partner("hall", 1));
    }

    @Test
    void unlinkedDoorHasNoPartner() {
        assertNull(World.load().partner("start", 9));
    }
}
