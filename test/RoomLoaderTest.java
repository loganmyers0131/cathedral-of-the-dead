import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import java.util.List;

public class RoomLoaderTest {
    private static final double DELTA = 0.0001;

    @BeforeEach
    void setUp() {
        GameObject.clearAll();
    }

    // ── parse ──────────────────────────────────────────────────────────

    @Test
    void parseReadsIdAndTiles() {
        RoomData room = RoomLoader.parse("t", List.of("####", "#P.#", "####"));
        assertEquals("t", room.id());
        assertEquals(3, room.tiles().length);
        assertEquals('#', room.tiles()[0][0]);
        assertEquals('P', room.tiles()[1][1]);
        assertEquals('.', room.tiles()[1][2]);
    }

    @Test
    void spawnIsPlayerHeightAboveBottomOfSpawnTile() {
        RoomData room = RoomLoader.parse("t", List.of(
            "....", "....", "....", "....", "....", "...P"));
        assertEquals(48.0, room.spawn().x(), DELTA);
        assertEquals(64.0, room.spawn().y(), DELTA);
    }

    @Test
    void raggedRowThrows() {
        assertThrows(IllegalArgumentException.class,
            () -> RoomLoader.parse("t", List.of("####", "#P#", "####")));
    }

    @Test
    void missingSpawnThrows() {
        assertThrows(IllegalArgumentException.class,
            () -> RoomLoader.parse("t", List.of("####", "#..#", "####")));
    }

    @Test
    void twoSpawnsThrow() {
        assertThrows(IllegalArgumentException.class,
            () -> RoomLoader.parse("t", List.of("####", "#PP#", "####")));
    }

    @Test
    void emptyRoomThrows() {
        assertThrows(IllegalArgumentException.class,
            () -> RoomLoader.parse("t", List.of()));
    }

    // ── load ───────────────────────────────────────────────────────────

    @Test
    void missingRoomFileThrows() {
        assertThrows(IllegalArgumentException.class, () -> RoomLoader.load("does-not-exist"));
    }

    @Test
    void startRoomLoadsFromResources() {
        RoomData room = RoomLoader.load("start");
        assertEquals("start", room.id());
        assertEquals(30, room.tiles().length);
        assertEquals(40, room.tiles()[0].length);
    }

    // ── build ──────────────────────────────────────────────────────────

    @Test
    void buildMergesHorizontalRunsIntoOneSolidEach() {
        RoomData room = RoomLoader.parse("t", List.of("##..###", "P......"));
        RoomLoader.build(room);

        List<GameObject> tiles = GameObject.all();
        assertEquals(2, tiles.size());

        GameObject first = tiles.get(0);
        assertEquals(0.0, first.getPosition().x(), DELTA);
        assertEquals(0.0, first.getPosition().y(), DELTA);
        assertEquals(32.0, first.getWorldCollider().size().x(), DELTA);

        GameObject second = tiles.get(1);
        assertEquals(64.0, second.getPosition().x(), DELTA);
        assertEquals(48.0, second.getWorldCollider().size().x(), DELTA);
    }

    @Test
    void builtTilesAreSolidTileLayerObjectsWithSprites() {
        RoomLoader.build(RoomLoader.parse("t", List.of("#", "P")));
        GameObject tile = GameObject.all().get(0);
        assertTrue(tile.isSolid());
        assertTrue(tile.hasSprite());
        assertEquals(Layer.TILE, tile.getLayer());
        assertFalse(tile.hasPhysicsBody());
    }

    @Test
    void buildPlacesRowsAtTileHeightSpacing() {
        RoomLoader.build(RoomLoader.parse("t", List.of("#.", "#.", "P#")));
        assertEquals(3, GameObject.all().size());
        assertEquals(32.0, GameObject.all().get(2).getPosition().y(), DELTA);
        assertEquals(16.0, GameObject.all().get(2).getPosition().x(), DELTA);
    }

    @Test
    void buildOfRoomWithNoTilesCreatesNothing() {
        RoomLoader.build(RoomLoader.parse("t", List.of("..", "P.")));
        assertTrue(GameObject.all().isEmpty());
    }

    @Test
    void floorTilesAreNonSolidBackgroundSprites() {
        RoomData room = RoomLoader.parse("t", List.of("%%", "P%"));
        RoomLoader.build(room);
        // 2 floor objects from row 0 + 1 floor from row 1 = 3 floors, no walls
        assertEquals(3, GameObject.all().size());
        for (GameObject obj : GameObject.all()) {
            assertFalse(obj.isSolid());
            assertTrue(obj.hasSprite());
            assertEquals(Layer.BACKGROUND, obj.getLayer());
        }
    }

    @Test
    void wallsAndFloorsBuiltTogether() {
        RoomData room = RoomLoader.parse("t", List.of("#%", "P%"));
        RoomLoader.build(room);
        List<GameObject> objs = GameObject.all();
        assertEquals(3, objs.size());
        // first object is the merged wall run on row 0
        assertEquals(Layer.TILE, objs.get(0).getLayer());
        assertTrue(objs.get(0).isSolid());
        // remaining are floors
        for (int i = 1; i < objs.size(); i++) {
            assertEquals(Layer.BACKGROUND, objs.get(i).getLayer());
            assertFalse(objs.get(i).isSolid());
        }
    }
}