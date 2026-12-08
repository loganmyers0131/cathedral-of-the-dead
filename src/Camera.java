public class Camera {
    private Vector2 position = Vector2.ZERO;

    public void update(Vector2 playerCenter, int roomPixelWidth, int roomPixelHeight) {
        double x, y;
        if (roomPixelWidth < Viewport.WIDTH) {
            x = -(Viewport.WIDTH - roomPixelWidth) / 2.0;
        } else {
            x = Math.max(0, Math.min(playerCenter.x() - Viewport.WIDTH / 2.0, roomPixelWidth - Viewport.WIDTH));
        }
        if (roomPixelHeight < Viewport.HEIGHT) {
            y = -(Viewport.HEIGHT - roomPixelHeight) / 2.0;
        } else {
            y = Math.max(0, Math.min(playerCenter.y() - Viewport.HEIGHT / 2.0, roomPixelHeight - Viewport.HEIGHT));
        }
        position = new Vector2(x, y);
    }

    public Vector2 getPosition() { return position; }
}
