package src;
import java.util.Objects;

public record BoxCollider(Vector2 position, Vector2 size) {
    public BoxCollider {
        Objects.requireNonNull(position, "Position must not be null");
        Objects.requireNonNull(size, "Size must not be null");
        if (size.x() < 0 || size.y() < 0) {
            throw new IllegalArgumentException("Size must be non-negative");
        }
    }

    public BoxCollider(double x, double y, double width, double height) {
        this(new Vector2(x, y), new Vector2(width, height));
    }

    public double left() { return position.x(); }
    public double right() { return position.x() + size.x(); }
    public double top() { return position.y(); }
    public double bottom() { return position.y() + size.y(); }

    public Vector2 center() {
        return new Vector2(
            position.x() + size.x() / 2.0,
            position.y() + size.y() / 2.0
        );
    }

    public boolean intersects(BoxCollider other) {
        return this.left() < other.right() &&
            this.right() > other.left() &&
            this.top() < other.bottom() &&
            this.bottom() > other.top(); 
    }

    // Move the boxCollider to a new position while maintaining size
    public BoxCollider withPosition(Vector2 position) {
        return new BoxCollider(position, this.size);
    }
}
