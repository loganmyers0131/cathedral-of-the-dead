import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

import javax.swing.JPanel;

public class GamePanel extends JPanel {
    private final Renderer renderer = new Renderer();
    private final Camera camera = new Camera();
    private float fadeAlpha = 0f;

    public GamePanel() {
        setPreferredSize(new Dimension(Viewport.WIDTH, Viewport.HEIGHT));
        setBackground(Color.BLACK);
        setFocusable(true);
    }

    public Camera getCamera() { return camera; }

    public void setFadeAlpha(float alpha) {
        this.fadeAlpha = Math.max(0f, Math.min(1f, alpha));
    }

    public float getFadeAlpha() { return fadeAlpha; }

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
            if (fadeAlpha > 0f) {
                g2.setColor(new Color(0f, 0f, 0f, fadeAlpha));
                g2.fillRect(0, 0, Viewport.WIDTH, Viewport.HEIGHT);
            }
        } finally {
            g2.dispose();
        }
    }
}