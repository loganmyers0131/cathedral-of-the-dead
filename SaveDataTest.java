import static org.junit.jupiter.api.Assertions.*;

import java.io.IOException;
import java.nio.file.Path;
import java.util.EnumSet;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

public class SaveDataTest {
    @Test
    void roundTripWriteAndRead(@TempDir Path tempDir) throws IOException {
        Path file = tempDir.resolve("save.txt");
        SaveData original = new SaveData(
            "room-4",
            new Vector2(176, 192),
            100,
            50,
            EnumSet.of(Item.CROSSBOW, Item.LEATHER_ARMOR)
        );

        original.writeTo(file);
        SaveData loaded = SaveData.readFrom(file);

        assertEquals(original.roomId(), loaded.roomId());
        assertEquals(original.position(), loaded.position());
        assertEquals(original.health(), loaded.health());
        assertEquals(original.blood(), loaded.blood());
        assertEquals(original.items(), loaded.items());
    }

    @Test
    void roundTripWithEmptyInventory(@TempDir Path tempDir) throws IOException {
        Path file = tempDir.resolve("empty.txt");
        SaveData original = new SaveData("room-1", new Vector2(32, 64), 80, 0, EnumSet.noneOf(Item.class));

        original.writeTo(file);
        SaveData loaded = SaveData.readFrom(file);

        assertTrue(loaded.items().isEmpty());
        assertEquals(80, loaded.health());
    }

    @Test
    void throwsOnIncompleteSave() {
        assertThrows(IllegalArgumentException.class, () ->
            SaveData.parse(List.of("room=room-1", "x=10"))
        );
    }
}
