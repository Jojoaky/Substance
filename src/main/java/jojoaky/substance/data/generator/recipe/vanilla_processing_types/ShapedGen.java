package jojoaky.substance.data.generator.recipe.vanilla_processing_types;

import jojoaky.substance.content.flask.ModFlasks;
import jojoaky.substance.data.generator.recipe.ShapedRecipeDef;
import jojoaky.substance.data.generator.recipe.RecipeGeneratorRegistry;
import jojoaky.substance.Substance;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.*;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;

import net.neoforged.neoforge.common.conditions.ICondition;

import java.util.concurrent.CompletableFuture;

import static jojoaky.substance.data.generator.recipe.ShapedRecipeDef.Operation.VANILLA_SHAPED;

public class ShapedGen extends RecipeProvider {

    public ShapedGen(PackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        super(output, registries);
    }

    @Override
    public void buildRecipes(RecipeOutput writer) {
        RecipeGeneratorRegistry.SHAPED_RECIPES.stream()
                .filter(def -> def.hasOperation(VANILLA_SHAPED))
                .forEach(def -> buildRecipe(def, writer));
    }

    private void buildRecipe(ShapedRecipeDef def, RecipeOutput writer) {
        ItemStack outputStack = def.getSingleOutputAsItem();
        RecipeResult output = new RecipeResult(outputStack.getItem(), outputStack.getCount());

        ShapedRecipeBuilder builder = ShapedRecipeBuilder
                .shaped(RecipeCategory.MISC, output.item(), output.count())
                .unlockedBy(getHasName(ModFlasks.EMPTY_FLASK), has(ModFlasks.EMPTY_FLASK));

        def.getKey().forEach((character, ingredient) -> {
            if (ingredient instanceof ShapedRecipeDef.ShapeIngredient.OfItem item) {
                builder.define(character, item.item());
            } else if (ingredient instanceof ShapedRecipeDef.ShapeIngredient.OfTag tag) {
                builder.define(character, tag.tag());
            }
        });

        for (var row : def.getPattern()) {
            builder.pattern(row);
        }

        builder.save(writer.withConditions(def.getConditionsFor(VANILLA_SHAPED).toArray(ICondition[]::new)),
                Substance.resource(def.getRecipeName(VANILLA_SHAPED)));
    }

    private record RecipeResult(ItemLike item, int count) {}
}
