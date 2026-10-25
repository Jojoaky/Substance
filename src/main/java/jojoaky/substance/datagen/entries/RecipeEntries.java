package jojoaky.substance.datagen.entries;

import jojoaky.substance.data.generator.recipe.RecipeGeneratorRegistry;

/** Collects every recipe definition into {@link RecipeGeneratorRegistry}. */
public final class RecipeEntries {
    private RecipeEntries() {
    }

    public static void initialize() {
        RecipeGeneratorRegistry.clear();

        MiscRecipes.initialize();
        ChemicalFluidRecipes.initialize();
        ChemicalPowderRecipes.initialize();
        CrystalRecipes.initialize();
        HerbRollRecipes.initialize();
        PlantRecipes.initialize();
        TobaccoRecipes.initialize();
    }
}
