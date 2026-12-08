package src;
import java.util.ArrayList;
import java.util.List;

public class Physics {
    public static final double GRAVITY = 1000;
    private static final double MAX_DT = 1.0 / 30;

    private Physics() {}

    public static void step(double dt) {
        dt = Math.min(dt, MAX_DT);
        List<GameObject> all = GameObject.all();
        List<BoxCollider> solids = new ArrayList<>();
        for (GameObject o : all) {
            if (o.hasCollider() && !o.hasPhysicsBody()) {
                solids.add(o.getWorldCollider());
            }
        }

        for (GameObject o : all) {
            if (o.hasPhysicsBody() && o.hasCollider()) {
                movePhysicsBody(o, solids, dt);
            }
        }
    }

    private static void movePhysicsBody(GameObject obj, List<BoxCollider> solids, double dt) {
        PhysicsBody physicsBody = obj.getPhysicsBody();
        physicsBody.clearContacts();
        Vector2 d = physicsBody.integrate(dt, GRAVITY);

        // X axis
        if (d.x() != 0) {
            obj.setPosition(obj.getPosition().x() + d.x(), obj.getPosition().y());
            BoxCollider box = obj.getWorldCollider();
            for (BoxCollider s : solids) {
                if (!box.intersects(s)) continue;
                double fix = d.x() > 0 ? s.left() - box.right() : s.right() - box.left();
                obj.setPosition(obj.getPosition().x() + fix, obj.getPosition().y());
                physicsBody.setVelocity(new Vector2(0, physicsBody.getVelocity().y()));
                if (d.x() > 0) physicsBody.setTouchingRight(true);
                else physicsBody.setTouchingLeft(true);
                box = obj.getWorldCollider();
            }
        }

        //Y axis
        if (d.y() != 0) {
            obj.setPosition(obj.getPosition().x(), obj.getPosition().y() + d.y());
            BoxCollider box = obj.getWorldCollider();
            for (BoxCollider s : solids) {
                if (!box.intersects(s)) continue;
                double fix = d.y() > 0 ? s.top() - box.bottom() : s.bottom() - box.top();
                obj.setPosition(obj.getPosition().x(), obj.getPosition().y() + fix);
                physicsBody.setVelocity(new Vector2(physicsBody.getVelocity().x(), 0));
                if (d.y() > 0) physicsBody.setGrounded(true);
                else physicsBody.setTouchingCeiling(true);
                box = obj.getWorldCollider();
            }
        }
        
    }
}
