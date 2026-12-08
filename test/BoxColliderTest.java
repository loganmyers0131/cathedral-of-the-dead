package test;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import src.BoxCollider;
import src.Vector2;

import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

public class BoxColliderTest {
    private static final double DELTA = 0.0001;

    // ── Construction ───────────────────────────────────────────────────

    @Test
    void constructWithVectors() {
        BoxCollider box = new BoxCollider(new Vector2(10, 20), new Vector2(30, 40));
        assertEquals(10.0, box.position().x(), DELTA);
        assertEquals(20.0, box.position().y(), DELTA);
        assertEquals(30.0, box.size().x(), DELTA);
        assertEquals(40.0, box.size().y(), DELTA);
    }

    @Test
    void constructWithDoubles() {
        BoxCollider box = new BoxCollider(5, 10, 15, 20);
        assertEquals(5.0, box.position().x(), DELTA);
        assertEquals(10.0, box.position().y(), DELTA);
        assertEquals(15.0, box.size().x(), DELTA);
        assertEquals(20.0, box.size().y(), DELTA);
    }

    @Test
    void constructWithDoublesEquivalentToVectors() {
        assertEquals(new BoxCollider(1, 2, 3, 4),
                     new BoxCollider(new Vector2(1, 2), new Vector2(3, 4)));
    }

    // ── Input validation ───────────────────────────────────────────────

    @Test
    void nullPositionThrows() {
        assertThrows(NullPointerException.class,
                () -> new BoxCollider(null, new Vector2(1, 1)));
    }

    @Test
    void nullSizeThrows() {
        assertThrows(NullPointerException.class,
                () -> new BoxCollider(new Vector2(1, 1), null));
    }

    @Test
    void negativeWidthThrows() {
        assertThrows(IllegalArgumentException.class,
                () -> new BoxCollider(0, 0, -1, 10));
    }

    @Test
    void negativeHeightThrows() {
        assertThrows(IllegalArgumentException.class,
                () -> new BoxCollider(0, 0, 10, -1));
    }

    @Test
    void negativeSizeVectorThrows() {
        assertThrows(IllegalArgumentException.class,
                () -> new BoxCollider(Vector2.ZERO, new Vector2(-5, -5)));
    }

    @Test
    void zeroSizeIsAllowed() {
        assertDoesNotThrow(() -> new BoxCollider(0, 0, 0, 0));
    }

    // ── Edge accessors ─────────────────────────────────────────────────

    @Test
    void leftReturnsPositionX() {
        assertEquals(7.0, new BoxCollider(7, 0, 10, 10).left(), DELTA);
    }

    @Test
    void rightReturnsPositionXPlusSizeX() {
        assertEquals(17.0, new BoxCollider(7, 0, 10, 10).right(), DELTA);
    }

    @Test
    void topReturnsPositionY() {
        assertEquals(3.0, new BoxCollider(0, 3, 10, 10).top(), DELTA);
    }

    @Test
    void bottomReturnsPositionYPlusSizeY() {
        assertEquals(13.0, new BoxCollider(0, 3, 10, 10).bottom(), DELTA);
    }

    @Test
    void edgesWithNegativePosition() {
        BoxCollider box = new BoxCollider(-10, -20, 5, 8);
        assertEquals(-10.0, box.left(), DELTA);
        assertEquals(-5.0, box.right(), DELTA);
        assertEquals(-20.0, box.top(), DELTA);
        assertEquals(-12.0, box.bottom(), DELTA);
    }

    // ── center() ───────────────────────────────────────────────────────

    @Test
    void centerOfSquareAtOrigin() {
        Vector2 c = new BoxCollider(0, 0, 10, 10).center();
        assertEquals(5.0, c.x(), DELTA);
        assertEquals(5.0, c.y(), DELTA);
    }

    @Test
    void centerWithOffsetPosition() {
        Vector2 c = new BoxCollider(10, 20, 4, 6).center();
        assertEquals(12.0, c.x(), DELTA);
        assertEquals(23.0, c.y(), DELTA);
    }

    @Test
    void centerWithNegativePosition() {
        Vector2 c = new BoxCollider(-8, -6, 4, 2).center();
        assertEquals(-6.0, c.x(), DELTA);
        assertEquals(-5.0, c.y(), DELTA);
    }

    @Test
    void centerWithOddDimensions() {
        Vector2 c = new BoxCollider(0, 0, 7, 3).center();
        assertEquals(3.5, c.x(), DELTA);
        assertEquals(1.5, c.y(), DELTA);
    }

    // ── intersects() ───────────────────────────────────────────────────
    //
    // intersects() chains four comparisons with &&:
    //   left  < other.right   (false when b is entirely to the right of a)
    //   right > other.left    (false when b is entirely to the left of a)
    //   top   < other.bottom  (false when b is entirely above a)
    //   bottom > other.top    (false when b is entirely below a)
    //
    // Each parameterized case stresses exactly one comparison so that
    // flipping that operator in isolation is caught. Symmetry is also
    // verified: intersects must agree regardless of call order.

    // Edge-touching (exactly abutting, no overlap) → false
    @ParameterizedTest(name = "edge-touching: b to the {0}")
    @MethodSource("edgeTouchingPairs")
    void edgeTouchingDoesNotIntersect(String dir, BoxCollider a, BoxCollider b) {
        assertFalse(a.intersects(b), () -> dir + ": a∩b should be false");
        assertFalse(b.intersects(a), () -> dir + ": b∩a should be false (symmetry)");
    }

    static Stream<Arguments> edgeTouchingPairs() {
        BoxCollider a = new BoxCollider(0, 0, 10, 10);
        return Stream.of(
            Arguments.of("right", a, new BoxCollider(10,  0, 10, 10)), // tests left < other.right
            Arguments.of("left",  a, new BoxCollider(-10, 0, 10, 10)), // tests right > other.left
            Arguments.of("below", a, new BoxCollider(0,   10, 10, 10)), // tests top < other.bottom
            Arguments.of("above", a, new BoxCollider(0,  -10, 10, 10))  // tests bottom > other.top
        );
    }

    // Gap-separated on one axis → false
    @ParameterizedTest(name = "separated: b to the {0}")
    @MethodSource("separatedPairs")
    void separatedDoesNotIntersect(String dir, BoxCollider a, BoxCollider b) {
        assertFalse(a.intersects(b), () -> dir + ": a∩b should be false");
        assertFalse(b.intersects(a), () -> dir + ": b∩a should be false (symmetry)");
    }

    static Stream<Arguments> separatedPairs() {
        BoxCollider a = new BoxCollider(0, 0, 10, 10);
        return Stream.of(
            Arguments.of("right",  a, new BoxCollider(20,   0, 10, 10)),
            Arguments.of("left",   a, new BoxCollider(-20,  0, 10, 10)),
            Arguments.of("below",  a, new BoxCollider(0,    20, 10, 10)),
            Arguments.of("above",  a, new BoxCollider(0,   -20, 10, 10))
        );
    }

    // Overlapping on both axes → true
    @ParameterizedTest(name = "overlapping: b to the {0}")
    @MethodSource("overlappingPairs")
    void overlappingIntersect(String dir, BoxCollider a, BoxCollider b) {
        assertTrue(a.intersects(b), () -> dir + ": a∩b should be true");
        assertTrue(b.intersects(a), () -> dir + ": b∩a should be true (symmetry)");
    }

    static Stream<Arguments> overlappingPairs() {
        BoxCollider a = new BoxCollider(0, 0, 10, 10);
        return Stream.of(
            Arguments.of("right",  a, new BoxCollider(5,  0, 10, 10)),
            Arguments.of("left",   a, new BoxCollider(-5, 0, 10, 10)),
            Arguments.of("below",  a, new BoxCollider(0,  5, 10, 10)),
            Arguments.of("above",  a, new BoxCollider(0, -5, 10, 10)),
            Arguments.of("corner", a, new BoxCollider(5,  5, 10, 10)),
            Arguments.of("inside", a, new BoxCollider(2,  2, 4,  4))
        );
    }

    @Test
    void identicalBoxesIntersect() {
        BoxCollider box = new BoxCollider(3, 4, 10, 10);
        assertTrue(box.intersects(new BoxCollider(3, 4, 10, 10)));
    }

    @Test
    void slightOverlapIntersects() {
        assertTrue(new BoxCollider(0, 0, 10, 10)
                  .intersects(new BoxCollider(9.99, 0, 10, 10)));
    }

    // ── withPosition() ─────────────────────────────────────────────────

    @Test
    void withPositionChangesPositionKeepsSize() {
        BoxCollider moved = new BoxCollider(1, 2, 10, 20)
                              .withPosition(new Vector2(50, 60));
        assertEquals(50.0, moved.position().x(), DELTA);
        assertEquals(60.0, moved.position().y(), DELTA);
        assertEquals(10.0, moved.size().x(), DELTA);
        assertEquals(20.0, moved.size().y(), DELTA);
    }

    @Test
    void withPositionReturnsNewInstance() {
        BoxCollider box = new BoxCollider(0, 0, 10, 10);
        assertNotSame(box, box.withPosition(new Vector2(5, 5)));
    }

    @Test
    void withPositionDoesNotMutateOriginal() {
        BoxCollider box = new BoxCollider(1, 2, 10, 20);
        box.withPosition(new Vector2(100, 200));
        assertEquals(1.0, box.position().x(), DELTA);
        assertEquals(2.0, box.position().y(), DELTA);
    }

    @Test
    void withPositionSameValueReturnsEqual() {
        BoxCollider box = new BoxCollider(5, 5, 10, 10);
        assertEquals(box, box.withPosition(box.position()));
    }

    @Test
    void withPositionNullThrows() {
        BoxCollider box = new BoxCollider(0, 0, 10, 10);
        assertThrows(NullPointerException.class, () -> box.withPosition(null));
    }

    // ── Record equality ────────────────────────────────────────────────

    @Test
    void equalFieldsProduceEqualRecords() {
        BoxCollider a = new BoxCollider(1, 2, 3, 4);
        BoxCollider b = new BoxCollider(1, 2, 3, 4);
        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());
    }

    @Test
    void differentPositionNotEqual() {
        assertNotEquals(new BoxCollider(1, 2, 3, 4),
                        new BoxCollider(5, 6, 3, 4));
    }

    @Test
    void differentSizeNotEqual() {
        assertNotEquals(new BoxCollider(1, 2, 3, 4),
                        new BoxCollider(1, 2, 5, 6));
    }

    // ── Edge cases ─────────────────────────────────────────────────────

    @Test
    void zeroSizeBoxEdgesAndCenter() {
        BoxCollider pt = new BoxCollider(5, 5, 0, 0);
        assertEquals(5.0, pt.left(), DELTA);
        assertEquals(5.0, pt.right(), DELTA);
        assertEquals(5.0, pt.top(), DELTA);
        assertEquals(5.0, pt.bottom(), DELTA);
        assertEquals(5.0, pt.center().x(), DELTA);
        assertEquals(5.0, pt.center().y(), DELTA);
    }

    @Test
    void zeroSizeBoxDoesNotIntersectItself() {
        // left < right is 0 < 0 → false
        assertFalse(new BoxCollider(5, 5, 0, 0).intersects(
                    new BoxCollider(5, 5, 0, 0)));
    }

    @Test
    void largeDimensions() {
        BoxCollider box = new BoxCollider(0, 0, 1e9, 1e9);
        assertEquals(1e9, box.right(), DELTA);
        assertEquals(1e9, box.bottom(), DELTA);
        assertEquals(5e8, box.center().x(), 1);
    }
}
