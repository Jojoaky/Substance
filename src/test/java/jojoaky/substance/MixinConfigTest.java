package jojoaky.substance;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.URISyntaxException;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Set;
import java.util.TreeSet;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

/** A mixin class that is missing from the config silently does nothing, so keep the two in sync. */
class MixinConfigTest {
    private static final String PACKAGE_PATH = "jojoaky/substance/mixin";

    @Test
    void everyMixinClassIsRegisteredExactlyOnce() throws IOException {
        JsonObject config = loadConfig();
        assertEquals("jojoaky.substance.mixin", config.get("package").getAsString());

        Set<String> registered = new TreeSet<>();
        for (String side : new String[]{"mixins", "client", "server"}) {
            if (config.has(side)) {
                for (JsonElement mixin : config.getAsJsonArray(side)) {
                    String name = mixin.getAsString();
                    assertEquals(true, registered.add(name), name + " is listed twice");
                }
            }
        }

        assertEquals(mixinClasses(), registered);
    }

    private static Set<String> mixinClasses() throws IOException {
        URL marker = MixinConfigTest.class.getClassLoader().getResource(PACKAGE_PATH + "/PlayerMixin.class");
        assertNotNull(marker, "compiled mixin classes are not on the test classpath");
        try (Stream<Path> files = Files.list(Path.of(marker.toURI()).getParent())) {
            return files.map(path -> path.getFileName().toString())
                    .filter(name -> name.endsWith(".class") && !name.contains("$"))
                    .map(name -> name.substring(0, name.length() - ".class".length()))
                    .collect(Collectors.toCollection(TreeSet::new));
        } catch (URISyntaxException e) {
            throw new AssertionError(e);
        }
    }

    private static JsonObject loadConfig() throws IOException {
        try (InputStream stream = MixinConfigTest.class.getResourceAsStream("/substance.mixins.json")) {
            assertNotNull(stream);
            return JsonParser.parseReader(new InputStreamReader(stream, StandardCharsets.UTF_8)).getAsJsonObject();
        }
    }
}
