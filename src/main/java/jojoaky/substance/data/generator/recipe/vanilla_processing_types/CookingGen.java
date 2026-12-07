package jojoaky.substance.data.generator.recipe.vanilla_processing_types;

import jojoaky.substance.content.flask.ModFlasks;
import jojoaky.substance.data.generator.recipe.RecipeGeneratorRegistry;
import jojoaky.substance.data.generator.recipe.ShapelessRecipeDef;
import jojoaky.substance.Substance;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.SimpleCookingRecipeBuilder;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;

import net.neoforged.neoforge.common.conditions.ICondition;

import java.util.concurrent.CompletableFuture;

public class CookingGen extends RecipeProvider {

    public CookingGen(PackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        super(output, registries);
    }

    @Override
    public void buildRecipes(RecipeOutput writer) {
        RecipeGeneratorRegistry.SHAPELESS_RECIPES.forEach(def -> {
            if (def.hasOperation(ShapelessRecipeDef.Operation.VANILLA_SMELTING)) {
                buildSmeltingRecipe(def, writer);
            }
            if (def.hasOperation(ShapelessRecipeDef.Operation.VANILLA_BLASTING)) {
                buildBlastingRecipe(def, writer);
            }
            if (def.hasOperation(ShapelessRecipeDef.Operation.VANILLA_SMOKING)) {
                buildSmokingRecipe(def, writer);
            }
            if (def.hasOperation(ShapelessRecipeDef.Operation.VANILLA_CAMPFIRE_COOKING)) {
                buildCampfireRecipe(def, writer);
            }
        });
    }

    private void buildSmeltingRecipe(ShapelessRecipeDef def, RecipeOutput writer) {
        ShapelessRecipeDef.Operation op = ShapelessRecipeDef.Operation.VANILLA_SMELTING;
        ItemStack result = def.getSingleOutputAsItem();
        Ingredient input = def.getSingleInputAsIngredient();

        SimpleCookingRecipeBuilder builder = SimpleCookingRecipeBuilder
                .smelting(input, RecipeCategory.MISC, result, def.getSmeltXP(), def.getSmeltDuration())
                .unlockedBy(getHasName(ModFlasks.EMPTY_FLASK), has(ModFlasks.EMPTY_FLASK));

        builder.save(writer.withConditions(def.getConditionsFor(op).toArray(ICondition[]::new)),
                Substance.resource(def.getRecipeName(op)));
    }

    private void buildBlastingRecipe(ShapelessRecipeDef def, RecipeOutput writer) {
        ShapelessRecipeDef.Operation op = ShapelessRecipeDef.Operation.VANILLA_BLASTING;
        ItemStack result = def.getSingleOutputAsItem();
        Ingredient input = def.getSingleInputAsIngredient();

        SimpleCookingRecipeBuilder builder = SimpleCookingRecipeBuilder
                .blasting(input, RecipeCategory.MISC, result, def.getBlastXP(), def.getBlastDuration())
                .unlockedBy(getHasName(ModFlasks.EMPTY_FLASK), has(ModFlasks.EMPTY_FLASK));

        builder.save(writer.withConditions(def.getConditionsFor(op).toArray(ICondition[]::new)),
                Substance.resource(def.getRecipeName(op)));
    }

    private void buildSmokingRecipe(ShapelessRecipeDef def, RecipeOutput writer) {
        ShapelessRecipeDef.Operation op = ShapelessRecipeDef.Operation.VANILLA_SMOKING;
        ItemStack result = def.getSingleOutputAsItem();
        Ingredient input = def.getSingleInputAsIngredient();

        SimpleCookingRecipeBuilder builder = SimpleCookingRecipeBuilder
                .smoking(input, RecipeCategory.FOOD, result, def.getSmokeXP(), def.getSmokeDuration())
                .unlockedBy(getHasName(ModFlasks.EMPTY_FLASK), has(ModFlasks.EMPTY_FLASK));

        builder.save(writer.withConditions(def.getConditionsFor(op).toArray(ICondition[]::new)),
                Substance.resource(def.getRecipeName(op)));
    }

    private void buildCampfireRecipe(ShapelessRecipeDef def, RecipeOutput writer) {
        ShapelessRecipeDef.Operation op = ShapelessRecipeDef.Operation.VANILLA_CAMPFIRE_COOKING;
        ItemStack result = def.getSingleOutputAsItem();
        Ingredient input = def.getSingleInputAsIngredient();

        SimpleCookingRecipeBuilder builder = SimpleCookingRecipeBuilder
                .campfireCooking(input, RecipeCategory.FOOD, result, def.getCampfireXP(), def.getCampfireDuration())
                .unlockedBy(getHasName(ModFlasks.EMPTY_FLASK), has(ModFlasks.EMPTY_FLASK));

        builder.save(writer.withConditions(def.getConditionsFor(op).toArray(ICondition[]::new)),
                Substance.resource(def.getRecipeName(op)));
    }
}