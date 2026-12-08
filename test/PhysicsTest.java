import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class PhysicsTest {
    private static final double DELTA = 0.0001;

    @BeforeEach
    void setUp() {
        GameObject.clearAll();
    }

    // ── Helpers ────────────────────────────────────────────────────────

    /** A static solid: collider but no physics body. */
    private GameObject solid(double x, double y, double w, double h) {
        GameObject g = new GameObject(new Vector2(x, y), Layer.TILE);
        g.setCollider(new BoxCollider(0, 0, w, h));
        g.setSolid(true);
        return g;
    }

    /**
     * A physics body (collider + body). Gravity is disabled and max-fall
     * raised so callers control the per-step displacement exactly:
     * with dt = {@link #DT}, displacement = velocity * DT.
     */
    private static final double DT = 0.01; // < MAX_DT (1/30), so never clamped
    private GameObject body(double x, double y, double w, double h, Vector2 vel) {
        GameObject g = new GameObject(new Vector2(x, y), Layer.PLAYER);
        g.setCollider(new BoxCollider(0, 0, w, h));
        PhysicsBody pb = new PhysicsBody();
        pb.setVelocity(vel);
        pb.setGravityScale(0);
        pb.setMaxFallSpeed(100000);
        g.setPhysicsBody(pb);
        return g;
    }

    // ── Constants ──────────────────────────────────────────────────────

    @Test
    void gravityConstantIs1000() {
        assertEquals(1000.0, Physics.GRAVITY, DELTA);
    }

    // ── No-op / skipping cases ─────────────────────────────────────────

    @Test
    void stepWithNoGameObjectsDoesNotThrow() {
        assertDoesNotThrow(() -> Physics.step(DT));
    }

    @Test
    void solidWithoutPhysicsBodyStaysPut() {
        GameObject wall = solid(50, 50, 10, 10);
        Physics.step(DT);
        assertEquals(50.0, wall.getPosition().x(), DELTA);
        assertEquals(50.0, wall.getPosition().y(), DELTA);
    }

    @Test
    void colliderWithoutBodyHasNoVelocity() {
        GameObject wall = solid(0, 0, 10, 10);
        for (int i = 0; i < 5; i++) Physics.step(DT);
        assertNull(wall.getPhysicsBody());
        assertEquals(0.0, wall.getPosition().y(), DELTA);
    }

    // ── Free fall under gravity ────────────────────────────────────────

    @Test
    void bodyAcceleratesDownwardUnderGravity() {
        GameObject g = body(0, 0, 10, 10, Vector2.ZERO);
        g.getPhysicsBody().setGravityScale(1.0); // default
        // vy = 0 + 1000*0.01 = 10 ; d.y = 10*0.01 = 0.1
        Physics.step(DT);
        assertEquals(0.1, g.getPosition().y(), DELTA);
        assertEquals(10.0, g.getPhysicsBody().getVelocity().y(), DELTA);
    }

    @Test
    void repeatedStepsAccumulateVelocity() {
        GameObject g = body(0, 0, 10, 10, Vector2.ZERO);
        g.getPhysicsBody().setGravityScale(1.0);
        // step1 vy=10 d=0.1 pos=0.1 ; step2 vy=20 d=0.2 pos=0.3 ; step3 vy=30 d=0.3 pos=0.6
        Physics.step(DT);
        Physics.step(DT);
        Physics.step(DT);
        assertEquals(0.6, g.getPosition().y(), DELTA);
        assertEquals(30.0, g.getPhysicsBody().getVelocity().y(), DELTA);
    }

    @Test
    void gravityScaleZeroDisablesFalling() {
        GameObject g = body(0, 0, 10, 10, Vector2.ZERO); // gs=0 already
        Physics.step(DT);
        assertEquals(0.0, g.getPosition().y(), DELTA);
        assertEquals(0.0, g.getPhysicsBody().getVelocity().y(), DELTA);
    }

    @Test
    void maxFallSpeedCapsDownwardVelocity() {
        GameObject g = body(0, 0, 10, 10, Vector2.ZERO);
        g.getPhysicsBody().setGravityScale(1.0);
        g.getPhysicsBody().setMaxFallSpeed(5);
        // vy = 0 + 10 = 10 → capped to 5 ; d.y = 5*0.01 = 0.05
        Physics.step(DT);
        assertEquals(5.0, g.getPhysicsBody().getVelocity().y(), DELTA);
        assertEquals(0.05, g.getPosition().y(), DELTA);
    }

    // ── dt clamping (MAX_DT = 1/30) ────────────────────────────────────

    @Test
    void dtLargerThanMaxDtIsClamped() {
        // v=(30,0). dt=10 clamped to 1/30 → d.x = 30/30 = 1
        GameObject g = body(0, 0, 10, 10, new Vector2(30, 0));
        Physics.step(10.0);
        assertEquals(1.0, g.getPosition().x(), DELTA);
    }

    @Test
    void clampedStepMatchesMaxDtStep() {
        GameObject a = body(0, 0, 10, 10, new Vector2(30, 0));
        GameObject b = body(0, 0, 10, 10, new Vector2(30, 0));
        Physics.step(10.0);          // clamped to 1/30
        Physics.step(1.0 / 30.0);    // exactly the clamp value
        assertEquals(a.getPosition().x(), b.getPosition().x(), DELTA);
    }

    @Test
    void dtAtHalfMaxDtIsNotClamped() {
        // v=(60,0). dt=1/60 < 1/30 → d.x = 60/60 = 1
        GameObject g = body(0, 0, 10, 10, new Vector2(60, 0));
        Physics.step(1.0 / 60.0);
        assertEquals(1.0, g.getPosition().x(), DELTA);
    }

    // ── Vertical collision: landing (grounded) ─────────────────────────

    @Test
    void landingOnSolidSetsGroundedAndZeroesVerticalVelocity() {
        solid(0, 100, 100, 10);                 // top edge y=100
        GameObject g = body(0, 89, 10, 10, new Vector2(0, 500));
        // d.y = 500*0.01 = 5 → pos.y=94, box bottom=104 overlaps solid top 100
        // snap: fix = 100 - 104 = -4 → pos.y=90 (bottom rests on 100)
        Physics.step(DT);

        assertTrue(g.getPhysicsBody().isGrounded());
        assertEquals(0.0, g.getPhysicsBody().getVelocity().y(), DELTA);
        assertEquals(90.0, g.getPosition().y(), DELTA);
        assertEquals(100.0, g.getWorldCollider().bottom(), DELTA);
    }

    @Test
    void noOverlapWhenBottomExactlyTouchesTop() {
        solid(0, 100, 100, 10);                 // top edge y=100
        GameObject g = body(0, 85, 10, 10, new Vector2(0, 500));
        // d.y=5 → pos.y=90, box bottom=100 == solid top 100 → strict < so NO overlap
        Physics.step(DT);
        assertFalse(g.getPhysicsBody().isGrounded());
        assertEquals(90.0, g.getPosition().y(), DELTA);
        assertEquals(500.0, g.getPhysicsBody().getVelocity().y(), DELTA);
    }

    // ── Vertical collision: ceiling ────────────────────────────────────

    @Test
    void hittingCeilingSetsTouchingCeilingAndZeroesVerticalVelocity() {
        solid(0, 100, 100, 10);                 // bottom edge y=110
        GameObject g = body(0, 114, 10, 10, new Vector2(0, -500));
        // d.y = -5 → pos.y=109, box top=109 < solid bottom 110 → overlap
        // snap: fix = 110 - 109 = +1 → pos.y=110 (top rests just under 110)
        Physics.step(DT);

        assertTrue(g.getPhysicsBody().isTouchingCeiling());
        assertEquals(0.0, g.getPhysicsBody().getVelocity().y(), DELTA);
        assertEquals(110.0, g.getPosition().y(), DELTA);
        assertEquals(110.0, g.getWorldCollider().top(), DELTA);
    }

    // ── Horizontal collision: right wall ───────────────────────────────

    @Test
    void movingRightIntoSolidSetsTouchingRightAndZeroesHorizontalVelocity() {
        solid(25, 0, 10, 10);                   // left edge x=25
        GameObject g = body(11, 0, 10, 10, new Vector2(500, 0));
        // d.x=5 → pos.x=16, box right=26 > solid left 25 → overlap
        // snap: fix = 25 - 26 = -1 → pos.x=15 (right rests on 25)
        Physics.step(DT);

        assertTrue(g.getPhysicsBody().isTouchingRight());
        assertEquals(0.0, g.getPhysicsBody().getVelocity().x(), DELTA);
        assertEquals(15.0, g.getPosition().x(), DELTA);
        assertEquals(25.0, g.getWorldCollider().right(), DELTA);
    }

    // ── Horizontal collision: left wall ────────────────────────────────

    @Test
    void movingLeftIntoSolidSetsTouchingLeftAndZeroesHorizontalVelocity() {
        solid(15, 0, 10, 10);                   // right edge x=25
        GameObject g = body(29, 0, 10, 10, new Vector2(-500, 0));
        // d.x=-5 → pos.x=24, box left=24 < solid right 25 → overlap
        // snap: fix = 25 - 24 = +1 → pos.x=25 (left rests on 25)
        Physics.step(DT);

        assertTrue(g.getPhysicsBody().isTouchingLeft());
        assertEquals(0.0, g.getPhysicsBody().getVelocity().x(), DELTA);
        assertEquals(25.0, g.getPosition().x(), DELTA);
        assertEquals(25.0, g.getWorldCollider().left(), DELTA);
    }

    // ── No collision when passing alongside ────────────────────────────

    @Test
    void bodyPassingBesideSolidIsNotAffected() {
        solid(100, 100, 10, 10);
        GameObject g = body(0, 0, 10, 10, new Vector2(50, 50));
        // d=(0.5,0.5) → box(0.5,0.5,10.5,10.5) far from solid
        Physics.step(DT);

        assertEquals(0.5, g.getPosition().x(), DELTA);
        assertEquals(0.5, g.getPosition().y(), DELTA);
        assertEquals(50.0, g.getPhysicsBody().getVelocity().x(), DELTA);
        assertEquals(50.0, g.getPhysicsBody().getVelocity().y(), DELTA);
    }

    // ── Axis separation: diagonal fall ─────────────────────────────────

    @Test
    void diagonalFallLandsAndKeepsHorizontalVelocity() {
        solid(0, 100, 100, 10);
        GameObject g = body(0, 89, 10, 10, new Vector2(100, 500));
        // X: d.x=1 → pos.x=1, box y(89..99) no overlap. Y: d.y=5 → pos.y=94 overlaps,
        //    snap to pos.y=90. Horizontal motion is preserved by axis separation.
        Physics.step(DT);

        assertEquals(1.0, g.getPosition().x(), DELTA);
        assertEquals(90.0, g.getPosition().y(), DELTA);
        assertEquals(100.0, g.getPhysicsBody().getVelocity().x(), DELTA); // unchanged
        assertEquals(0.0, g.getPhysicsBody().getVelocity().y(), DELTA);   // zeroed by landing
        assertTrue(g.getPhysicsBody().isGrounded());
    }

    // ── Contact flag lifecycle ─────────────────────────────────────────

    @Test
    void contactsAreClearedAtStartOfEachStep() {
        solid(0, 100, 100, 10);
        GameObject g = body(0, 90, 10, 10, Vector2.ZERO); // v=0, gs=0 → no movement
        g.getPhysicsBody().setGrounded(true);              // stale flag

        Physics.step(DT);                                  // cleared at start, never re-set

        assertFalse(g.getPhysicsBody().isGrounded());
    }

    @Test
    void touchingLeftAndRightAreIndependent() {
        GameObject g = body(0, 0, 10, 10, Vector2.ZERO);
        g.getPhysicsBody().setTouchingLeft(true);
        assertFalse(g.getPhysicsBody().isTouchingRight());
    }

    // ── Multiple bodies ────────────────────────────────────────────────

    @Test
    void multipleBodiesEachMoveIndependently() {
        GameObject a = body(0, 0, 10, 10, new Vector2(0, 200));   // d.y=2
        GameObject b = body(100, 50, 10, 10, new Vector2(0, 300)); // d.y=3
        Physics.step(DT);

        assertEquals(2.0, a.getPosition().y(), DELTA);
        assertEquals(53.0, b.getPosition().y(), DELTA);
    }

    @Test
    void twoBodiesLandOnSeparateSolids() {
        solid(0, 100, 10, 10);
        solid(100, 150, 10, 10);
        GameObject a = body(0, 89, 10, 10, new Vector2(0, 500));   // lands at 90
        GameObject b = body(100, 139, 10, 10, new Vector2(0, 500)); // lands at 140
        Physics.step(DT);

        assertTrue(a.getPhysicsBody().isGrounded());
        assertTrue(b.getPhysicsBody().isGrounded());
        assertEquals(90.0, a.getPosition().y(), DELTA);
        assertEquals(140.0, b.getPosition().y(), DELTA);
    }
    
    @Test
    void nonSolidColliderDoesNotBlockBody() {
        GameObject trigger = new GameObject(new Vector2(0, 100), Layer.ITEM);
        trigger.setCollider(new BoxCollider(0, 0, 100, 10));
        GameObject g = body(0, 89, 10, 10, new Vector2(0, 500));
        Physics.step(DT);

        assertFalse(g.getPhysicsBody().isGrounded());
        assertEquals(94.0, g.getPosition().y(), DELTA);
        assertEquals(500.0, g.getPhysicsBody().getVelocity().y(), DELTA);
    }

    @Test
    void tinyOverlapFromRoundingIsIgnored() {
        solid(0, 100, 1000, 10);
        GameObject g = body(0, 90 + 1e-9, 10, 10, new Vector2(100, 0));
        Physics.step(DT);

        assertEquals(1.0, g.getPosition().x(), DELTA);
        assertFalse(g.getPhysicsBody().isTouchingRight());
        assertFalse(g.getPhysicsBody().isTouchingLeft());
    }
}
