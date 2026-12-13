public class Boss extends Zombie {
    private static final int SCALE = 2;
    private static final int MAX_HEALTH = 150;
    private static final int CONTACT_DAMAGE = 30;
    private static final double MOVE_SPEED = 40;
    private static final double AGGRO_RANGE = 400;
    private static final double STUN_DURATION = 0;

    public Boss(Vector2 position) {
        super(position, SCALE, MAX_HEALTH, CONTACT_DAMAGE, MOVE_SPEED, AGGRO_RANGE, STUN_DURATION);
    }
}