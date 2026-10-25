package jojoaky.substance.data;

import com.google.gson.JsonParser;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.Reader;
import java.net.URISyntaxException;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Set;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

/** Guards against data files that 1.21 silently ignores. */
class DataLayoutTest {
    /** Folder names renamed in 1.21; files under the old names are never loaded. */
    private static final Set<String> LEGACY_FOLDERS = Set.of(
            "advancements", "recipes", "loot_tables", "predicates", "item_modifiers", "functions", "structures",
            "items", "blocks", "entity_types", "fluids", "game_events"
    );

    @Test
    void noDataFileUsesAPre121FolderName() throws IOException {
        Path data = dataRoot();
        try (Stream<Path> files = Files.walk(data)) {
            List<String> legacy = files
                    .filter(Files::isRegularFile)
                    .map(data::relativize)
                    .filter(DataLayoutTest::usesLegacyFolder)
                    .map(Path::toString)
                    .toList();

            assertEquals(List.of(), legacy);
        }
    }

    @Test
    void everyDataFileIsValidJson() throws IOException {
        try (Stream<Path> files = Files.walk(dataRoot())) {
            files.filter(path -> path.toString().endsWith(".json")).forEach(path ->
                    assertDoesNotThrow(() -> {
                        try (Reader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
                            JsonParser.parseReader(reader);
                        }
                    }, path.toString()));
        }
    }

    private static boolean usesLegacyFolder(Path relative) {
        // <namespace>/<registry folder>/... and <namespace>/tags/<registry folder>/...
        if (relative.getNameCount() < 3) {
            return false;
        }
        String folder = relative.getName(1).toString();
        if (folder.equals("tags")) {
            return LEGACY_FOLDERS.contains(relative.getName(2).toString());
        }
        return LEGACY_FOLDERS.contains(folder);
    }

    private static Path dataRoot() {
        URL marker = DataLayoutTest.class.getResource("/data/substance/mob_equipment/zombies.json");
        assertNotNull(marker, "mod resources are not on the test classpath");
        try {
            return Path.of(marker.toURI()).getParent().getParent().getParent();
        } catch (URISyntaxException e) {
            throw new AssertionError(e);
        }
    }
}
