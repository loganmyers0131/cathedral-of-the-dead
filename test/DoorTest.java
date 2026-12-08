import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class DoorTest {
    private static final double DELTA = 0.0001;
    private static final Vector2 PLAYER = new Vector2(16, 32);

    @BeforeEach
    void setUp() {
        GameObject.clearAll();
    }

    @Test
    void doorIsNonSolidWithCollider() {
        Door door = new Door(new Vector2(0, 48), 1, DoorEdge.LEFT);
        assertTrue(door.hasCollider());
        assertFalse(door.isSolid());
    }

    @Test
    void leftDoorSpawnsPlayerToItsRight() {
        Door door = new Door(new Vector2(0, 48), 1, DoorEdge.LEFT);
        Vector2 spawn = door.arrivalSpawn(PLAYER);
        assertEquals(16.0, spawn.x(), DELTA);
        assertEquals(32.0, spawn.y(), DELTA);
    }

    @Test
    void rightDoorSpawnsPlayerToItsLeft() {
        Door door = new Door(new Vector2(384, 48), 2, DoorEdge.RIGHT);
        Vector2 spawn = door.arrivalSpawn(PLAYER);
        assertEquals(368.0, spawn.x(), DELTA);
        assertEquals(32.0, spawn.y(), DELTA);
    }

    @Test
    void overlapsDetectsTouchingPlayer() {
        Door door = new Door(new Vector2(0, 48), 1, DoorEdge.LEFT);
        GameObject player = new GameObject(new Vector2(8, 48), Layer.PLAYER);
        player.setCollider(new BoxCollider(Vector2.ZERO, PLAYER));
        assertTrue(door.overlaps(player));
    }
}
