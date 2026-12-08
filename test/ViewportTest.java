package test;
import org.junit.jupiter.api.Test;

import src.Viewport;

import static org.junit.jupiter.api.Assertions.*;

public class ViewportTest {

    // ── Constants ──────────────────────────────────────────────────────

    @Test
    void widthConstantIs640() {
        assertEquals(640, Viewport.WIDTH);
    }

    @Test
    void heightConstantIs480() {
        assertEquals(480, Viewport.HEIGHT);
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
        assertEquals(640, new Viewport(0, 0, 1.0).width());
    }

    @Test
    void heightAtScaleOne() {
        assertEquals(480, new Viewport(0, 0, 1.0).height());
    }

    @Test
    void widthAtScaleTwo() {
        assertEquals(1280, new Viewport(0, 0, 2.0).width());
    }

    @Test
    void heightAtScaleTwo() {
        assertEquals(960, new Viewport(0, 0, 2.0).height());
    }

    @Test
    void widthAtScaleHalf() {
        assertEquals(320, new Viewport(0, 0, 0.5).width());
    }

    @Test
    void heightAtScaleHalf() {
        assertEquals(240, new Viewport(0, 0, 0.5).height());
    }

    @Test
    void widthRoundsToNearest() {
        // 640 * 0.33 = 211.2 → rounds to 211
        assertEquals(211, new Viewport(0, 0, 0.33).width());
    }

    @Test
    void heightRoundsToNearest() {
        // 480 * 0.33 = 158.4 → rounds to 158
        assertEquals(158, new Viewport(0, 0, 0.33).height());
    }

    // ── fit() ──────────────────────────────────────────────────────────

    @Test
    void fitExactMatchReturnsScaleOne() {
        Viewport vp = Viewport.fit(640, 480);
        assertEquals(1.0, vp.scale(), 0.0001);
        assertEquals(0, vp.offsetX());
        assertEquals(0, vp.offsetY());
    }

    @Test
    void fitDoubleSizeReturnsScaleTwo() {
        Viewport vp = Viewport.fit(1280, 960);
        assertEquals(2.0, vp.scale(), 0.0001);
        assertEquals(0, vp.offsetX());
        assertEquals(0, vp.offsetY());
    }

    @Test
    void fitWiderPanelCentersHorizontally() {
        // Panel 1280×480 → scale = min(1280/640, 480/480) = 1.0
        // width=640, height=480, offsetX=(1280-640)/2=320, offsetY=0
        Viewport vp = Viewport.fit(1280, 480);
        assertEquals(1.0, vp.scale(), 0.0001);
        assertEquals(320, vp.offsetX());
        assertEquals(0, vp.offsetY());
    }

    @Test
    void fitTallerPanelCentersVertically() {
        // Panel 640×960 → scale = min(640/640, 960/480) = 1.0
        // width=640, height=480, offsetX=0, offsetY=(960-480)/2=240
        Viewport vp = Viewport.fit(640, 960);
        assertEquals(1.0, vp.scale(), 0.0001);
        assertEquals(0, vp.offsetX());
        assertEquals(240, vp.offsetY());
    }

    @Test
    void fitScalesDownWhenSmallerThanGame() {
        // Panel 320×240 → scale = min(320/640, 240/480) = 0.5
        Viewport vp = Viewport.fit(320, 240);
        assertEquals(0.5, vp.scale(), 0.0001);
        assertEquals(320, vp.width());
        assertEquals(240, vp.height());
        assertEquals(0, vp.offsetX());
        assertEquals(0, vp.offsetY());
    }

    @Test
    void fitNonUniformAspectLetterboxes() {
        // Panel 800×600 → scale = min(800/640, 600/480) = min(1.25, 1.25) = 1.25
        // width=800, height=600, offsets both 0
        Viewport vp = Viewport.fit(800, 600);
        assertEquals(1.25, vp.scale(), 0.0001);
        assertEquals(800, vp.width());
        assertEquals(600, vp.height());
        assertEquals(0, vp.offsetX());
        assertEquals(0, vp.offsetY());
    }

    @Test
    void fitVeryWidePanelPillarboxes() {
        // Panel 1920×480 → scale = min(1920/640, 480/480) = min(3, 1) = 1.0
        // width=640, height=480, offsetX=(1920-640)/2=640, offsetY=0
        Viewport vp = Viewport.fit(1920, 480);
        assertEquals(1.0, vp.scale(), 0.0001);
        assertEquals(640, vp.offsetX());
        assertEquals(0, vp.offsetY());
    }

    @Test
    void fitSquarePanel() {
        // Panel 480×480 → scale = min(480/640, 480/480) = min(0.75, 1.0) = 0.75
        // width=round(640*0.75)=480, height=round(480*0.75)=360
        // offsetX=(480-480)/2=0, offsetY=(480-360)/2=60
        Viewport vp = Viewport.fit(480, 480);
        assertEquals(0.75, vp.scale(), 0.0001);
        assertEquals(480, vp.width());
        assertEquals(360, vp.height());
        assertEquals(0, vp.offsetX());
        assertEquals(60, vp.offsetY());
    }

    @Test
    void fitOddPanelRoundsOffsets() {
        // Panel 641×481 → scale = min(641/640, 481/480) = min(1.0015625, 1.0020833) = 1.0015625
        // width=round(640*1.0015625)=round(641)=641, height=round(480*1.0015625)=round(480.75)=481
        // offsetX=(641-641)/2=0, offsetY=(481-481)/2=0
        Viewport vp = Viewport.fit(641, 481);
        assertEquals(641/640.0, vp.scale(), 0.0001);
        assertEquals(0, vp.offsetX());
        assertEquals(0, vp.offsetY());
    }

    @Test
    void fitSmallNonSquare() {
        // Panel 100×100 → scale = min(100/640, 100/480) = min(0.15625, 0.20833) = 0.15625
        // width=round(640*0.15625)=100, height=round(480*0.15625)=75
        // offsetX=(100-100)/2=0, offsetY=(100-75)/2=12
        Viewport vp = Viewport.fit(100, 100);
        assertEquals(100.0 / 640.0, vp.scale(), 0.0001);
        assertEquals(100, vp.width());
        assertEquals(75, vp.height());
        assertEquals(0, vp.offsetX());
        assertEquals(12, vp.offsetY());
    }
}
