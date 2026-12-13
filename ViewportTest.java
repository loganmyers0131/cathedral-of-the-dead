import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class ViewportTest {

    // ── Constants ──────────────────────────────────────────────────────

    @Test
    void widthConstantIs320() {
        assertEquals(320, Viewport.WIDTH);
    }

    @Test
    void heightConstantIs240() {
        assertEquals(240, Viewport.HEIGHT);
    }

    // ── Record construction ────────────────────────────────────────────

    @Test
    void recordAccessorsReturnConstructorValues() {
        Viewport vp = new Viewport(10, 20, 2.5);
        assertEquals(10, vp.offsetX());
        assertEquals(20, vp.offsetY());
        assertEquals(2.5, vp.scale(), 0.0001);
    }

    @Test
    void recordEquality() {
        assertEquals(new Viewport(1, 2, 3.0), new Viewport(1, 2, 3.0));
    }

    @Test
    void recordInequalityDifferentOffset() {
        assertNotEquals(new Viewport(1, 2, 3.0), new Viewport(4, 5, 3.0));
    }

    @Test
    void recordInequalityDifferentScale() {
        assertNotEquals(new Viewport(1, 2, 3.0), new Viewport(1, 2, 4.0));
    }

    // ── width() / height() ─────────────────────────────────────────────

    @Test
    void widthAtScaleOne() {
        assertEquals(320, new Viewport(0, 0, 1.0).width());
    }

    @Test
    void heightAtScaleOne() {
        assertEquals(240, new Viewport(0, 0, 1.0).height());
    }

    @Test
    void widthAtScaleTwo() {
        assertEquals(640, new Viewport(0, 0, 2.0).width());
    }

    @Test
    void heightAtScaleTwo() {
        assertEquals(480, new Viewport(0, 0, 2.0).height());
    }

    @Test
    void widthAtScaleHalf() {
        assertEquals(160, new Viewport(0, 0, 0.5).width());
    }

    @Test
    void heightAtScaleHalf() {
        assertEquals(120, new Viewport(0, 0, 0.5).height());
    }

    @Test
    void widthRoundsToNearest() {
        // 320 * 0.33 = 105.6 → rounds to 106
        assertEquals(106, new Viewport(0, 0, 0.33).width());
    }

    @Test
    void heightRoundsToNearest() {
        // 240 * 0.33 = 79.2 → rounds to 79
        assertEquals(79, new Viewport(0, 0, 0.33).height());
    }

    // ── fit() ──────────────────────────────────────────────────────────

    @Test
    void fitExactMatchReturnsScaleOne() {
        Viewport vp = Viewport.fit(320, 240);
        assertEquals(1.0, vp.scale(), 0.0001);
        assertEquals(0, vp.offsetX());
        assertEquals(0, vp.offsetY());
    }

    @Test
    void fitDoubleSizeReturnsScaleTwo() {
        Viewport vp = Viewport.fit(640, 480);
        assertEquals(2.0, vp.scale(), 0.0001);
        assertEquals(0, vp.offsetX());
        assertEquals(0, vp.offsetY());
    }

    @Test
    void fitWiderPanelCentersHorizontally() {
        Viewport vp = Viewport.fit(640, 240);
        assertEquals(1.0, vp.scale(), 0.0001);
        assertEquals(160, vp.offsetX());
        assertEquals(0, vp.offsetY());
    }

    @Test
    void fitTallerPanelCentersVertically() {
        Viewport vp = Viewport.fit(320, 480);
        assertEquals(1.0, vp.scale(), 0.0001);
        assertEquals(0, vp.offsetX());
        assertEquals(120, vp.offsetY());
    }

    @Test
    void fitScalesDownWhenSmallerThanGame() {
        Viewport vp = Viewport.fit(160, 120);
        assertEquals(0.5, vp.scale(), 0.0001);
        assertEquals(160, vp.width());
        assertEquals(120, vp.height());
        assertEquals(0, vp.offsetX());
        assertEquals(0, vp.offsetY());
    }

    @Test
    void fitNonUniformAspectLetterboxes() {
        Viewport vp = Viewport.fit(800, 600);
        assertEquals(2.5, vp.scale(), 0.0001);
        assertEquals(800, vp.width());
        assertEquals(600, vp.height());
        assertEquals(0, vp.offsetX());
        assertEquals(0, vp.offsetY());
    }

    @Test
    void fitVeryWidePanelPillarboxes() {
        Viewport vp = Viewport.fit(960, 240);
        assertEquals(1.0, vp.scale(), 0.0001);
        assertEquals(320, vp.offsetX());
        assertEquals(0, vp.offsetY());
    }

    @Test
    void fitSquarePanel() {
        Viewport vp = Viewport.fit(240, 240);
        assertEquals(0.75, vp.scale(), 0.0001);
        assertEquals(240, vp.width());
        assertEquals(180, vp.height());
        assertEquals(0, vp.offsetX());
        assertEquals(30, vp.offsetY());
    }

    @Test
    void fitOddPanelRoundsOffsets() {
        Viewport vp = Viewport.fit(321, 241);
        assertEquals(321.0 / 320.0, vp.scale(), 0.0001);
        assertEquals(0, vp.offsetX());
        assertEquals(0, vp.offsetY());
    }

    @Test
    void fitSmallNonSquare() {
        Viewport vp = Viewport.fit(100, 100);
        assertEquals(100.0 / 320.0, vp.scale(), 0.0001);
        assertEquals(100, vp.width());
        assertEquals(75, vp.height());
        assertEquals(0, vp.offsetX());
        assertEquals(12, vp.offsetY());
    }
}
