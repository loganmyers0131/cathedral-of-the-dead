import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.image.BufferedImage;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.UncheckedIOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class RoomLoader {
    public static final int TILE = 16;
    private static final int PLATFORM_HEIGHT = 4;
    private static final Color PLATFORM_COLOR = new Color(130, 90, 50);
    private static final String WALL_PATH = "/sprites/WallTile.png";
    private static final String FLOOR_PATH = "/sprites/FloorTile.png";
    private static final String DOOR_PATH = "/sprites/DoorFacingRight.png";

    private RoomLoader() {}

    public static RoomData parse(String id, List<String> lines) {
        if (lines.isEmpty()) throw new IllegalArgumentException(id + ": room is empty");
        int width = lines.get(0).length();
        int height = lines.size();
        char[][] tiles = new char[height][];
        Vector2 spawn = null;
        List<RoomData.DoorSpec> doors = new ArrayList<>();
        List<RoomData.EnemySpec> enemies = new ArrayList<>();
        List<RoomData.ItemSpec> items = new ArrayList<>();
        List<Vector2> saveStones = new ArrayList<>();
        for (int row = 0; row < height; row++) {
            String line = lines.get(row);
            if (line.length() != width)
                throw new IllegalArgumentException(id + ": row " + row + " has width " + line.length() + ", expected " + width);
            tiles[row] = line.toCharArray();
            for (int col = 0; col < line.length(); col++) {
                char c = line.charAt(col);
                if (c == 'P') {
                    if (spawn != null) throw new IllegalArgumentException(id + ": more than one spawn");
                    spawn = new Vector2(col * TILE, (row + 1) * TILE - 32);
                } else if (c >= '1' && c <= '9') {
                    doors.add(new RoomData.DoorSpec(c - '0',
                        new Vector2(col * TILE, row * TILE), edgeOf(col, width)));
                } else if (c == 'Z') {
                    enemies.add(new RoomData.EnemySpec('Z',
                        new Vector2(col * TILE, (row + 1) * TILE - 32)));
                } else if (c == 'B') {
                    enemies.add(new RoomData.EnemySpec('B',
                        new Vector2(col * TILE, row * TILE)));
                } else if (c == 'H') {
                    enemies.add(new RoomData.EnemySpec('H',
                        new Vector2(col * TILE, (row + 1) * TILE - 64)));
                } else if (c == 'L') {
                    items.add(new RoomData.ItemSpec(Item.LEATHER_ARMOR,
                        new Vector2(col * TILE, row * TILE)));
                } else if (c == 'C') {
                    items.add(new RoomData.ItemSpec(Item.CHAINMAIL_ARMOR,
                        new Vector2(col * TILE, row * TILE)));
                } else if (c == 'F') {
                    items.add(new RoomData.ItemSpec(Item.BLOOD_FLASK,
                        new Vector2(col * TILE, row * TILE)));
                } else if (c == 'S') {
                    saveStones.add(new Vector2(col * TILE, (row + 1) * TILE - 32));
                }
            }
        }
        if (spawn == null) throw new IllegalArgumentException(id + ": no spawn 'P'");
        return new RoomData(id, tiles, spawn, doors, enemies, items, saveStones);
    }

    public static DoorEdge edgeOf(int col, int width) {
        if (col == 0) return DoorEdge.LEFT;
        if (col == width - 1) return DoorEdge.RIGHT;
        return DoorEdge.NONE;
    }

    public static RoomData load(String id) {
        String path = "/rooms/" + id + ".txt";
        try (InputStream in = RoomLoader.class.getResourceAsStream(path)) {
            if (in == null) throw new IllegalArgumentException("Missing room: " + path);
            return parse(id, new BufferedReader(new InputStreamReader(in)).lines()
                .filter(line -> !line.isEmpty())
                .toList());
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    public static void build(RoomData room) {
        build(room, null);
    }

    public static void build(RoomData room, Inventory inventory) {
        Image wallImage = Sprite.load(WALL_PATH).getImage();
        Image floorImage = Sprite.load(FLOOR_PATH).getImage();
        char[][] tiles = room.tiles();
        for (int row = 0; row < tiles.length; row++) {
            int col = 0;
            while (col < tiles[row].length) {
                if (isWall(tiles[row][col])) {
                    int start = col;
                    while (col < tiles[row].length && isWall(tiles[row][col])) col++;
                    int w = (col - start) * TILE;
                    GameObject tile = new GameObject(new Vector2(start * TILE, row * TILE), Layer.TILE);
                    tile.setSprite(runSprite(tiles, row, start, col, wallImage, floorImage));
                    tile.setCollider(new BoxCollider(0, 0, w, TILE));
                    tile.setSolid(true);
                } else if (isPlatform(tiles[row][col])) {
                    int start = col;
                    while (col < tiles[row].length && isPlatform(tiles[row][col])) col++;
                    int w = (col - start) * TILE;
                    GameObject platform = new GameObject(new Vector2(start * TILE, row * TILE), Layer.TILE);
                    platform.setSprite(new Sprite(PLATFORM_COLOR, w, PLATFORM_HEIGHT));
                    platform.setCollider(new BoxCollider(0, 0, w, PLATFORM_HEIGHT));
                    platform.setSolid(false);
                    platform.setOneWay(true);
                } else {
                    col++;
                }
            }
        }

        Map<Integer, RoomData.DoorSpec> topTiles = new HashMap<>();
        for (RoomData.DoorSpec spec : room.doors()) {
            new Door(spec.position(), spec.id(), spec.edge());
            topTiles.merge(spec.id(), spec,
                (a, b) -> a.position().y() <= b.position().y() ? a : b);
        }
        buildDoorArt(topTiles.values());

        for (RoomData.EnemySpec spec : room.enemies()) {
            if (spec.type() == 'Z') new Zombie(spec.position());
            else if (spec.type() == 'B') new Bat(spec.position());
            else if (spec.type() == 'H') new Boss(spec.position());
        }

        for (RoomData.ItemSpec spec : room.items()) {
            if (inventory == null || !inventory.has(spec.item())) {
                Pickup.item(spec.position(), spec.item());
            }
        }

        for (Vector2 pos : room.saveStones()) {
            new SaveStone(pos);
        }
    }

    private static void buildDoorArt(Iterable<RoomData.DoorSpec> topTiles) {
        Sprite art = Sprite.load(DOOR_PATH);
        Sprite mirrored = art.flipped();
        int artWidth = art.getImage().getWidth(null);
        for (RoomData.DoorSpec spec : topTiles) {
            boolean onRight = spec.edge() == DoorEdge.RIGHT;
            double x = onRight ? spec.position().x() + TILE - artWidth : spec.position().x();
            GameObject door = new GameObject(new Vector2(x, spec.position().y()), Layer.DOOR);
            door.setSprite(onRight ? mirrored : art);
        }
    }

    private static Sprite runSprite(char[][] tiles, int row, int start, int end, Image wall, Image floor) {
        BufferedImage out = new BufferedImage((end - start) * TILE, TILE, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = out.createGraphics();
        for (int col = start; col < end; col++) {
            boolean exposedTop = row > 0 && !isWall(tiles[row - 1][col]);
            g.drawImage(exposedTop ? floor : wall, (col - start) * TILE, 0, TILE, TILE, null);
        }
        g.dispose();
        return new Sprite(out);
    }

    private static boolean isWall(char c) { return c == '#'; }

    private static boolean isPlatform(char c) { return c == '-'; }
}
