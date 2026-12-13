import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

public class WorldTest {
    @Test
    void partnerIsSymmetricFromWorldFile() {
        World world = World.load();
        assertEquals(new World.DoorKey("room-2", 1), world.partner("room-1", 1));
        assertEquals(new World.DoorKey("room-1", 1), world.partner("room-2", 1));
    }

    @Test
    void unlinkedDoorHasNoPartner() {
        assertNull(World.load().partner("room-1", 9));
    }
}
