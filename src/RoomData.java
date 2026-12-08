import java.util.List;

public record RoomData(String id, char[][] tiles, Vector2 spawn, List<DoorSpec> doors) {
    public record DoorSpec(int id, Vector2 position, DoorEdge edge) {}

    public int pixelWidth() { return tiles[0].length * RoomLoader.TILE; }
    public int pixelHeight() { return tiles.length * RoomLoader.TILE; }
}
