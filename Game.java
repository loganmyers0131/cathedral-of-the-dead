import java.awt.Color;
import java.awt.event.KeyEvent;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import javax.swing.Timer;

public final class Game {
    private enum State { TITLE, PLAYING, FADING_OUT, FADING_IN, DYING, GAME_OVER, WON }

    private static final float FADE_SPEED = 2f;
    private static final double DEATH_DELAY = 0.0;
    private static final double STATUS_DURATION = 2.0;

    private static final String WIN_ROOM = "win";
    private static final Color WIN_COLOR = new Color(240, 200, 60);
    private static final Path SAVE_PATH = Path.of("save.txt");

    private final GamePanel panel = new GamePanel();
    private final Timer timer = new Timer(16, e -> tick());
    private final InputManager input = new InputManager();
    private Player player;
    private World world;
    private long lastTime;
    private RoomData currentRoom;

    private State state = State.TITLE;
    private String targetRoomId;
    private int targetDoorId = -1;
    private double deathTimer;
    private double statusTimer;

    public void start() {
        panel.addKeyListener(input);
        panel.setNewGameAction(this::startNewGame);
        panel.setContinueAction(this::continueGame);
        panel.setRestartAction(this::restart);
        panel.setQuitAction(() -> System.exit(0));
        input.setLocked(true);
        panel.setMainMenuVisible(true, hasSaveFile());
        GameWindow.show("Cathedral of the Dead", panel);
        lastTime = System.nanoTime();
        timer.start();
    }

    private boolean hasSaveFile() {
        return Files.exists(SAVE_PATH);
    }

    private void startNewGame() {
        resetGame();
        enterPlayingState();
    }

    private void continueGame() {
        if (!hasSaveFile()) return;
        if (loadSavedGame()) {
            enterPlayingState();
        } else {
            startNewGame();
        }
    }

    private void enterPlayingState() {
        panel.setMainMenuVisible(false, hasSaveFile());
        panel.setFadeAlpha(0f);
        panel.setGameOverVisible(false);
        input.setLocked(false);
        state = State.PLAYING;
        panel.requestFocusInWindow();
    }

    private void resetGame() {
        player = new Player(Animation.load("/sprites/PlayerWalk.png", 16, new int[] { 0, 1, 2, 1}, 0.12));
        player.getInventory().add(Item.CROSSBOW);
        world = World.load();
        panel.setPlayer(player);
        loadRoom("room-1", -1);
    }

    private boolean loadSavedGame() {
        try {
            SaveData data = SaveData.readFrom(SAVE_PATH);
            player = new Player(Animation.load("/sprites/PlayerWalk.png", 16, new int[] { 0, 1, 2, 1}, 0.12));
            player.getInventory().clear();
            for (Item item : data.items()) {
                player.getInventory().add(item);
            }
            player.setHealth(data.health());
            player.setBlood(data.blood());
            world = World.load();
            panel.setPlayer(player);
            loadRoomAt(data.roomId(), data.position());
            return true;
        } catch (IOException | IllegalArgumentException e) {
            return false;
        }
    }

    private void saveGame() {
        player.restoreHealth();
        SaveData data = new SaveData(
            currentRoom.id(),
            player.getGameObject().getPosition(),
            player.getHealth(),
            player.getBlood(),
            player.getInventory().getItems()
        );
        try {
            data.writeTo(SAVE_PATH);
            statusTimer = STATUS_DURATION;
            panel.setStatusMessage("GAME SAVED");
        } catch (IOException e) {
            statusTimer = STATUS_DURATION;
            panel.setStatusMessage("SAVE FAILED");
        }
    }

    private void restart() {
        if (hasSaveFile() && loadSavedGame()) {
            enterPlayingState();
        } else {
            startNewGame();
        }
    }

    private void tick() {
        long now = System.nanoTime();
        double dt = (now - lastTime) / 1e9;
        lastTime = now;

        if (statusTimer > 0) {
            statusTimer = Math.max(0, statusTimer - dt);
            if (statusTimer == 0) panel.setStatusMessage("");
        }

        switch (state) {
            case TITLE -> {
            }
            case PLAYING -> {
                player.update(input, dt);
                for (GameObject obj : GameObject.all()) {
                    if (obj instanceof Enemy enemy) enemy.update(player, dt);
                }
                Physics.step(dt);
                checkBoltCollisions();
                checkFlaskCollisions();
                checkPickups();
                checkSaveStones();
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
                    if (WIN_ROOM.equals(targetRoomId)) {
                        panel.showEndScreen("YOU WIN", WIN_COLOR);
                        state = State.WON;
                    } else {
                        loadRoom(targetRoomId, targetDoorId);
                        state = State.FADING_IN;
                    }
                }
            }
            case WON -> {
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

        if (player != null && currentRoom != null) {
            panel.getCamera().update(player.getCenter(), currentRoom.pixelWidth(), currentRoom.pixelHeight());
        }
        input.endFrame();
        panel.repaint();
    }

    private void checkSaveStones() {
        if (!input.wasPressed(KeyEvent.VK_E)) return;
        for (GameObject obj : GameObject.all()) {
            if (obj instanceof SaveStone stone && stone.overlaps(player.getGameObject())) {
                saveGame();
                return;
            }
        }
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
                    if (enemy.isDead()) {
                        player.addBlood(25);
                        if (Math.random() < 0.5) {
                            Pickup.health(enemy.getWorldCollider().center());
                        }
                    }
                    bolt.hit();
                    break;
                }
            }
        }
    }

    private void checkFlaskCollisions() {
        List<Flask> flasks = player.getFlasks();
        List<Enemy> enemies = GameObject.all().stream()
            .filter(obj -> obj instanceof Enemy)
            .map(obj -> (Enemy) obj)
            .toList();
        for (Flask flask : flasks) {
            if (flask.isBursting() || !flask.getGameObject().hasCollider()) continue;
            BoxCollider flaskBox = flask.getGameObject().getWorldCollider();
            for (Enemy enemy : enemies) {
                if (enemy.isDead() || !enemy.hasCollider()) continue;
                if (flaskBox.intersects(enemy.getWorldCollider())) {
                    flask.burst();
                    break;
                }
            }
        }
    }

    private void checkPickups() {
        for (GameObject obj : GameObject.all()) {
            if (obj instanceof Pickup pickup && pickup.overlaps(player.getGameObject())) {
                pickup.collect(player);
            }
        }
    }

    private void checkEnemyContact() {
        BoxCollider playerBox = player.getGameObject().getWorldCollider();
        for (GameObject obj : GameObject.all()) {
            if (obj instanceof Enemy enemy && !enemy.isDead() && enemy.hasCollider()
                && playerBox.intersects(enemy.getWorldCollider()))
            if (player.takeHit(enemy.getContactDamage(), enemy.getWorldCollider().center())) break;
        }
    }

    private void loadRoom(String id, int doorId) {
        player.getCrossbow().clear();
        player.clearFlasks();
        GameObject.clearAll();
        RoomData room = RoomLoader.load(id);
        RoomLoader.build(room, player.getInventory());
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

    private void loadRoomAt(String id, Vector2 position) {
        player.getCrossbow().clear();
        player.clearFlasks();
        GameObject.clearAll();
        RoomData room = RoomLoader.load(id);
        RoomLoader.build(room, player.getInventory());
        currentRoom = room;
        player.enterRoom(position);
    }
}
