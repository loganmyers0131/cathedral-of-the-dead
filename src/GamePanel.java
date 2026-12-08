package src;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

import javax.swing.JPanel;

public class GamePanel extends JPanel {
    private final Renderer renderer = new Renderer();

    public GamePanel() {
        setPreferredSize(new Dimension(Viewport.WIDTH, Viewport.HEIGHT));
        setBackground(Color.BLACK);
        setFocusable(true);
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
            renderer.render(g2, GameObject.sortByZ());
        } finally {
            g2.dispose();
        }
    }
}