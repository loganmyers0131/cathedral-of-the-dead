import java.util.List;

public record RoomData(String id, char[][] tiles, Vector2 spawn, List<DoorSpec> doors, List<EnemySpec> enemies) {
    public record DoorSpec(int id, Vector2 position, DoorEdge edge) {}
    public record EnemySpec(char type, Vector2 position) {}

    public int pixelWidth() { return tiles[0].length * RoomLoader.TILE; }
    public int pixelHeight() { return tiles.length * RoomLoader.TILE; }
}
