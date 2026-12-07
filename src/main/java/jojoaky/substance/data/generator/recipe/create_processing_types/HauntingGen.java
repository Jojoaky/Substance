package jojoaky.substance.data.generator.recipe.create_processing_types;

import com.simibubi.create.Create;
import com.simibubi.create.api.data.recipe.HauntingRecipeGen;
import com.simibubi.create.content.processing.recipe.StandardProcessingRecipe;
import jojoaky.substance.data.generator.recipe.ShapelessRecipeDef;
import jojoaky.substance.data.generator.recipe.RecipeGeneratorRegistry;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;

import java.util.concurrent.CompletableFuture;

import static jojoaky.substance.data.generator.recipe.ShapelessRecipeDef.Operation.CREATE_HAUNTING;

public class HauntingGen extends HauntingRecipeGen {
    public HauntingGen(PackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        super(output, registries, "substance");
        registerAll();
    }

    private void registerAll() {
        RecipeGeneratorRegistry.SHAPELESS_RECIPES.stream()
                .filter(def -> def.hasOperation(CREATE_HAUNTING))
                .forEach(this::buildRecipe);
    }

    private void buildRecipe(ShapelessRecipeDef def) {
        create(def.getRecipeName(CREATE_HAUNTING), b -> {
            applyIngredients(b, def);
            applyOutputs(b, def);
            b.whenModLoaded(Create.ID);
            def.getConditionsFor(CREATE_HAUNTING).forEach(b::withCondition);
            return b;
        });
    }

    private void applyIngredients(StandardProcessingRecipe.Builder<?> b, ShapelessRecipeDef def) {
        if (!def.getFluidInputs().isEmpty()) {
            throw new IllegalArgumentException("Haunting Recipe can't have fluid ingredients! in " + def.getBaseName());
        }

        int totalItemInputs = def.getTagInputs().size() + def.getItemInputs().size();
        if (totalItemInputs != 1) {
            throw new IllegalArgumentException("Haunting Recipe must have exactly one ingredient! " + def.getBaseName() + " has " + totalItemInputs);
        }

        def.getItemInputs().forEach(itemStack -> b.require(itemStack.getItem()));
        def.getTagInputs().forEach(tag -> b.require(tag.tag()));
    }

    private void applyOutputs(StandardProcessingRecipe.Builder<?> b, ShapelessRecipeDef def) {
        def.getItemOutputs().forEach(item -> {
            b.output(item.getItem(), item.getCount());
        });

        def.getFluidOutputsAsFlasks().forEach(flaskStack -> {
            b.output(flaskStack.getItem(), flaskStack.getCount());
        });

        def.getChancedItemOutputs().forEach(item -> {
            b.output(item.chance(), item.stack().getItem(), item.stack().getCount());
        });
    }
}