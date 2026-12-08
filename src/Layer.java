package src;
public enum Layer {
    BACKGROUND(0), TILE(100), ITEM(200), ENEMY(300), PLAYER(400), PROJECTILE(500), EFFECTS(600), HUD(700);

    private final double z;
    Layer(double z) { this.z = z; }
    public double z() { return this.z; }
}
