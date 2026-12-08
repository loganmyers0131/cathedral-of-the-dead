import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.UncheckedIOException;
import java.util.HashMap;
import java.util.Map;

public final class World {
    public record DoorKey(String room, int door) {}

    private final Map<DoorKey, DoorKey> links;

    private World(Map<DoorKey, DoorKey> links) {
        this.links = links;
    }

    public DoorKey partner(String room, int door) {
        return links.get(new DoorKey(room, door));
    }

    public static World load() {
        Map<DoorKey, DoorKey> links = new HashMap<>();
        try (InputStream in = World.class.getResourceAsStream("/world.txt")) {
            if (in == null) return new World(links);
            for (String raw : new BufferedReader(new InputStreamReader(in)).lines().toList()) {
                String line = raw.trim();
                if (line.isEmpty() || line.startsWith("#")) continue;
                parseLink(line, links);
            }
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        return new World(links);
    }

    private static void parseLink(String line, Map<DoorKey, DoorKey> links) {
        String[] ends = line.trim().split("\\s+");
        if (ends.length != 4)
            throw new IllegalArgumentException("Malformed world link: '" + line + "'");
        DoorKey a = parseEnd(ends[0], ends[1], line);
        DoorKey b = parseEnd(ends[2], ends[3], line);
        links.put(a, b);
        links.put(b, a);
    }

    private static DoorKey parseEnd(String roomTok, String doorTok, String line) {
        if (!roomTok.endsWith(":"))
            throw new IllegalArgumentException("Expected 'room:' in link: '" + line + "'");
        String room = roomTok.substring(0, roomTok.length() - 1);
        try {
            return new DoorKey(room, Integer.parseInt(doorTok));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Expected door id in link: '" + line + "'");
        }
    }
}
