import java.awt.Color;
import java.awt.Graphics2D;

public final class Hud {
    static final int BAR_WIDTH = 100;
    private static final int BAR_HEIGHT = 8;
    private static final int[] DIVIDERS = {20, 40, 60, 80};

    private static final Color FRAME = new Color(200, 200, 200);
    private static final Color EMPTY = new Color(30, 30, 36);
    private static final Color HEALTH = new Color(60, 200, 80);
    private static final Color BLOOD = new Color(190, 30, 40);

    public void draw(Graphics2D g2, Player player) {
        drawBar(g2, 8, 8, player.getHealth(), player.getMaxHealth(), HEALTH);
        drawBar(g2, 8, 22, player.getBlood(), player.getMaxBlood(), BLOOD);
    }

    private void drawBar(Graphics2D g2, int x, int y, int value, int max, Color fill) {
        g2.setColor(FRAME);
        g2.fillRect(x - 1, y - 1, BAR_WIDTH + 2, BAR_HEIGHT + 2);
        g2.setColor(EMPTY);
        g2.fillRect(x, y, BAR_WIDTH, BAR_HEIGHT);
        g2.setColor(fill);
        g2.fillRect(x, y, fillPixels(value, max), BAR_HEIGHT);
        g2.setColor(FRAME);
        for (int percent : DIVIDERS) g2.fillRect(x + percent, y, 1, BAR_HEIGHT);
    }

    static int fillPixels(int value, int max) {
        if (max <= 0) return 0;
        int pixels = (int) Math.round(value * (double) BAR_WIDTH / max);
        return Math.max(0, Math.min(BAR_WIDTH, pixels));
    }
}
