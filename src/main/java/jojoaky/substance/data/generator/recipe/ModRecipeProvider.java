package jojoaky.substance.data.generator.recipe;

import jojoaky.substance.data.generator.recipe.create_processing_types.*;
import jojoaky.substance.data.generator.recipe.vanilla_processing_types.CookingGen;
import jojoaky.substance.data.generator.recipe.vanilla_processing_types.ShapedGen;
import jojoaky.substance.data.generator.recipe.vanilla_processing_types.ShapelessGen;
import jojoaky.substance.data.generator.recipe.vanilla_processing_types.VanillaWashingGen;
import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataProvider;
import net.minecraft.data.recipes.RecipeProvider;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.concurrent.CompletableFuture;

public class ModRecipeProvider implements DataProvider {
    private final List<RecipeProvider> generators;

    public ModRecipeProvider(FabricDataOutput output) {
        generators = List.of(
                new ShapelessGen(output),
                new ShapedGen(output),
                new CookingGen(output),
                new VanillaWashingGen(output),
                new CompactingGen(output),
                new CrushingGen(output),
                new MixingGen(output),
                new MillingGen(output),
                new PressingGen(output),
                new EmptyingGen(output),
                new FillingGen(output),
                new WashingGen(output),
                new HauntingGen(output),
                new MechanicalCraftingGen(output)
        );
    }

    @Override
    public @NotNull String getName() {
        return "Substance Recipes";
    }

    @Override
    public @NotNull CompletableFuture<?> run(@NotNull CachedOutput output) {
        return CompletableFuture.allOf(generators.stream()
                .map(generator -> generator.run(output))
                .toArray(CompletableFuture[]::new));
    }
}
