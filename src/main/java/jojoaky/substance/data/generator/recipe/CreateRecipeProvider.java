package jojoaky.substance.data.generator.recipe;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.mojang.serialization.JsonOps;
import jojoaky.substance.Substance;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.RegistryOps;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.common.conditions.ICondition;
import net.neoforged.neoforge.common.conditions.ModLoadedCondition;
import org.jetbrains.annotations.NotNull;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;

import static jojoaky.substance.data.generator.recipe.ShapelessRecipeDef.Operation.*;

/**
 * Writes Create processing recipes as plain JSON (Create 6 format), so datagen does not need Create at runtime.
 * Every recipe is guarded by a {@code neoforge:mod_loaded} condition for Create.
 */
public class CreateRecipeProvider implements DataProvider {
    public static final String CREATE = "create";

    private final PackOutput.PathProvider recipePath;
    private final CompletableFuture<HolderLookup.Provider> registries;

    public CreateRecipeProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        this.recipePath = output.createPathProvider(PackOutput.Target.DATA_PACK, "recipe");
        this.registries = registries;
    }

    /** How a processing type takes fluids: directly, or packed into flasks. */
    enum FluidMode { FLUID, FLASK }

    record ProcessingType(
            ShapelessRecipeDef.Operation operation,
            String type,
            String folder,
            FluidMode inputs,
            FluidMode outputs
    ) {}

    static final List<ProcessingType> PROCESSING_TYPES = List.of(
            new ProcessingType(CREATE_MIXING, "mixing", "mixing", FluidMode.FLUID, FluidMode.FLUID),
            new ProcessingType(CREATE_COMPACTING, "compacting", "compacting", FluidMode.FLUID, FluidMode.FLUID),
            new ProcessingType(CREATE_CRUSHING, "crushing", "crushing", FluidMode.FLASK, FluidMode.FLASK),
            new ProcessingType(CREATE_MILLING, "milling", "milling", FluidMode.FLASK, FluidMode.FLASK),
            new ProcessingType(CREATE_PRESSING, "pressing", "pressing", FluidMode.FLASK, FluidMode.FLASK),
            new ProcessingType(CREATE_WASHING, "splashing", "splashing", FluidMode.FLASK, FluidMode.FLASK),
            new ProcessingType(CREATE_HAUNTING, "haunting", "haunting", FluidMode.FLASK, FluidMode.FLASK),
            new ProcessingType(CREATE_FILLING, "filling", "filling", FluidMode.FLUID, FluidMode.FLUID),
            new ProcessingType(CREATE_EMPTYING, "emptying", "emptying", FluidMode.FLUID, FluidMode.FLUID)
    );

    /** Create's default milling time, used on master via {@code averageProcessingDuration()}. */
    static final int AVERAGE_PROCESSING_DURATION = 100;

    @Override
    public @NotNull CompletableFuture<?> run(@NotNull CachedOutput cache) {
        return registries.thenCompose(lookup -> {
            RegistryOps<JsonElement> ops = lookup.createSerializationContext(JsonOps.INSTANCE);
            List<CompletableFuture<?>> writes = new ArrayList<>();

            for (ShapelessRecipeDef def : RecipeGeneratorRegistry.SHAPELESS_RECIPES) {
                for (ProcessingType type : PROCESSING_TYPES) {
                    if (def.hasOperation(type.operation())) {
                        String name = type.folder() + "/" + def.getRecipeName(type.operation());
                        writes.add(write(cache, name, processing(def, type, ops)));
                    }
                }
            }
            for (ShapedRecipeDef def : RecipeGeneratorRegistry.SHAPED_RECIPES) {
                if (def.hasOperation(ShapedRecipeDef.Operation.CREATE_MECHANICAL_CRAFTING)) {
                    String name = "mechanical_crafting/"
                            + def.getRecipeName(ShapedRecipeDef.Operation.CREATE_MECHANICAL_CRAFTING);
                    writes.add(write(cache, name, mechanicalCrafting(def, ops)));
                }
            }
            return CompletableFuture.allOf(writes.toArray(CompletableFuture[]::new));
        });
    }

    private CompletableFuture<?> write(CachedOutput cache, String name, JsonObject json) {
        Path path = recipePath.json(Substance.resource(name));
        return DataProvider.saveStable(cache, json, path);
    }

    static JsonObject processing(ShapelessRecipeDef def, ProcessingType type, RegistryOps<JsonElement> ops) {
        validate(def, type);

        JsonObject json = new JsonObject();
        json.add("neoforge:conditions", conditions(def.getConditionsFor(type.operation()), ops));
        json.addProperty("type", CREATE + ":" + type.type());

        HeatCondition heat = switch (type.operation()) {
            case CREATE_MIXING -> def.getMixingHeat();
            case CREATE_COMPACTING -> def.getCompactingHeat();
            default -> HeatCondition.NONE;
        };
        if (heat != HeatCondition.NONE) {
            json.addProperty("heat_requirement", heat.getSerializedName());
        }

        JsonArray ingredients = new JsonArray();
        def.getItemInputs().forEach(stack -> {
            for (int i = 0; i < stack.getCount(); i++) {
                ingredients.add(itemIngredient(stack.getItem()));
            }
        });
        def.getTagInputs().forEach(tag -> {
            for (int i = 0; i < tag.count(); i++) {
                JsonObject ingredient = new JsonObject();
                ingredient.addProperty("tag", tag.tag().location().toString());
                ingredients.add(ingredient);
            }
        });
        def.getFluidInputs().forEach(fluid -> {
            if (type.inputs() == FluidMode.FLUID) {
                ingredients.add(fluidIngredient(fluid.fluid(), fluid.amount()));
            } else {
                ItemStack flask = ShapelessRecipeDef.convertFluidInputToFlask(fluid);
                for (int i = 0; i < flask.getCount(); i++) {
                    ingredients.add(itemIngredient(flask.getItem()));
                }
            }
        });
        json.add("ingredients", ingredients);

        if (type.operation() == CREATE_MILLING) {
            json.addProperty("processing_time", AVERAGE_PROCESSING_DURATION);
        }

        JsonArray results = new JsonArray();
        def.getItemOutputs().forEach(stack -> results.add(itemResult(stack, 1.0f)));
        def.getChancedItemOutputs().forEach(output -> results.add(itemResult(output.stack(), output.chance())));
        def.getFluidOutputs().forEach(fluid -> {
            if (type.outputs() == FluidMode.FLUID) {
                results.add(fluidResult(fluid.fluid(), fluid.amount()));
            } else {
                results.add(itemResult(ShapelessRecipeDef.convertFluidOutputToFlask(fluid), 1.0f));
            }
        });
        json.add("results", results);
        return json;
    }

    static JsonObject mechanicalCrafting(ShapedRecipeDef def, RegistryOps<JsonElement> ops) {
        JsonObject json = new JsonObject();
        json.add("neoforge:conditions",
                conditions(def.getConditionsFor(ShapedRecipeDef.Operation.CREATE_MECHANICAL_CRAFTING), ops));
        json.addProperty("type", CREATE + ":mechanical_crafting");
        json.addProperty("accept_mirrored", def.isMechanicalMirrorAllowed());
        json.addProperty("category", "misc");

        JsonObject key = new JsonObject();
        def.getKey().forEach((symbol, ingredient) -> {
            JsonObject value = new JsonObject();
            switch (ingredient) {
                case ShapedRecipeDef.ShapeIngredient.OfItem item -> value.addProperty("item", itemId(item.item()));
                case ShapedRecipeDef.ShapeIngredient.OfTag tag -> value.addProperty("tag", tag.tag().location().toString());
            }
            key.add(String.valueOf(symbol), value);
        });
        json.add("key", key);

        JsonArray pattern = new JsonArray();
        def.getPattern().forEach(pattern::add);
        json.add("pattern", pattern);

        json.add("result", itemResult(def.getSingleOutputAsItem(), 1.0f));
        json.addProperty("show_notification", false);
        return json;
    }

    private static void validate(ShapelessRecipeDef def, ProcessingType type) {
        int itemInputs = def.getItemInputs().size() + def.getTagInputs().size();
        if (type.operation() == CREATE_FILLING) {
            if (def.getFluidInputs().size() != 1 || itemInputs != 1) {
                throw new IllegalArgumentException("Filling recipe " + def.getBaseName()
                        + " needs exactly one fluid and one item ingredient");
            }
            if (!def.getFluidOutputs().isEmpty()) {
                throw new IllegalArgumentException("Filling recipe " + def.getBaseName() + " can't have fluid outputs");
            }
        } else if (type.operation() == CREATE_EMPTYING) {
            if (!def.getFluidInputs().isEmpty() || itemInputs != 1) {
                throw new IllegalArgumentException("Emptying recipe " + def.getBaseName()
                        + " needs exactly one item ingredient and no fluid ingredients");
            }
            if (def.getFluidOutputs().size() != 1) {
                throw new IllegalArgumentException("Emptying recipe " + def.getBaseName() + " needs exactly one fluid output");
            }
        } else if (type.operation() == CREATE_WASHING && !def.getFluidInputs().isEmpty()) {
            throw new IllegalArgumentException("Washing recipe " + def.getBaseName() + " can't have fluid ingredients");
        }
    }

    private static JsonArray conditions(List<ICondition> extra, RegistryOps<JsonElement> ops) {
        JsonArray conditions = new JsonArray();
        List<ICondition> all = new ArrayList<>();
        all.add(new ModLoadedCondition(CREATE));
        all.addAll(extra);
        for (ICondition condition : all) {
            conditions.add(ICondition.CODEC.encodeStart(ops, condition).getOrThrow());
        }
        return conditions;
    }

    private static JsonObject itemIngredient(ItemLike item) {
        JsonObject ingredient = new JsonObject();
        ingredient.addProperty("item", itemId(item));
        return ingredient;
    }

    private static JsonObject fluidIngredient(Fluid fluid, int amount) {
        JsonObject ingredient = new JsonObject();
        ingredient.addProperty("type", "neoforge:single");
        ingredient.addProperty("amount", amount);
        ingredient.addProperty("fluid", BuiltInRegistries.FLUID.getKey(fluid).toString());
        return ingredient;
    }

    private static JsonObject itemResult(ItemStack stack, float chance) {
        JsonObject result = new JsonObject();
        if (chance < 1.0f) {
            result.addProperty("chance", chance);
        }
        if (stack.getCount() != 1) {
            result.addProperty("count", stack.getCount());
        }
        result.addProperty("id", itemId(stack.getItem()));
        return result;
    }

    private static JsonObject fluidResult(Fluid fluid, int amount) {
        JsonObject result = new JsonObject();
        result.addProperty("amount", amount);
        result.addProperty("id", BuiltInRegistries.FLUID.getKey(fluid).toString());
        return result;
    }

    private static String itemId(ItemLike item) {
        Item resolved = item.asItem();
        return BuiltInRegistries.ITEM.getKey(resolved).toString();
    }

    @Override
    public @NotNull String getName() {
        return "Substance Create Recipes";
    }
}
