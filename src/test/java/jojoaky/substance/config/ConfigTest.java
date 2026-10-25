package jojoaky.substance.config;

import com.electronwill.nightconfig.core.UnmodifiableConfig;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import jojoaky.substance.Config;
import net.neoforged.neoforge.common.ModConfigSpec;
import org.junit.jupiter.api.Test;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.lang.reflect.Method;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ConfigTest {
    @Test
    void serverSpecDefinesEveryGameplayOption() {
        Set<String> options = Arrays.stream(GameplayOptions.class.getDeclaredMethods())
                .map(Method::getName)
                .collect(Collectors.toCollection(TreeSet::new));

        assertEquals(options, new TreeSet<>(leafSpecs(Config.SERVER_SPEC).keySet()));
    }

    @Test
    void gameplayViewStartsWithSpecDefaults() throws ReflectiveOperationException {
        Map<String, ModConfigSpec.ValueSpec> specs = leafSpecs(Config.SERVER_SPEC);
        GameplayOptions gameplay = Config.gameplay();

        for (Method option : GameplayOptions.class.getDeclaredMethods()) {
            Object specDefault = specs.get(option.getName()).getDefault();
            Object value = option.invoke(gameplay);

            assertEquals(((Number) specDefault).doubleValue(), ((Number) value).doubleValue(), 1.0e-6,
                    option.getName());
        }
    }

    @Test
    void defaultsLieWithinTheirRanges() {
        for (ModConfigSpec spec : new ModConfigSpec[]{Config.CLIENT_SPEC, Config.SERVER_SPEC}) {
            leafSpecs(spec).forEach((key, valueSpec) ->
                    assertTrue(valueSpec.test(valueSpec.getDefault()), key));
        }
    }

    @Test
    void everyOptionIsTranslatedInEveryLanguage() {
        for (String language : new String[]{"en_us", "de_de"}) {
            JsonObject translations = loadLanguage(language);
            for (ModConfigSpec spec : new ModConfigSpec[]{Config.CLIENT_SPEC, Config.SERVER_SPEC}) {
                leafSpecs(spec).values().forEach(valueSpec -> {
                    String key = valueSpec.getTranslationKey();
                    assertNotNull(key);
                    assertTrue(translations.has(key), language + " is missing " + key);
                });
            }
        }
    }

    private static Map<String, ModConfigSpec.ValueSpec> leafSpecs(ModConfigSpec spec) {
        Map<String, ModConfigSpec.ValueSpec> leaves = new HashMap<>();
        collect(spec.getSpec(), leaves);
        return leaves;
    }

    private static void collect(UnmodifiableConfig config, Map<String, ModConfigSpec.ValueSpec> leaves) {
        config.valueMap().forEach((key, value) -> {
            if (value instanceof UnmodifiableConfig child) {
                collect(child, leaves);
            } else if (value instanceof ModConfigSpec.ValueSpec valueSpec) {
                leaves.put(key, valueSpec);
            }
        });
    }

    private static JsonObject loadLanguage(String language) {
        String path = "/assets/substance/lang/" + language + ".json";
        try (InputStream stream = ConfigTest.class.getResourceAsStream(path)) {
            assertNotNull(stream, path);
            return JsonParser.parseReader(new InputStreamReader(stream, StandardCharsets.UTF_8)).getAsJsonObject();
        } catch (java.io.IOException e) {
            throw new AssertionError(e);
        }
    }
}
