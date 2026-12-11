public abstract class Enemy extends GameObject {
    private final int maxHealth;
    private int health;

    public Enemy(Vector2 position, int maxHealth) {
        super(position, Layer.ENEMY);
        this.maxHealth = maxHealth;
        this.health = maxHealth;
    }

    public void damage(int amount) {
        health = Math.max(0, health - amount);
    }

    public boolean isDead() {
        return health <= 0;
    }

    public int getHealth() { return health; }
    public int getMaxHealth() { return maxHealth; }

    public abstract void update(Vector2 playerCenter, double dt);
}
