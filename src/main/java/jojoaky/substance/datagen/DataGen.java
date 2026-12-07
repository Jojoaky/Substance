package jojoaky.substance.datagen;

import jojoaky.substance.data.generator.recipe.ModRecipeProvider;
import jojoaky.substance.datagen.entries.*;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.data.event.GatherDataEvent;

public class DataGen {
    public static void gatherData(GatherDataEvent event) {
        if (event.includeClient()) {
            event.createProvider(output -> new ModelProvider(output, event.getExistingFileHelper()));
        }
        if (!event.includeServer()) return;
        if (!ModList.get().isLoaded("create")) {
            throw new IllegalStateException("Substance recipe generation requires Create");
        }

        MiscRecipes.initialize();
        ChemicalFluidRecipes.initialize();
        ChemicalPowderRecipes.initialize();
        CrystalRecipes.initialize();
        HerbRollRecipes.initialize();
        PlantRecipes.initialize();
        TobaccoRecipes.initialize();

        event.createProvider(ModRecipeProvider::new);
    }
}
