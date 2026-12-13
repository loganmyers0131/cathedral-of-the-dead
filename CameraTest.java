import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class CameraTest {
    private static final double DELTA = 0.0001;

    private Vector2 cameraFor(double playerX, double playerY, int roomW, int roomH) {
        Camera camera = new Camera();
        camera.update(new Vector2(playerX, playerY), roomW, roomH);
        return camera.getPosition();
    }

    @Test void centersOnPlayerInMiddleOfWideRoom() {
        Vector2 pos = cameraFor(700, 120, 1440, 240);
        assertEquals(540.0, pos.x(), DELTA);
        assertEquals(0.0, pos.y(), DELTA);
    }
    @Test void clampsToLeftEdge()  { assertEquals(0.0,    cameraFor(100, 120, 1440, 240).x(), DELTA); }
    @Test void clampsToRightEdge() { assertEquals(1120.0, cameraFor(1400, 120, 1440, 240).x(), DELTA); }
    @Test void clampsToTopAndBottomInTallRoom() {
        assertEquals(0.0,   cameraFor(160, 100, 320, 960).y(), DELTA);
        assertEquals(720.0, cameraFor(160, 900, 320, 960).y(), DELTA);
    }
    @Test void roomSmallerThanScreenIsCentered() {
        Vector2 pos = cameraFor(100, 75, 200, 150);
        assertEquals(-60.0, pos.x(), DELTA);
        assertEquals(-45.0, pos.y(), DELTA);
    }
    @Test void roomExactlyScreenSizedDoesNotScroll() {
        Vector2 pos = cameraFor(200, 150, 320, 240);
        assertEquals(0.0, pos.x(), DELTA);
        assertEquals(0.0, pos.y(), DELTA);
    }
}
