package jojoaky.substance.data.generator.recipe;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class GeneratedRecipeTest {
    private static final Path DATA = Path.of("src/main/generated/data/substance");

    @Test
    void recipeBookUnlocksTheGeneratedRecipe() throws IOException {
        var root = DATA.resolve("advancements/recipes");
        try (var files = Files.walk(root)) {
            var advancements = files.filter(path -> path.toString().endsWith(".json")).toList();
            assertFalse(advancements.isEmpty(), "No generated recipe advancements found");
            for (var file : advancements) {
                var advancement = readJson(file);
                var name = file.getFileName().toString();
                var id = "substance:" + name.substring(0, name.length() - ".json".length());
                var recipe = advancement.getAsJsonObject("criteria").getAsJsonObject("has_the_recipe")
                        .getAsJsonObject("conditions").get("recipe").getAsString();
                var rewards = advancement.getAsJsonObject("rewards").getAsJsonArray("recipes");
                assertEquals(id, recipe, file.toString());
                assertEquals(1, rewards.size(), file.toString());
                assertEquals(id, rewards.get(0).getAsString(), file.toString());
                assertTrue(Files.isRegularFile(DATA.resolve("recipes").resolve(name)), "Missing recipe " + id);
            }
        }
    }

    @Test
    void createRecipesAllRequireCreate() throws IOException {
        var directory = DATA.resolve("recipes");
        try (var files = Files.walk(directory)) {
            for (var file : files.filter(path -> path.toString().endsWith(".json")).toList()) {
                var recipe = readJson(file);
                if (!recipe.get("type").getAsString().startsWith("create:")) continue;
                var conditions = recipe.getAsJsonArray("fabric:load_conditions");
                assertNotNull(conditions, file.toString());
                assertTrue(conditions.asList().stream().map(element -> element.getAsJsonObject())
                        .anyMatch(condition -> condition.get("condition").getAsString().equals("fabric:all_mods_loaded")
                                && condition.getAsJsonArray("values").asList().stream()
                                .anyMatch(value -> value.getAsString().equals("create"))), file.toString());
            }
        }
    }

    private static JsonObject readJson(Path file) throws IOException {
        try (var reader = Files.newBufferedReader(file)) {
            return JsonParser.parseReader(reader).getAsJsonObject();
        }
    }
}
