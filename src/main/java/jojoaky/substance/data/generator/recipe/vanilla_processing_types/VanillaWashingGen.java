package jojoaky.substance.data.generator.recipe.vanilla_processing_types;

import jojoaky.substance.content.flask.ModFlasks;
import jojoaky.substance.data.generator.recipe.ShapelessRecipeDef;
import jojoaky.substance.data.generator.recipe.RecipeGeneratorRegistry;
import jojoaky.substance.Substance;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.ShapelessRecipeBuilder;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;

import net.neoforged.neoforge.common.conditions.ICondition;

import java.util.concurrent.CompletableFuture;

import static jojoaky.substance.data.generator.recipe.ShapelessRecipeDef.Operation.CUSTOM_VANILLA_WASHING;

public class VanillaWashingGen extends RecipeProvider {

    public VanillaWashingGen(PackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        super(output, registries);
    }

    @Override
    public void buildRecipes(RecipeOutput writer) {
        RecipeGeneratorRegistry.SHAPELESS_RECIPES.stream()
                .filter(def -> def.hasOperation(CUSTOM_VANILLA_WASHING))
                .forEach(def -> buildRecipe(def, writer));
    }

    private void buildRecipe(ShapelessRecipeDef def, RecipeOutput writer) {
        ItemStack outputStack = def.getSingleOutputAsItem();
        RecipeResult output = new RecipeResult(outputStack.getItem(), outputStack.getCount());

        ShapelessRecipeBuilder builder = ShapelessRecipeBuilder
                .shapeless(RecipeCategory.MISC, output.item(), output.count())
                .unlockedBy(getHasName(ModFlasks.EMPTY_FLASK), has(ModFlasks.EMPTY_FLASK));

        def.getItemInputs().forEach(stack ->
                builder.requires(stack.getItem(), stack.getCount())
        );

        def.getTagInputs().forEach(tag -> {
            for (int i = 0; i < tag.count(); i++)
                builder.requires(tag.tag());
        });

        def.getFluidInputsAsFlasks().forEach(flask ->
                builder.requires(flask.getItem(), flask.getCount())
        );

        builder.requires(ModFlasks.WATER_FLASK);

        builder.save(writer.withConditions(def.getConditionsFor(CUSTOM_VANILLA_WASHING).toArray(ICondition[]::new)),
                Substance.resource(def.getRecipeName(CUSTOM_VANILLA_WASHING)));
    }

    private record RecipeResult(ItemLike item, int count) {}
}
