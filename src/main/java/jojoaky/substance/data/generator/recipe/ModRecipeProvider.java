package jojoaky.substance.data.generator.recipe;

import jojoaky.substance.Substance;
import jojoaky.substance.content.flask.ModFlasks;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.data.recipes.ShapedRecipeBuilder;
import net.minecraft.data.recipes.ShapelessRecipeBuilder;
import net.minecraft.data.recipes.SimpleCookingRecipeBuilder;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.neoforged.neoforge.common.conditions.ICondition;

import java.util.List;
import java.util.concurrent.CompletableFuture;

import static jojoaky.substance.data.generator.recipe.ShapelessRecipeDef.Operation.*;
import static jojoaky.substance.data.generator.recipe.ShapedRecipeDef.Operation.VANILLA_SHAPED;

/** Generates the vanilla crafting and cooking recipes from {@link RecipeGeneratorRegistry}. */
public class ModRecipeProvider extends RecipeProvider {
    public ModRecipeProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        super(output, registries);
    }

    @Override
    protected void buildRecipes(RecipeOutput output) {
        RecipeGeneratorRegistry.SHAPELESS_RECIPES.forEach(def -> {
            if (def.hasOperation(VANILLA_SHAPELESS)) {
                buildShapeless(def, output, VANILLA_SHAPELESS, HeatCondition.NONE, false);
            }
            if (def.hasOperation(CUSTOM_VANILLA_MIXING)) {
                buildShapeless(def, output, CUSTOM_VANILLA_MIXING, def.getMixingHeat(), false);
            }
            if (def.hasOperation(CUSTOM_VANILLA_COMPACTING)) {
                buildShapeless(def, output, CUSTOM_VANILLA_COMPACTING, def.getCompactingHeat(), false);
            }
            if (def.hasOperation(CUSTOM_VANILLA_WASHING)) {
                buildShapeless(def, output, CUSTOM_VANILLA_WASHING, HeatCondition.NONE, true);
            }
            buildCooking(def, output);
        });

        RecipeGeneratorRegistry.SHAPED_RECIPES.stream()
                .filter(def -> def.hasOperation(VANILLA_SHAPED))
                .forEach(def -> buildShaped(def, output));
    }

    private void buildShapeless(
            ShapelessRecipeDef def,
            RecipeOutput output,
            ShapelessRecipeDef.Operation op,
            HeatCondition heating,
            boolean washing
    ) {
        ItemStack result = def.getSingleOutputAsItem();
        ShapelessRecipeBuilder builder = ShapelessRecipeBuilder
                .shapeless(RecipeCategory.MISC, result.getItem(), result.getCount())
                .unlockedBy(getHasName(ModFlasks.EMPTY_FLASK), has(ModFlasks.EMPTY_FLASK));

        def.getItemInputs().forEach(stack -> builder.requires(stack.getItem(), stack.getCount()));
        def.getTagInputs().forEach(tag -> {
            for (int i = 0; i < tag.count(); i++) {
                builder.requires(tag.tag());
            }
        });
        def.getFluidInputsAsFlasks().forEach(flask -> builder.requires(flask.getItem(), flask.getCount()));

        switch (heating) {
            case HEATED -> builder.requires(ModFlasks.LAVA_FLASK);
            case SUPERHEATED -> builder.requires(Items.LAVA_BUCKET);
            case NONE -> {}
        }
        if (washing) {
            builder.requires(ModFlasks.WATER_FLASK);
        }

        builder.save(withConditions(output, def.getConditionsFor(op)), Substance.resource(def.getRecipeName(op)));
    }

    private void buildCooking(ShapelessRecipeDef def, RecipeOutput output) {
        if (def.hasOperation(VANILLA_SMELTING)) {
            ItemStack result = def.getSingleOutputAsItem();
            save(def, output, VANILLA_SMELTING, SimpleCookingRecipeBuilder.smelting(
                    def.getSingleInputAsIngredient(), RecipeCategory.MISC, result.getItem(),
                    def.getSmeltXP(), def.getSmeltDuration()));
        }
        if (def.hasOperation(VANILLA_BLASTING)) {
            ItemStack result = def.getSingleOutputAsItem();
            save(def, output, VANILLA_BLASTING, SimpleCookingRecipeBuilder.blasting(
                    def.getSingleInputAsIngredient(), RecipeCategory.MISC, result.getItem(),
                    def.getBlastXP(), def.getBlastDuration()));
        }
        if (def.hasOperation(VANILLA_SMOKING)) {
            ItemStack result = def.getSingleOutputAsItem();
            save(def, output, VANILLA_SMOKING, SimpleCookingRecipeBuilder.smoking(
                    def.getSingleInputAsIngredient(), RecipeCategory.FOOD, result.getItem(),
                    def.getSmokeXP(), def.getSmokeDuration()));
        }
        if (def.hasOperation(VANILLA_CAMPFIRE_COOKING)) {
            ItemStack result = def.getSingleOutputAsItem();
            save(def, output, VANILLA_CAMPFIRE_COOKING, SimpleCookingRecipeBuilder.campfireCooking(
                    def.getSingleInputAsIngredient(), RecipeCategory.FOOD, result.getItem(),
                    def.getCampfireXP(), def.getCampfireDuration()));
        }
    }

    private void save(
            ShapelessRecipeDef def,
            RecipeOutput output,
            ShapelessRecipeDef.Operation op,
            SimpleCookingRecipeBuilder builder
    ) {
        builder.unlockedBy(getHasName(ModFlasks.EMPTY_FLASK), has(ModFlasks.EMPTY_FLASK))
                .save(withConditions(output, def.getConditionsFor(op)), Substance.resource(def.getRecipeName(op)));
    }

    private void buildShaped(ShapedRecipeDef def, RecipeOutput output) {
        ItemStack result = def.getSingleOutputAsItem();
        ShapedRecipeBuilder builder = ShapedRecipeBuilder
                .shaped(RecipeCategory.MISC, result.getItem(), result.getCount())
                .unlockedBy(getHasName(ModFlasks.EMPTY_FLASK), has(ModFlasks.EMPTY_FLASK));

        def.getKey().forEach((character, ingredient) -> {
            switch (ingredient) {
                case ShapedRecipeDef.ShapeIngredient.OfItem item -> builder.define(character, Ingredient.of(item.item()));
                case ShapedRecipeDef.ShapeIngredient.OfTag tag -> builder.define(character, tag.tag());
            }
        });
        def.getPattern().forEach(builder::pattern);

        builder.save(withConditions(output, def.getConditionsFor(VANILLA_SHAPED)),
                Substance.resource(def.getRecipeName(VANILLA_SHAPED)));
    }

    private static RecipeOutput withConditions(RecipeOutput output, List<ICondition> conditions) {
        return conditions.isEmpty() ? output : output.withConditions(conditions.toArray(ICondition[]::new));
    }
}
