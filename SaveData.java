import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.EnumSet;
import java.util.List;
import java.util.stream.Collectors;

public record SaveData(String roomId, Vector2 position, int health, int blood, EnumSet<Item> items) {
    public SaveData {
        if (roomId == null || roomId.isBlank()) {
            throw new IllegalArgumentException("Room ID must not be blank");
        }
        items = items == null || items.isEmpty() ? EnumSet.noneOf(Item.class) : EnumSet.copyOf(items);
    }

    public String serialize() {
        String itemList = items.stream()
            .map(Item::name)
            .collect(Collectors.joining(","));
        return String.join("\n",
            "room=" + roomId,
            "x=" + position.x(),
            "y=" + position.y(),
            "health=" + health,
            "blood=" + blood,
            "items=" + itemList
        );
    }

    public static SaveData parse(List<String> lines) {
        String room = null;
        Double x = null;
        Double y = null;
        Integer health = null;
        Integer blood = null;
        EnumSet<Item> items = EnumSet.noneOf(Item.class);

        for (String raw : lines) {
            String line = raw.trim();
            if (line.isEmpty() || line.startsWith("#")) continue;
            int eq = line.indexOf('=');
            if (eq < 0) throw new IllegalArgumentException("Malformed save line: " + line);
            String key = line.substring(0, eq).trim();
            String val = line.substring(eq + 1).trim();
            switch (key) {
                case "room" -> room = val;
                case "x" -> x = Double.parseDouble(val);
                case "y" -> y = Double.parseDouble(val);
                case "health" -> health = Integer.parseInt(val);
                case "blood" -> blood = Integer.parseInt(val);
                case "items" -> {
                    if (!val.isEmpty()) {
                        for (String token : val.split(",")) {
                            items.add(Item.valueOf(token.trim()));
                        }
                    }
                }
                default -> throw new IllegalArgumentException("Unknown save key: " + key);
            }
        }

        if (room == null || x == null || y == null || health == null || blood == null) {
            throw new IllegalArgumentException("Incomplete save file");
        }
        return new SaveData(room, new Vector2(x, y), health, blood, items);
    }

    public void writeTo(Path path) throws IOException {
        Files.writeString(path, serialize());
    }

    public static SaveData readFrom(Path path) throws IOException {
        return parse(Files.readAllLines(path));
    }
}
