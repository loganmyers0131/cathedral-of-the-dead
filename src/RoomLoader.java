package src;
import java.awt.Color;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.UncheckedIOException;
import java.util.List;

public final class RoomLoader {
    public static final int TILE = 16;
    private static final Color TILE_COLOR = new Color(60, 60, 80);
    private RoomLoader() {}

    public static RoomData parse(String id, List<String> lines) {
        int width = lines.get(0).length();
        char[][] tiles = new char[lines.size()][];
        Vector2 spawn = null;
        for (int row = 0; row < lines.size(); row++) {
            String line = lines.get(row);
            if (line.length() != width)
                throw new IllegalArgumentException(id + ": row " + row + " has width " + line.length() + ", expected " + width);
            tiles[row] = line.toCharArray();
            int col = line.indexOf('P');
            if (col >= 0) {
                if (spawn != null) throw new IllegalArgumentException(id + ": more than one spawn");
                spawn = new Vector2(col * TILE, (row + 1) * TILE - 32); // 32 is player height
            }
        }
        if (spawn == null) throw new IllegalArgumentException(id + ": no spawn 'P'");
        return new RoomData(id, tiles, spawn);
    }

    public static RoomData RoomData(String id) {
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
                if (room.tiles()[row][col] != '#') { col++; continue; }
                int start = col;
                while (col < room.tiles()[row].length && room.tiles()[row][col] == '#') col++;
                int w = (col - start) * TILE;
                GameObject tile = new GameObject(new Vector2(start * TILE, row * TILE), Layer.TILE);
                tile.setSprite(new Sprite(TILE_COLOR, w, TILE));
                tile.setCollider(new BoxCollider(0, 0, w, TILE));
                tile.setSolid(true);
            }
        }
    }
}