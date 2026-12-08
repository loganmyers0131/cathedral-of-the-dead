package src;
public record Viewport(int offsetX, int offsetY, double scale) {
    public static final int WIDTH = 640, HEIGHT = 480;

    public static Viewport fit(int panelW, int panelH) {
        double scale = Math.min((double) panelW / WIDTH, (double) panelH / HEIGHT);
        int w = (int) Math.round(WIDTH * scale), h = (int) Math.round(HEIGHT * scale);
        return new Viewport((panelW - w) / 2, (panelH - h) / 2, scale);
    }

    public int width() { return (int) Math.round(WIDTH * scale); }
    public int height() { return (int) Math.round(HEIGHT * scale); }
}