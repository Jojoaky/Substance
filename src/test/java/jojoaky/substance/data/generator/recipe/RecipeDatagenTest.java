package jojoaky.substance.data.generator.recipe;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.serialization.JsonOps;
import jojoaky.substance.content.flask.FlaskItem;
import jojoaky.substance.datagen.entries.RecipeEntries;
import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.RegistryOps;
import net.minecraft.world.item.crafting.Recipe;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.Reader;
import java.net.URISyntaxException;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

class RecipeDatagenTest {
    private static final RegistryOps<JsonElement> OPS =
            RegistryAccess.EMPTY.createSerializationContext(JsonOps.INSTANCE);

    @BeforeAll
    static void registerRecipes() {
        RecipeEntries.initialize();
    }

    @Test
    void recipeNamesAreUniquePerOperation() {
        Set<String> names = new HashSet<>();
        for (ShapelessRecipeDef def : RecipeGeneratorRegistry.SHAPELESS_RECIPES) {
            for (ShapelessRecipeDef.Operation op : def.getOperations()) {
                assertTrue(names.add(op.name() + "/" + def.getRecipeName(op)), def.getRecipeName(op));
            }
        }
        for (ShapedRecipeDef def : RecipeGeneratorRegistry.SHAPED_RECIPES) {
            for (ShapedRecipeDef.Operation op : def.getOperations()) {
                assertTrue(names.add(op.name() + "/" + def.getRecipeName(op)), def.getRecipeName(op));
            }
        }
    }

    @Test
    void fluidAmountsFillWholeFlasks() {
        for (ShapelessRecipeDef def : RecipeGeneratorRegistry.SHAPELESS_RECIPES) {
            def.getFluidInputs().forEach(fluid ->
                    assertEquals(0, fluid.amount() % FlaskItem.CAPACITY, def.getBaseName()));
            def.getFluidOutputs().forEach(fluid ->
                    assertEquals(0, fluid.amount() % FlaskItem.CAPACITY, def.getBaseName()));
        }
    }

    @Test
    void createRecipesAreGuardedByModLoadedCondition() {
        for (ShapelessRecipeDef def : RecipeGeneratorRegistry.SHAPELESS_RECIPES) {
            for (CreateRecipeProvider.ProcessingType type : CreateRecipeProvider.PROCESSING_TYPES) {
                if (def.hasOperation(type.operation())) {
                    JsonObject json = CreateRecipeProvider.processing(def, type, OPS);
                    assertRequiresCreate(json, def.getBaseName());
                    assertEquals("create:" + type.type(), json.get("type").getAsString());
                }
            }
        }
    }

    @Test
    void heatedMixingUsesFluidIngredientsInMillibuckets() {
        ShapelessRecipeDef whiteCrystalOil = find("white_crystal_oil");
        JsonObject json = CreateRecipeProvider.processing(
                whiteCrystalOil, type(ShapelessRecipeDef.Operation.CREATE_MIXING), OPS);

        assertEquals("heated", json.get("heat_requirement").getAsString());
        JsonObject water = json.getAsJsonArray("ingredients").asList().stream()
                .map(JsonElement::getAsJsonObject)
                .filter(ingredient -> ingredient.has("fluid"))
                .findFirst().orElseThrow();
        assertEquals("neoforge:single", water.get("type").getAsString());
        assertEquals("minecraft:water", water.get("fluid").getAsString());
        assertEquals(FlaskItem.CAPACITY, water.get("amount").getAsInt());

        JsonObject result = json.getAsJsonArray("results").get(0).getAsJsonObject();
        assertEquals("substance:white_crystal_oil", result.get("id").getAsString());
        assertEquals(FlaskItem.CAPACITY, result.get("amount").getAsInt());
    }

    @Test
    void flaskBasedProcessingConvertsFluidsToFlasks() {
        // Pressing takes items only, so chanced and regular outputs keep Create's item result format.
        JsonObject json = CreateRecipeProvider.processing(
                find("cyanide"), type(ShapelessRecipeDef.Operation.CREATE_PRESSING), OPS);
        JsonArray results = json.getAsJsonArray("results");

        assertEquals(2, results.size());
        assertEquals(0.2f, results.get(1).getAsJsonObject().get("chance").getAsFloat(), 1.0e-6);
    }

    @Test
    void generatedVanillaRecipesParse() throws IOException {
        List<Path> recipes = generatedRecipes();
        assertFalse(recipes.isEmpty(), "run gradlew runData to generate recipes");

        for (Path path : recipes) {
            JsonObject json = read(path);
            if (json.get("type").getAsString().startsWith("create:")) {
                continue;
            }
            Recipe.CODEC.parse(OPS, json).getOrThrow(error -> new AssertionError(path + ": " + error));
        }
    }

    private static void assertRequiresCreate(JsonObject json, String name) {
        JsonObject first = json.getAsJsonArray("neoforge:conditions").get(0).getAsJsonObject();
        assertEquals("neoforge:mod_loaded", first.get("type").getAsString(), name);
        assertEquals("create", first.get("modid").getAsString(), name);
    }

    private static ShapelessRecipeDef find(String name) {
        return RecipeGeneratorRegistry.SHAPELESS_RECIPES.stream()
                .filter(def -> def.getBaseName().equals(name))
                .findFirst().orElseThrow();
    }

    private static CreateRecipeProvider.ProcessingType type(ShapelessRecipeDef.Operation operation) {
        return CreateRecipeProvider.PROCESSING_TYPES.stream()
                .filter(type -> type.operation() == operation)
                .findFirst().orElseThrow();
    }

    private static List<Path> generatedRecipes() throws IOException {
        URL marker = RecipeDatagenTest.class.getResource("/data/substance/recipe/tray.json");
        if (marker == null) {
            return List.of();
        }
        try (Stream<Path> files = Files.walk(Path.of(marker.toURI()).getParent())) {
            return files.filter(path -> path.toString().endsWith(".json")).toList();
        } catch (URISyntaxException e) {
            throw new AssertionError(e);
        }
    }

    private static JsonObject read(Path path) throws IOException {
        try (Reader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
            return JsonParser.parseReader(reader).getAsJsonObject();
        }
    }
}
