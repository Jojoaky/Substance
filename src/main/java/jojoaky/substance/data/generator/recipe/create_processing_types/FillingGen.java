package jojoaky.substance.data.generator.recipe.create_processing_types;

import com.simibubi.create.Create;
import com.simibubi.create.api.data.recipe.FillingRecipeGen;
import com.simibubi.create.content.processing.recipe.StandardProcessingRecipe;
import jojoaky.substance.data.generator.recipe.ShapelessRecipeDef;
import jojoaky.substance.data.generator.recipe.RecipeGeneratorRegistry;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.neoforged.neoforge.fluids.crafting.SizedFluidIngredient;

import java.util.concurrent.CompletableFuture;

import static jojoaky.substance.data.generator.recipe.ShapelessRecipeDef.Operation.CREATE_FILLING;

public class FillingGen extends FillingRecipeGen {
    public FillingGen(PackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        super(output, registries, "substance");
        registerAll();
    }

    private void registerAll() {
        RecipeGeneratorRegistry.SHAPELESS_RECIPES.stream()
                .filter(def -> def.hasOperation(CREATE_FILLING))
                .forEach(this::buildRecipe);
    }

    private void buildRecipe(ShapelessRecipeDef def) {
        create(def.getRecipeName(CREATE_FILLING), b -> {
            applyIngredients(b, def);
            applyOutputs(b, def);
            b.whenModLoaded(Create.ID);
            def.getConditionsFor(CREATE_FILLING).forEach(b::withCondition);
            return b;
        });
    }

    private void applyIngredients(StandardProcessingRecipe.Builder<?> b, ShapelessRecipeDef def) {
        if (def.getFluidInputs().size() != 1) {
            throw new IllegalArgumentException("Filling Recipe must have exactly one fluid input! " + def.getBaseName() + " has " + def.getFluidInputs().size());
        }

        int totalItemInputs = def.getTagInputs().size() + def.getItemInputs().size();
        if (totalItemInputs != 1) {
            throw new IllegalArgumentException("Filling Recipe must have exactly one item container ingredient! " + def.getBaseName() + " has " + totalItemInputs);
        }

        def.getFluidInputs().forEach(fluid -> b.require(SizedFluidIngredient.of(fluid.fluid(), fluid.amount())));

        def.getItemInputs().forEach(itemStack -> b.require(itemStack.getItem()));
        def.getTagInputs().forEach(tag -> b.require(tag.tag()));
    }

    private void applyOutputs(StandardProcessingRecipe.Builder<?> b, ShapelessRecipeDef def) {
        if (!def.getFluidOutputs().isEmpty()) {
            throw new IllegalArgumentException("Filling Recipe can't have fluid outputs! in " + def.getBaseName());
        }

        def.getItemOutputs().forEach(item -> {
            b.output(item.getItem(), item.getCount());
        });

        def.getChancedItemOutputs().forEach(item -> {
            b.output(item.chance(), item.stack().getItem(), item.stack().getCount());
        });
    }
}