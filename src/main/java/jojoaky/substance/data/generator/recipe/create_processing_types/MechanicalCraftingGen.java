package jojoaky.substance.data.generator.recipe.create_processing_types;

import com.simibubi.create.Create;
import com.simibubi.create.api.data.recipe.MechanicalCraftingRecipeBuilder;
import jojoaky.substance.Substance;
import jojoaky.substance.data.generator.recipe.RecipeGeneratorRegistry;
import jojoaky.substance.data.generator.recipe.ShapedRecipeDef;
import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricRecipeProvider;
import net.fabricmc.fabric.api.resource.conditions.v1.DefaultResourceConditions;
import net.minecraft.data.recipes.FinishedRecipe;
import net.minecraft.world.item.crafting.Ingredient;

import java.util.function.Consumer;

import static jojoaky.substance.data.generator.recipe.ShapedRecipeDef.Operation.CREATE_MECHANICAL_CRAFTING;

public class MechanicalCraftingGen extends FabricRecipeProvider {
    public MechanicalCraftingGen(FabricDataOutput output) {
        super(output);
    }

    @Override
    public void buildRecipes(Consumer<FinishedRecipe> writer) {
        RecipeGeneratorRegistry.SHAPED_RECIPES.stream()
                .filter(def -> def.hasOperation(CREATE_MECHANICAL_CRAFTING))
                .forEach(def -> buildRecipe(def, writer));
    }

    private void buildRecipe(ShapedRecipeDef def, Consumer<FinishedRecipe> writer) {
        var output = def.getSingleOutputAsItem();
        var builder = MechanicalCraftingRecipeBuilder.shapedRecipe(output.getItem(), output.getCount());
        applyKeys(builder, def);
        applyPattern(builder, def);
        if (!def.isMechanicalMirrorAllowed()) builder.disallowMirrored();

        var conditionalWriter = withConditions(writer, DefaultResourceConditions.allModsLoaded(Create.ID));
        for (var condition : def.getConditionsFor(CREATE_MECHANICAL_CRAFTING)) {
            conditionalWriter = withConditions(conditionalWriter, condition);
        }
        builder.build(conditionalWriter, Substance.resource("mechanical_crafting/" + def.getRecipeName(CREATE_MECHANICAL_CRAFTING)));
    }

    @Override
    public String getName() {
        return "Substance Mechanical Crafting Recipes";
    }

    private void applyKeys(MechanicalCraftingRecipeBuilder builder, ShapedRecipeDef def) {
        def.getKey().forEach((character, ingredient) -> {
            if (ingredient instanceof ShapedRecipeDef.ShapeIngredient.OfItem item) {
                builder.key(character, Ingredient.of(item.item()));
            } else if (ingredient instanceof ShapedRecipeDef.ShapeIngredient.OfTag tag) {
                builder.key(character, Ingredient.of(tag.tag()));
            }
        });
    }

    private void applyPattern(MechanicalCraftingRecipeBuilder builder, ShapedRecipeDef def) {
        for (var line : def.getPattern()) {
            builder.patternLine(line);
        }
    }
}