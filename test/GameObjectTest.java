package test;
import org.junit.jupiter.api.Test;

import src.BoxCollider;
import src.GameObject;
import src.Layer;
import src.Sprite;
import src.Vector2;

import org.junit.jupiter.api.BeforeEach;
import static org.junit.jupiter.api.Assertions.*;

import java.util.List;

public class GameObjectTest {
    private GameObject obj;
    private static final double DELTA = 0.0001;

    @BeforeEach
    void setUp() {
        GameObject.clearAll();
        obj = new GameObject(Vector2.ZERO, Layer.PLAYER);
    }

    // ── Construction ──────────────────────────────────────────────────

    @Test
    void nullPositionThrows() {
        assertThrows(NullPointerException.class, () -> new GameObject(null, Layer.PLAYER));
    }

    @Test
    void nullLayerThrows() {
        assertThrows(NullPointerException.class, () -> new GameObject(Vector2.ZERO, null));
    }

    @Test
    void newObjectHasNoColliderOrSprite() {
        assertFalse(obj.hasCollider());
        assertFalse(obj.hasSprite());
        assertNull(obj.getLocalCollider());
        assertNull(obj.getWorldCollider());
        assertNull(obj.getSprite());
    }

    @Test
    void newObjectHasDefaultSpriteOffset() {
        assertEquals(Vector2.ZERO, obj.getSpriteOffset());
    }

    @Test
    void newObjectPositionMatchesConstructor() {
        GameObject positioned = new GameObject(new Vector2(5, 10), Layer.TILE);
        assertEquals(5.0, positioned.getPosition().x(), DELTA);
        assertEquals(10.0, positioned.getPosition().y(), DELTA);
    }

    @Test
    void newObjectLayerMatchesConstructor() {
        assertEquals(Layer.TILE, new GameObject(Vector2.ZERO, Layer.TILE).getLayer());
    }

    @Test
    void zEqualsLayerZWhenNoOffset() {
        assertEquals(400.0, obj.getZ(), DELTA);
        GameObject bgObj = new GameObject(Vector2.ZERO, Layer.BACKGROUND);
        assertEquals(0.0, bgObj.getZ(), DELTA);
    }

    // ── Position ──────────────────────────────────────────────────────

    @Test
    void setPositionUpdatesPosition() {
        obj.setPosition(new Vector2(3, 7));
        assertEquals(3.0, obj.getPosition().x(), DELTA);
        assertEquals(7.0, obj.getPosition().y(), DELTA);
    }

    @Test
    void setPositionOverloadUpdatesPosition() {
        obj.setPosition(10, 20);
        assertEquals(10.0, obj.getPosition().x(), DELTA);
        assertEquals(20.0, obj.getPosition().y(), DELTA);
    }

    @Test
    void setPositionNullThrows() {
        assertThrows(NullPointerException.class, () -> obj.setPosition((Vector2) null));
    }

    // ── Collider ──────────────────────────────────────────────────────

    @Test
    void setColliderUpdatesHasCollider() {
        assertFalse(obj.hasCollider());
        obj.setCollider(new BoxCollider(0, 0, 10, 10));
        assertTrue(obj.hasCollider());
    }

    @Test
    void clearColliderRemovesCollider() {
        obj.setCollider(new BoxCollider(0, 0, 10, 10));
        obj.clearCollider();
        assertFalse(obj.hasCollider());
        assertNull(obj.getLocalCollider());
        assertNull(obj.getWorldCollider());
    }

    @Test
    void getLocalColliderReturnsSameReference() {
        BoxCollider col = new BoxCollider(1, 2, 3, 4);
        obj.setCollider(col);
        assertSame(col, obj.getLocalCollider());
    }

    @Test
    void getWorldColliderAddsPositionToColliderPosition() {
        obj.setPosition(new Vector2(100, 200));
        obj.setCollider(new BoxCollider(5, 10, 20, 30));

        BoxCollider world = obj.getWorldCollider();
        assertNotNull(world);
        assertEquals(105.0, world.position().x(), DELTA);
        assertEquals(210.0, world.position().y(), DELTA);
        assertEquals(20.0, world.size().x(), DELTA);
        assertEquals(30.0, world.size().y(), DELTA);
    }

    @Test
    void getWorldColliderWithZeroPositionMatchesLocal() {
        obj.setCollider(new BoxCollider(3, 4, 5, 6));
        BoxCollider world = obj.getWorldCollider();
        assertEquals(3.0, world.position().x(), DELTA);
        assertEquals(4.0, world.position().y(), DELTA);
        assertEquals(5.0, world.size().x(), DELTA);
        assertEquals(6.0, world.size().y(), DELTA);
    }

    @Test
    void getWorldColliderChangesWhenPositionChanges() {
        obj.setCollider(new BoxCollider(0, 0, 10, 10));
        obj.setPosition(new Vector2(50, 60));

        BoxCollider world = obj.getWorldCollider();
        assertEquals(50.0, world.position().x(), DELTA);
        assertEquals(60.0, world.position().y(), DELTA);
    }

    @Test
    void setColliderNullIsAllowed() {
        obj.setCollider(null);
        assertFalse(obj.hasCollider());
    }

    // ── Sprite ────────────────────────────────────────────────────────

    @Test
    void setSpriteUpdatesHasSprite() {
        assertFalse(obj.hasSprite());
        obj.setSprite(new Sprite(java.awt.Color.RED, 10, 10));
        assertTrue(obj.hasSprite());
    }

    @Test
    void setSpriteNullThrows() {
        assertThrows(NullPointerException.class, () -> obj.setSprite(null));
    }

    @Test
    void setSpriteWithNullOffsetThrows() {
        Sprite sprite = new Sprite(java.awt.Color.RED, 10, 10);
        assertThrows(NullPointerException.class, () -> obj.setSprite(sprite, null));
    }

    @Test
    void setSpriteWithOffsetStoresOffset() {
        Sprite sprite = new Sprite(java.awt.Color.RED, 10, 10);
        obj.setSprite(sprite, new Vector2(5, 10));
        assertEquals(5.0, obj.getSpriteOffset().x(), DELTA);
        assertEquals(10.0, obj.getSpriteOffset().y(), DELTA);
    }

    @Test
    void setSpriteWithoutOffsetDefaultsToZero() {
        Sprite sprite = new Sprite(java.awt.Color.RED, 10, 10);
        obj.setSprite(sprite);
        assertEquals(Vector2.ZERO, obj.getSpriteOffset());
    }

    @Test
    void clearSpriteRemovesSpriteAndResetsOffset() {
        Sprite sprite = new Sprite(java.awt.Color.RED, 10, 10);
        obj.setSprite(sprite, new Vector2(5, 5));
        obj.clearSprite();
        assertFalse(obj.hasSprite());
        assertNull(obj.getSprite());
        assertEquals(Vector2.ZERO, obj.getSpriteOffset());
    }

    @Test
    void getSpriteReturnsSameReference() {
        Sprite sprite = new Sprite(java.awt.Color.RED, 10, 10);
        obj.setSprite(sprite);
        assertSame(sprite, obj.getSprite());
    }

    // ── getSpritePosition (critical for Sprite refactor) ──────────────

    @Test
    void getSpritePositionIsPositionPlusOffset() {
        obj.setPosition(new Vector2(50, 60));
        obj.setSprite(new Sprite(java.awt.Color.RED, 10, 10),
                new Vector2(5, -3));

        Vector2 spritePos = obj.getSpritePosition();
        assertEquals(55.0, spritePos.x(), DELTA);
        assertEquals(57.0, spritePos.y(), DELTA);
    }

    @Test
    void getSpritePositionEqualsPositionWhenNoOffset() {
        obj.setPosition(new Vector2(20, 30));
        obj.setSprite(new Sprite(java.awt.Color.RED, 10, 10));

        Vector2 spritePos = obj.getSpritePosition();
        assertEquals(20.0, spritePos.x(), DELTA);
        assertEquals(30.0, spritePos.y(), DELTA);
    }

    @Test
    void getSpritePositionUpdatesWithPosition() {
        obj.setSprite(new Sprite(java.awt.Color.RED, 10, 10),
                new Vector2(10, 10));

        obj.setPosition(new Vector2(100, 200));
        Vector2 spritePos = obj.getSpritePosition();
        assertEquals(110.0, spritePos.x(), DELTA);
        assertEquals(210.0, spritePos.y(), DELTA);

        obj.setPosition(new Vector2(300, 400));
        spritePos = obj.getSpritePosition();
        assertEquals(310.0, spritePos.x(), DELTA);
        assertEquals(410.0, spritePos.y(), DELTA);
    }

    @Test
    void getSpritePositionAtOriginWithNoOffset() {
        obj.setSprite(new Sprite(java.awt.Color.RED, 10, 10));
        Vector2 spritePos = obj.getSpritePosition();
        assertEquals(0.0, spritePos.x(), DELTA);
        assertEquals(0.0, spritePos.y(), DELTA);
    }

    @Test
    void getSpritePositionWithNegativePosition() {
        obj.setPosition(new Vector2(-15, -25));
        obj.setSprite(new Sprite(java.awt.Color.RED, 10, 10),
                new Vector2(5, 5));
        Vector2 spritePos = obj.getSpritePosition();
        assertEquals(-10.0, spritePos.x(), DELTA);
        assertEquals(-20.0, spritePos.y(), DELTA);
    }

    // ── Layer & Z ─────────────────────────────────────────────────────

    @Test
    void zOffsetChangesGetZ() {
        obj.setZOffset(-25.0);
        assertEquals(375.0, obj.getZ(), DELTA);
        obj.setZOffset(20.0);
        assertEquals(420.0, obj.getZ(), DELTA);
    }

    @Test
    void zOffsetBoundaryValuesAreValid() {
        obj.setZOffset(-49);
        assertEquals(351.0, obj.getZ(), DELTA);
        obj.setZOffset(49.0);
        assertEquals(449.0, obj.getZ(), DELTA);
    }

    @Test
    void zOffsetOutOfRangeThrows() {
        assertThrows(IllegalArgumentException.class, () -> obj.setZOffset(-49.0001));
        assertThrows(IllegalArgumentException.class, () -> obj.setZOffset(49.0001));
    }

    @Test
    void zOffsetNaNThrows() {
        assertThrows(IllegalArgumentException.class, () -> obj.setZOffset(Double.NaN));
    }

    @Test
    void zOffsetPositiveInfinityThrows() {
        assertThrows(IllegalArgumentException.class, () -> obj.setZOffset(Double.POSITIVE_INFINITY));
    }

    @Test
    void zOffsetNegativeInfinityThrows() {
        assertThrows(IllegalArgumentException.class, () -> obj.setZOffset(Double.NEGATIVE_INFINITY));
    }

    @Test
    void zOffsetFailsPreservesPreviousValue() {
        obj.setZOffset(10.0);
        assertEquals(410.0, obj.getZ(), DELTA);
        try {
            obj.setZOffset(50.0);
        } catch (IllegalArgumentException ignored) {
        }
        assertEquals(410.0, obj.getZ(), DELTA);
    }

    @Test
    void setLayerNullThrows() {
        assertThrows(NullPointerException.class, () -> obj.setLayer(null));
    }

    @Test
    void setLayerUpdatesZ() {
        obj.setLayer(Layer.BACKGROUND);
        assertEquals(0.0, obj.getZ(), DELTA);
        obj.setLayer(Layer.HUD);
        assertEquals(700.0, obj.getZ(), DELTA);
    }

    @Test
    void zReflectsLayerPlusOffsetAfterLayerChange() {
        obj.setZOffset(10);
        obj.setLayer(Layer.ENEMY);
        assertEquals(310.0, obj.getZ(), DELTA);
    }

    @Test
    void zOffsetPreservedAcrossLayerChange() {
        obj.setZOffset(25);
        obj.setLayer(Layer.PROJECTILE);
        assertEquals(525.0, obj.getZ(), DELTA);
    }

    // ── destroy / clearAll ────────────────────────────────────────────

    @Test
    void destroyRemovesFromInstances() {
        obj.destroy();
        List<GameObject> instances = GameObject.sortByZ();
        assertFalse(instances.contains(obj));
    }

    @Test
    void destroyOnlyRemovesTarget() {
        GameObject other = new GameObject(Vector2.ZERO, Layer.TILE);
        obj.destroy();
        List<GameObject> instances = GameObject.sortByZ();
        assertEquals(1, instances.size());
        assertSame(other, instances.get(0));
    }

    @Test
    void clearAllEmptiesInstances() {
        new GameObject(Vector2.ZERO, Layer.TILE);
        new GameObject(Vector2.ZERO, Layer.ENEMY);
        GameObject.clearAll();
        assertTrue(GameObject.sortByZ().isEmpty());
    }

    @Test
    void objectStillUsableAfterDestroy() {
        obj.destroy();
        obj.setPosition(new Vector2(1, 1));
        assertEquals(1.0, obj.getPosition().x(), DELTA);
    }

    @Test
    void doubleDestroyDoesNotThrow() {
        obj.destroy();
        assertDoesNotThrow(() -> obj.destroy());
    }

    // ── sortByZ ───────────────────────────────────────────────────────

    @Test
    void sortByZReturnsCorrectOrder() {
        GameObject.clearAll();
        new GameObject(Vector2.ZERO, Layer.ENEMY);
        new GameObject(Vector2.ZERO, Layer.BACKGROUND);
        new GameObject(Vector2.ZERO, Layer.PLAYER);

        List<GameObject> sorted = GameObject.sortByZ();
        assertEquals(3, sorted.size());
        assertEquals(Layer.BACKGROUND, sorted.get(0).getLayer());
        assertEquals(Layer.ENEMY, sorted.get(1).getLayer());
        assertEquals(Layer.PLAYER, sorted.get(2).getLayer());
    }

    @Test
    void sortByZWithDuplicateZReturnsAll() {
        GameObject.clearAll();
        new GameObject(Vector2.ZERO, Layer.PLAYER);
        new GameObject(Vector2.ZERO, Layer.PLAYER);
        new GameObject(Vector2.ZERO, Layer.PLAYER);

        List<GameObject> sorted = GameObject.sortByZ();
        assertEquals(3, sorted.size());
        for (GameObject g : sorted) {
            assertEquals(400.0, g.getZ(), DELTA);
        }
    }

    @Test
    void sortByZRespectsZOffset() {
        GameObject.clearAll();
        GameObject low = new GameObject(Vector2.ZERO, Layer.PLAYER);
        low.setZOffset(-20);
        GameObject high = new GameObject(Vector2.ZERO, Layer.BACKGROUND);
        high.setZOffset(20);

        List<GameObject> sorted = GameObject.sortByZ();
        assertSame(high, sorted.get(0));
        assertSame(low, sorted.get(1));
    }

    @Test
    void sortByZOnEmptyListReturnsEmpty() {
        GameObject.clearAll();
        assertTrue(GameObject.sortByZ().isEmpty());
    }

    // ── Integration: position + collider + sprite together ────────────

    @Test
    void worldColliderAndSpritePositionTrackObjectPosition() {
        obj.setPosition(new Vector2(50, 50));
        obj.setCollider(new BoxCollider(0, 0, 16, 16));
        obj.setSprite(new Sprite(java.awt.Color.BLUE, 16, 16),
                new Vector2(2, 2));

        BoxCollider wc = obj.getWorldCollider();
        Vector2 sp = obj.getSpritePosition();

        // collider world position should be object position + collider local offset
        assertEquals(50.0, wc.position().x(), DELTA);
        assertEquals(50.0, wc.position().y(), DELTA);

        // sprite position should be object position + sprite offset
        assertEquals(52.0, sp.x(), DELTA);
        assertEquals(52.0, sp.y(), DELTA);
    }

    @Test
    void moveUpdatesWorldColliderAndSpritePosition() {
        obj.setPosition(new Vector2(10, 10));
        obj.setCollider(new BoxCollider(1, 1, 8, 8));
        obj.setSprite(new Sprite(java.awt.Color.GREEN, 8, 8),
                new Vector2(3, 3));

        obj.setPosition(new Vector2(100, 200));

        BoxCollider wc = obj.getWorldCollider();
        assertEquals(101.0, wc.position().x(), DELTA);
        assertEquals(201.0, wc.position().y(), DELTA);

        Vector2 sp = obj.getSpritePosition();
        assertEquals(103.0, sp.x(), DELTA);
        assertEquals(203.0, sp.y(), DELTA);
    }
}
