import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseMotionAdapter;

import javax.swing.JPanel;

public class GamePanel extends JPanel {
    private static final Rectangle RESTART_BUTTON = new Rectangle(100, 120, 120, 28);
    private static final Rectangle QUIT_BUTTON = new Rectangle(100, 158, 120, 28);
    private static final Color TITLE_COLOR = new Color(220, 60, 60);
    private static final Color FRAME_COLOR = new Color(200, 200, 200);
    private static final Color BUTTON_FILL = new Color(30, 30, 36);
    private static final Color BUTTON_HOVER = new Color(220, 60, 60);
    private static final Color BUTTON_TEXT = new Color(240, 240, 240);

    private final Renderer renderer = new Renderer();
    private final Camera camera = new Camera();
    private final Hud hud = new Hud();
    private Player player;
    private float fadeAlpha = 0f;
    private boolean gameOverVisible = false;
    private int hoverIndex = -1;
    private Runnable restartAction = () -> {};
    private Runnable quitAction = () -> {};

    public GamePanel() {
        setPreferredSize(new Dimension(Viewport.WIDTH, Viewport.HEIGHT));
        setBackground(Color.BLACK);
        setFocusable(true);
        addMouseMotionListener(new MouseMotionAdapter() {
            @Override
            public void mouseMoved(MouseEvent e) { updateHover(e); }
        });
        addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                if (!gameOverVisible) return;
                updateHover(e);
                if (hoverIndex == 0) restartAction.run();
                else if (hoverIndex == 1) quitAction.run();
            }
        });
    }

    public Camera getCamera() { return camera; }

    public void setFadeAlpha(float alpha) {
        this.fadeAlpha = Math.max(0f, Math.min(1f, alpha));
    }

    public void setPlayer(Player player) { this.player = player; }

    public float getFadeAlpha() { return fadeAlpha; }

    public void setGameOverVisible(boolean visible) {
        this.gameOverVisible = visible;
        if (!visible) hoverIndex = -1;
    }

    public void setRestartAction(Runnable action) { this.restartAction = action; }

    public void setQuitAction(Runnable action) { this.quitAction = action; }

    private void updateHover(MouseEvent e) {
        int next = -1;
        if (gameOverVisible) {
            Viewport vp = Viewport.fit(getWidth(), getHeight());
            double lx = (e.getX() - vp.offsetX()) / vp.scale();
            double ly = (e.getY() - vp.offsetY()) / vp.scale();
            if (RESTART_BUTTON.contains(lx, ly)) next = 0;
            else if (QUIT_BUTTON.contains(lx, ly)) next = 1;
        }
        if (next != hoverIndex) {
            hoverIndex = next;
            setCursor(next >= 0 ? Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)
                                : Cursor.getDefaultCursor());
            repaint();
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        try {
            Viewport vp = Viewport.fit(getWidth(), getHeight());
            g2.clipRect(vp.offsetX(), vp.offsetY(), vp.width(), vp.height());
            g2.translate(vp.offsetX(), vp.offsetY());
            g2.scale(vp.scale(), vp.scale());
            g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
                                RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
            Graphics2D world = (Graphics2D) g2.create();
            try {
                renderer.render(world, GameObject.sortByZ(), camera.getPosition());
            } finally {
                world.dispose();
            }
            if (player != null) hud.draw(g2, player);
            if (fadeAlpha > 0f) {
                g2.setColor(new Color(0f, 0f, 0f, fadeAlpha));
                g2.fillRect(0, 0, Viewport.WIDTH, Viewport.HEIGHT);
            }
            if (gameOverVisible) drawGameOver(g2);
        } finally {
            g2.dispose();
        }
    }

    private void drawGameOver(Graphics2D g2) {
        g2.setColor(Color.BLACK);
        g2.fillRect(0, 0, Viewport.WIDTH, Viewport.HEIGHT);

        g2.setFont(new Font("Monospaced", Font.BOLD, 28));
        FontMetrics fm = g2.getFontMetrics();
        String title = "GAME OVER";
        int tx = (Viewport.WIDTH - fm.stringWidth(title)) / 2;
        g2.setColor(TITLE_COLOR);
        g2.drawString(title, tx, 80);

        drawButton(g2, RESTART_BUTTON, "RESTART", hoverIndex == 0);
        drawButton(g2, QUIT_BUTTON, "QUIT", hoverIndex == 1);
    }

    private void drawButton(Graphics2D g2, Rectangle bounds, String label, boolean selected) {
        g2.setColor(selected ? BUTTON_HOVER : BUTTON_FILL);
        g2.fillRect(bounds.x, bounds.y, bounds.width, bounds.height);
        g2.setColor(FRAME_COLOR);
        g2.drawRect(bounds.x, bounds.y, bounds.width, bounds.height);
        g2.setFont(new Font("Monospaced", Font.BOLD, 16));
        FontMetrics fm = g2.getFontMetrics();
        int tx = bounds.x + (bounds.width - fm.stringWidth(label)) / 2;
        int ty = bounds.y + (bounds.height + fm.getAscent() - fm.getDescent()) / 2;
        g2.setColor(BUTTON_TEXT);
        g2.drawString(label, tx, ty);
    }
}
