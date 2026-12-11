import java.awt.Color;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.UncheckedIOException;
import java.util.ArrayList;
import java.util.List;

public final class RoomLoader {
    public static final int TILE = 16;
    private static final Color TILE_COLOR = new Color(60, 60, 80);
    private RoomLoader() {}

    public static RoomData parse(String id, List<String> lines) {
        if (lines.isEmpty()) throw new IllegalArgumentException(id + ": room is empty");
        int width = lines.get(0).length();
        int height = lines.size();
        char[][] tiles = new char[height][];
        Vector2 spawn = null;
        List<RoomData.DoorSpec> doors = new ArrayList<>();
        List<RoomData.EnemySpec> enemies = new ArrayList<>();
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
                }
            }
        }
        if (spawn == null) throw new IllegalArgumentException(id + ": no spawn 'P'");
        return new RoomData(id, tiles, spawn, doors, enemies);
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
            return parse(id, new BufferedReader(new InputStreamReader(in)).lines().toList());
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    public static void build(RoomData room) {
        for (int row = 0; row < room.tiles().length; row++) {
            int col = 0;
            while (col < room.tiles()[row].length) {
                if (!isSolid(room.tiles()[row][col])) { col++; continue; }
                int start = col;
                while (col < room.tiles()[row].length && isSolid(room.tiles()[row][col])) col++;
                int w = (col - start) * TILE;
                GameObject tile = new GameObject(new Vector2(start * TILE, row * TILE), Layer.TILE);
                tile.setSprite(new Sprite(TILE_COLOR, w, TILE));
                tile.setCollider(new BoxCollider(0, 0, w, TILE));
                tile.setSolid(true);
            }
        }
        for (RoomData.DoorSpec spec : room.doors()) {
            new Door(spec.position(), spec.id(), spec.edge());
        }
        for (RoomData.EnemySpec spec : room.enemies()) {
            if (spec.type() == 'Z') new Zombie(spec.position());
            else if (spec.type() == 'B') new Bat(spec.position());
        }
    }

    private static boolean isSolid(char c) { return c == '#'; }
}
