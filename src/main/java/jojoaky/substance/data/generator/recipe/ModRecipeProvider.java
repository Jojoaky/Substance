package jojoaky.substance.data.generator.recipe;

import jojoaky.substance.data.generator.recipe.create_processing_types.*;
import jojoaky.substance.data.generator.recipe.vanilla_processing_types.CookingGen;
import jojoaky.substance.data.generator.recipe.vanilla_processing_types.ShapedGen;
import jojoaky.substance.data.generator.recipe.vanilla_processing_types.ShapelessGen;
import jojoaky.substance.data.generator.recipe.vanilla_processing_types.VanillaWashingGen;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.RecipeProvider;

import java.util.List;
import java.util.concurrent.CompletableFuture;

public class ModRecipeProvider implements DataProvider {
    private final List<RecipeProvider> generators;

    public ModRecipeProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        generators = List.of(
                new ShapelessGen(output, registries),
                new ShapedGen(output, registries),
                new CookingGen(output, registries),
                new VanillaWashingGen(output, registries),
                new CompactingGen(output, registries),
                new CrushingGen(output, registries),
                new MixingGen(output, registries),
                new MillingGen(output, registries),
                new PressingGen(output, registries),
                new EmptyingGen(output, registries),
                new FillingGen(output, registries),
                new WashingGen(output, registries),
                new HauntingGen(output, registries),
                new MechanicalCraftingGen(output, registries)
        );
    }

    @Override
    public String getName() {
        return "Substance Recipes";
    }

    @Override
    public CompletableFuture<?> run(CachedOutput output) {
        return CompletableFuture.allOf(generators.stream()
                .map(generator -> generator.run(output))
                .toArray(CompletableFuture[]::new));
    }
}
