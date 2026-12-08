package src;
public class PhysicsBody {
    private Vector2 velocity = Vector2.ZERO;
    private Vector2 acceleration = Vector2.ZERO;
    private double gravityScale = 1.0;
    private double maxFallSpeed = 600;

    private boolean grounded, touchingLeft, touchingRight, touchingCeiling;

    public Vector2 integrate(double dt, double gravity) {
        double vy = velocity.y() + (acceleration.y() + gravity * gravityScale) * dt;
        double vx = velocity.x() + acceleration.x() * dt;
        velocity = new Vector2(vx, Math.min(vy, maxFallSpeed));
        return velocity.scale(dt);
    }

    public void clearContacts() {
        grounded = touchingLeft = touchingRight = touchingCeiling = false;
    }

    public Vector2 getVelocity() { return velocity; }
    public Vector2 getAcceleration() { return acceleration; }
    public double getGravityScale() { return gravityScale; }
    public double getMaxFallSpeed() { return maxFallSpeed; }
    public boolean isGrounded() { return grounded; }
    public boolean isTouchingLeft() { return touchingLeft; }
    public boolean isTouchingRight() { return touchingRight; }
    public boolean isTouchingCeiling() { return touchingCeiling; }

    public void setVelocity(Vector2 velocity) { this.velocity = velocity; }
    public void setAcceleration(Vector2 acceleration) { this.acceleration = acceleration; }
    public void setGravityScale(double gravityScale) { this.gravityScale = gravityScale; }
    public void setMaxFallSpeed(double maxFallSpeed) { this.maxFallSpeed = maxFallSpeed; }
    public void setGrounded(boolean grounded) { this.grounded = grounded; }
    public void setTouchingLeft(boolean touchingLeft) { this.touchingLeft = touchingLeft; }
    public void setTouchingRight(boolean touchingRight) { this.touchingRight = touchingRight; }
    public void setTouchingCeiling(boolean touchingCeiling) { this.touchingCeiling = touchingCeiling; }
}