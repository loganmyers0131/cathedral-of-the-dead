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
        Vector2 pos = cameraFor(700, 240, 1440, 480);
        assertEquals(380.0, pos.x(), DELTA);
        assertEquals(0.0, pos.y(), DELTA);
    }
    @Test void clampsToLeftEdge()  { assertEquals(0.0,   cameraFor(100, 240, 1440, 480).x(), DELTA); }
    @Test void clampsToRightEdge() { assertEquals(800.0, cameraFor(1400, 240, 1440, 480).x(), DELTA); }
    @Test void clampsToTopAndBottomInTallRoom() {
        assertEquals(0.0,   cameraFor(320, 100, 640, 960).y(), DELTA);
        assertEquals(480.0, cameraFor(320, 900, 640, 960).y(), DELTA);
    }
    @Test void roomSmallerThanScreenIsCentered() {
        Vector2 pos = cameraFor(200, 150, 400, 300);
        assertEquals(-120.0, pos.x(), DELTA);
        assertEquals(-90.0,  pos.y(), DELTA);
    }
    @Test void roomExactlyScreenSizedDoesNotScroll() {
        Vector2 pos = cameraFor(500, 400, 640, 480);
        assertEquals(0.0, pos.x(), DELTA);
        assertEquals(0.0, pos.y(), DELTA);
    }
}