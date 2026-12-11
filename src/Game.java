import java.util.List;

import javax.swing.Timer;

public final class Game {
    private enum State { PLAYING, FADING_OUT, FADING_IN, DYING, GAME_OVER }

    private static final float FADE_SPEED = 2f;
    private static final double DEATH_DELAY = 0.0;

    private final GamePanel panel = new GamePanel();
    private final Timer timer = new Timer(16, e -> tick());
    private final InputManager input = new InputManager();
    private Player player;
    private World world;
    private long lastTime;
    private RoomData currentRoom;

    private State state = State.PLAYING;
    private String targetRoomId;
    private int targetDoorId = -1;
    private double deathTimer;

    public void start() {
        resetGame();
        panel.addKeyListener(input);
        panel.setRestartAction(this::restart);
        panel.setQuitAction(() -> System.exit(0));
        GameWindow.show("Cathedral of the Dead", panel);
        lastTime = System.nanoTime();
        timer.start();
    }

    private void resetGame() {
        player = new Player(Sprite.load("/sprites/test-player.png"));
        player.getInventory().add(Item.CROSSBOW);
        world = World.load();
        panel.setPlayer(player);
        loadRoom("start", -1);
    }

    private void restart() {
        resetGame();
        panel.setFadeAlpha(0f);
        panel.setGameOverVisible(false);
        input.setLocked(false);
        state = State.PLAYING;
    }

    private void tick() {
        long now = System.nanoTime();
        double dt = (now - lastTime) / 1e9;
        lastTime = now;

        switch (state) {
            case PLAYING -> {
                player.update(input, dt);
                Vector2 playerCenter = player.getCenter();
                for (GameObject obj : GameObject.all()) {
                    if (obj instanceof Enemy enemy) enemy.update(playerCenter, dt);
                }
                Physics.step(dt);
                checkBoltCollisions();
                checkEnemyContact();
                Door entered = checkDoors();
                if (entered != null) beginTransition(entered);
                if (player.isDead()) {
                    deathTimer = DEATH_DELAY;
                    state = State.DYING;
                }
            }
            case DYING -> {
                deathTimer -= dt;
                if (deathTimer <= 0) {
                    input.setLocked(true);
                    panel.setGameOverVisible(true);
                    state = State.GAME_OVER;
                }
            }
            case GAME_OVER -> {
            }
            case FADING_OUT -> {
                panel.setFadeAlpha(panel.getFadeAlpha() + (float) dt * FADE_SPEED);
                if (panel.getFadeAlpha() >= 1f) {
                    panel.setFadeAlpha(1f);
                    loadRoom(targetRoomId, targetDoorId);
                    state = State.FADING_IN;
                }
            }
            case FADING_IN -> {
                panel.setFadeAlpha(panel.getFadeAlpha() - (float) dt * FADE_SPEED);
                if (panel.getFadeAlpha() <= 0f) {
                    panel.setFadeAlpha(0f);
                    input.setLocked(false);
                    state = State.PLAYING;
                }
            }
        }

        panel.getCamera().update(player.getCenter(), currentRoom.pixelWidth(), currentRoom.pixelHeight());
        input.endFrame();
        panel.repaint();
    }

    private Door checkDoors() {
        for (GameObject obj : GameObject.all()) {
            if (obj instanceof Door door && door.overlaps(player.getGameObject())) {
                return door;
            }
        }
        return null;
    }

    private void beginTransition(Door door) {
        World.DoorKey partner = world.partner(currentRoom.id(), door.id());
        if (partner == null) return;
        targetRoomId = partner.room();
        targetDoorId = partner.door();
        input.setLocked(true);
        state = State.FADING_OUT;
    }

    private void checkBoltCollisions() {
        List<Bolt> bolts = player.getCrossbow().getBolts();
        List<Enemy> enemies = GameObject.all().stream()
            .filter(obj -> obj instanceof Enemy)
            .map(obj -> (Enemy) obj)
            .toList();
        for (Bolt bolt : bolts) {
            if (bolt.isSpent() || !bolt.getGameObject().hasCollider()) continue;
            BoxCollider boltBox = bolt.getGameObject().getWorldCollider();
            for (Enemy enemy : enemies) {
                if (enemy.isDead() || !enemy.hasCollider()) continue;
                if (boltBox.intersects(enemy.getWorldCollider())) {
                    enemy.damage(10);
                    bolt.hit();
                    break;
                }
            }
        }
    }

    private void checkEnemyContact() {
        BoxCollider playerBox = player.getGameObject().getWorldCollider();
        for (GameObject obj : GameObject.all()) {
            if (obj instanceof Enemy enemy && !enemy.isDead() && enemy.hasCollider()
                &&playerBox.intersects(enemy.getWorldCollider())) 
            if (player.takeHit(enemy.getContactDamage(), enemy.getWorldCollider().center())) break;
        }
    }

    private void loadRoom(String id, int doorId) {
        player.getCrossbow().clear();
        GameObject.clearAll();
        RoomData room = RoomLoader.load(id);
        RoomLoader.build(room);
        currentRoom = room;

        Door arrival = null;
        if (doorId >= 0) {
            for (GameObject obj : GameObject.all()) {
                if (obj instanceof Door door && door.id() == doorId
                        && (arrival == null || door.getPosition().y() > arrival.getPosition().y())) {
                    arrival = door;
                }
            }
        }
        player.enterRoom(arrival != null ? arrival.arrivalSpawn(player.getSize()) : room.spawn());
    }
}
