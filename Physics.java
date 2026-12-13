import java.util.ArrayList;
import java.util.List;

public class Physics {
    public static final double GRAVITY = 1000;
    private static final double MAX_DT = 1.0 / 30;
    private static final double EPS = 1e-6;

    private Physics() {}

    public static void step(double dt) {
        dt = Math.min(dt, MAX_DT);
        List<GameObject> all = GameObject.all();
        List<BoxCollider> solids = new ArrayList<>();
        List<BoxCollider> oneWays = new ArrayList<>();
        for (GameObject o : all) {
            if (!o.hasCollider()) continue;
            if (o.isSolid()) solids.add(o.getWorldCollider());
            else if (o.isOneWay()) oneWays.add(o.getWorldCollider());
        }

        for (GameObject o : all) {
            if (o.hasPhysicsBody()) {
                movePhysicsBody(o, solids, oneWays, dt);
            }
        }
    }

    private static void movePhysicsBody(GameObject obj, List<BoxCollider> solids, List<BoxCollider> oneWays, double dt) {
        PhysicsBody physicsBody = obj.getPhysicsBody();
        physicsBody.clearContacts();
        Vector2 d = physicsBody.integrate(dt, GRAVITY);

        if (!obj.hasCollider()) {
            obj.setPosition(obj.getPosition().add(d));
            return;
        }

        // X axis
        if (d.x() != 0) {
            obj.setPosition(obj.getPosition().x() + d.x(), obj.getPosition().y());
            BoxCollider box = obj.getWorldCollider();
            for (BoxCollider s : solids) {
                if (!overlaps(box, s)) continue;
                double fix = d.x() > 0 ? s.left() - box.right() : s.right() - box.left();
                obj.setPosition(obj.getPosition().x() + fix, obj.getPosition().y());
                physicsBody.setVelocity(new Vector2(0, physicsBody.getVelocity().y()));
                if (d.x() > 0) physicsBody.setTouchingRight(true);
                else physicsBody.setTouchingLeft(true);
                box = obj.getWorldCollider();
            }
        }

        // Y axis
        if (d.y() != 0) {
            double prevBottom = obj.getWorldCollider().bottom();
            obj.setPosition(obj.getPosition().x(), obj.getPosition().y() + d.y());
            BoxCollider box = obj.getWorldCollider();
            for (BoxCollider s : solids) {
                if (!overlaps(box, s)) continue;
                double fix = d.y() > 0 ? s.top() - box.bottom() : s.bottom() - box.top();
                obj.setPosition(obj.getPosition().x(), obj.getPosition().y() + fix);
                physicsBody.setVelocity(new Vector2(physicsBody.getVelocity().x(), 0));
                if (d.y() > 0) physicsBody.setGrounded(true);
                else physicsBody.setTouchingCeiling(true);
                box = obj.getWorldCollider();
            }
            if (d.y() > 0) {
                for (BoxCollider p : oneWays) {
                    if (prevBottom <= p.top() + EPS && overlaps(box, p)) {
                        double fix = p.top() - box.bottom();
                        obj.setPosition(obj.getPosition().x(), obj.getPosition().y() + fix);
                        physicsBody.setVelocity(new Vector2(physicsBody.getVelocity().x(), 0));
                        physicsBody.setGrounded(true);
                        box = obj.getWorldCollider();
                    }
                }
            }
        }
    }

    private static boolean overlaps(BoxCollider box, BoxCollider solid) {
        return new BoxCollider(box.left() + EPS, box.top() + EPS,
            box.size().x() - 2 * EPS, box.size().y() - 2 * EPS).intersects(solid);
    }
}
