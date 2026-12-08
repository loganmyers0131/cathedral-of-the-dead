package src;
/**
 * A record class which supports vector objects and arithmetic.
 * Vector2 A vector record which stores an x and a y component
 * @param x The x component of the vector
 * @param y The y component of the vector
 */
public record Vector2(double x, double y) {
    // Constants
    public static final Vector2 ZERO = new Vector2(0, 0);

    // Instance Methods
    public Vector2 add(Vector2 other) {
        return new Vector2(this.x + other.x, this.y + other.y);
    }

    public Vector2 sub(Vector2 other) {
        return new Vector2(this.x - other.x, this.y - other.y);
    }

    public Vector2 scale(double scalar) {
        return new Vector2(this.x * scalar, this.y * scalar);
    }

    public double dot(Vector2 other) {
        return this.x * other.x + this.y * other.y;
    }

    public double magnitude() {
        return Math.hypot(this.x, this.y);
    }

    public Vector2 normalize() {
        double magnitude = magnitude();
        return (magnitude == 0) ? ZERO : new Vector2(this.x / magnitude, this.y / magnitude);
    }

    // Static Methods
    public static Vector2 add(Vector2 u, Vector2 v) {
        return new Vector2(u.x + v.x, u.y + v.y);
    }

    public static Vector2 sub(Vector2 u, Vector2 v) {
        return new Vector2(u.x - v.x, u.y - v.y);
    }

    public static double dot(Vector2 u, Vector2 v) {
        return u.x * v.x + u.y * v.y;
    }

    public static double distance(Vector2 u, Vector2 v) {
        return Math.hypot(v.x - u.x, v.y - u.y);
    }

    public static Vector2 normalize(Vector2 vector) {
        return vector.normalize();
    }
}
