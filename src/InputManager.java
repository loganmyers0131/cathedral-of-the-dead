import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.util.HashSet;
import java.util.Set;

public final class InputManager extends KeyAdapter {
    private final Set<Integer> down = new HashSet<>();
    private final Set<Integer> pressed = new HashSet<>();
    private boolean locked;

    @Override
    public void keyPressed(KeyEvent e) {
        if (locked) return;
        if (down.add(e.getKeyCode())) pressed.add(e.getKeyCode());
    }

    @Override
    public void keyReleased(KeyEvent e) {
        down.remove(e.getKeyCode());
    }

    public void setLocked(boolean locked) {
        this.locked = locked;
        if (locked) {
            down.clear();
            pressed.clear();
        }
    }

    public boolean isLocked() { return locked; }

    public boolean isDown(int key) {
        return down.contains(key);
    }

    public boolean wasPressed(int key) {
        return pressed.contains(key);
    }
    
    public void endFrame() {
        pressed.clear();
    }
}
