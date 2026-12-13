import java.util.ArrayList;
import java.util.List;

public final class Crossbow {
    private static final double COOLDOWN = 0.6;
    private final List<Bolt> bolts = new ArrayList<>();
    private double cooldown;

    public void update(double dt) {
        cooldown = Math.max(0, cooldown - dt);
        bolts.removeIf(bolt -> !bolt.update());
    }

    public boolean fire(Vector2 origin, Vector2 direction) {
        if (cooldown > 0) return false;
        bolts.add(new Bolt(origin, direction));
        cooldown = COOLDOWN;
        return true;
    }

    public int activeBolts() { return bolts.size(); }

    public List<Bolt> getBolts() { return List.copyOf(bolts); }

    public void clear() {
        for (Bolt bolt : bolts) bolt.destroy();
        bolts.clear();
        cooldown = 0;
    }
}