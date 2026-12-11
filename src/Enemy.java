public abstract class Enemy extends GameObject {
    private final int maxHealth;
    private final int contactDamage;
    private int health;

    public Enemy(Vector2 position, int maxHealth, int contactDamage) {
        super(position, Layer.ENEMY);
        this.maxHealth = maxHealth;
        this.health = maxHealth;
        this.contactDamage = contactDamage;
    }

    public void damage(int amount) {
        health = Math.max(0, health - amount);
    }

    public boolean isDead() {
        return health <= 0;
    }

    public int getHealth() { return health; }
    public int getMaxHealth() { return maxHealth; }
    public int getContactDamage() { return contactDamage; }

    public abstract void update(Vector2 playerCenter, double dt);
}
