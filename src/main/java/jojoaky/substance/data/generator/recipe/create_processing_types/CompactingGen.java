package jojoaky.substance.data.generator.recipe.create_processing_types;

import com.simibubi.create.Create;
import com.simibubi.create.api.data.recipe.CompactingRecipeGen;
import com.simibubi.create.content.processing.recipe.StandardProcessingRecipe;
import jojoaky.substance.data.generator.recipe.ShapelessRecipeDef;
import jojoaky.substance.data.generator.recipe.RecipeGeneratorRegistry;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.neoforged.neoforge.fluids.crafting.SizedFluidIngredient;

import java.util.concurrent.CompletableFuture;

import static jojoaky.substance.data.generator.recipe.ShapelessRecipeDef.Operation.CREATE_COMPACTING;

public class CompactingGen extends CompactingRecipeGen {
    public CompactingGen(PackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        super(output, registries, "substance");
        registerAll();
    }

    private void registerAll() {
        RecipeGeneratorRegistry.SHAPELESS_RECIPES.stream()
                .filter(def -> def.hasOperation(CREATE_COMPACTING))
                .forEach(this::buildRecipe);
    }

    private void buildRecipe(ShapelessRecipeDef def) {
        create(def.getRecipeName(CREATE_COMPACTING), b -> {
            applyIngredients(b, def);
            applyOutputs(b, def);
            b.requiresHeat(def.getCompactingHeat());
            b.whenModLoaded(Create.ID);
            def.getConditionsFor(CREATE_COMPACTING).forEach(b::withCondition);
            return b;
        });
    }

    private void applyIngredients(StandardProcessingRecipe.Builder<?> b, ShapelessRecipeDef def) {
        def.getItemInputs().forEach(itemStack -> {
            for (int i = 0; i < itemStack.getCount(); i++)
                b.require(itemStack.getItem());
        });

        def.getTagInputs().forEach(tag -> {
            for (int i = 0; i < tag.count(); i++)
                b.require(tag.tag());
        });

        def.getFluidInputs().forEach(fluid -> {
            b.require(SizedFluidIngredient.of(fluid.fluid(), fluid.amount()));
        });
    }

    private void applyOutputs(StandardProcessingRecipe.Builder<?> b, ShapelessRecipeDef def) {
        def.getItemOutputs().forEach(item -> {
            b.output(item.getItem(), item.getCount());
        });

        def.getChancedItemOutputs().forEach(item -> {
            b.output(item.chance(), item.stack().getItem(), item.stack().getCount());
        });

        def.getFluidOutputs().forEach(fluid -> {
            b.output(fluid.fluid(), fluid.amount());
        });
    }
}