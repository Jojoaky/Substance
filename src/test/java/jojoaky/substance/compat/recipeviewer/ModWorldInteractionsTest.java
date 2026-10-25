package jojoaky.substance.compat.recipeviewer;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.minecraft.resources.ResourceLocation;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class ModWorldInteractionsTest {
    @Test
    void everyInteractionBuildsWithAUniqueId() {
        List<WorldInteractionDisplay> interactions = ModWorldInteractions.all();
        Set<ResourceLocation> ids = new HashSet<>();

        assertEquals(9, interactions.size());
        interactions.forEach(interaction -> assertTrue(ids.add(interaction.id()), interaction.id().toString()));
    }

    @Test
    void everyInstructionIsTranslated() throws IOException {
        for (String language : new String[]{"en_us", "de_de"}) {
            JsonObject translations = loadLanguage(language);
            assertTrue(translations.has("category.substance.world_interaction"), language);
            for (WorldInteractionDisplay interaction : ModWorldInteractions.all()) {
                assertTrue(translations.has(interaction.instructionKey()),
                        language + " is missing " + interaction.instructionKey());
            }
        }
    }

    @Test
    void gasBottlingUsesABucketOfWater() {
        WorldInteractionDisplay oxygen = ModWorldInteractions.all().getFirst();
        WorldInteractionDisplay.FluidInput water = (WorldInteractionDisplay.FluidInput) oxygen.rightInputs().getFirst();

        assertEquals(1000, water.amount());
        assertTrue(water.isCatalyst());
    }

    @Test
    void rejectsInteractionsWithoutOutputs() {
        assertThrows(IllegalArgumentException.class, () -> WorldInteractionDisplay
                .builder(ResourceLocation.fromNamespaceAndPath("test", "empty"))
                .rightFluid(net.minecraft.world.level.material.Fluids.WATER, 1000)
                .instruction("test")
                .build());
    }

    private static JsonObject loadLanguage(String language) throws IOException {
        String path = "/assets/substance/lang/" + language + ".json";
        try (InputStream stream = ModWorldInteractionsTest.class.getResourceAsStream(path)) {
            assertNotNull(stream, path);
            return JsonParser.parseReader(new InputStreamReader(stream, StandardCharsets.UTF_8)).getAsJsonObject();
        }
    }
}
