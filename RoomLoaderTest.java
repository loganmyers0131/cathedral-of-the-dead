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
    void room1LoadsFromResources() {
        RoomData room = RoomLoader.load("room-1");
        assertEquals("room-1", room.id());
        assertEquals(15, room.tiles().length);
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
    void oneWayPlatformsAreNonSolidOneWayTileObjects() {
        RoomData room = RoomLoader.parse("t", List.of("---", "P.."));
        RoomLoader.build(room);
        assertEquals(1, GameObject.all().size());
        GameObject platform = GameObject.all().get(0);
        assertFalse(platform.isSolid());
        assertTrue(platform.isOneWay());
        assertTrue(platform.hasSprite());
        assertEquals(Layer.TILE, platform.getLayer());
        assertEquals(48.0, platform.getWorldCollider().size().x(), DELTA);
    }

    @Test
    void wallsAndPlatformsBuiltTogether() {
        RoomData room = RoomLoader.parse("t", List.of("#--", "P.."));
        RoomLoader.build(room);
        List<GameObject> objs = GameObject.all();
        assertEquals(2, objs.size());
        assertEquals(Layer.TILE, objs.get(0).getLayer());
        assertTrue(objs.get(0).isSolid());
        assertFalse(objs.get(0).isOneWay());
        assertEquals(Layer.TILE, objs.get(1).getLayer());
        assertFalse(objs.get(1).isSolid());
        assertTrue(objs.get(1).isOneWay());
    }
}
