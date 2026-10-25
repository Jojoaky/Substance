package jojoaky.substance.datagen;

import jojoaky.substance.data.generator.recipe.CreateRecipeProvider;
import jojoaky.substance.data.generator.recipe.ModRecipeProvider;
import jojoaky.substance.datagen.entries.RecipeEntries;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.DataGenerator;
import net.minecraft.data.PackOutput;
import net.neoforged.neoforge.data.event.GatherDataEvent;

import java.util.concurrent.CompletableFuture;

public class ModDataGenerators {

    public static void gatherData(GatherDataEvent event) {
        DataGenerator generator = event.getGenerator();
        PackOutput output = generator.getPackOutput();
        CompletableFuture<HolderLookup.Provider> registries = event.getLookupProvider();

        generator.addProvider(
                event.includeClient(),
                new SimpleItemModelProvider(output, event.getExistingFileHelper())
        );

        RecipeEntries.initialize();
        generator.addProvider(event.includeServer(), new ModRecipeProvider(output, registries));
        generator.addProvider(event.includeServer(), new CreateRecipeProvider(output, registries));
    }
}
