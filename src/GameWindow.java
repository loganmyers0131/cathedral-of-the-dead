package src;
import javax.swing.JFrame;

public final class GameWindow {
    private GameWindow() {}

    public static JFrame show(String title, GamePanel panel) {
        JFrame frame = new JFrame(title);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setContentPane(panel);
        frame.setSize(960, 720);
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
        panel.requestFocusInWindow();
        return frame;
    }
}
