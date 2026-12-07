package jojoaky.substance.datagen.entries;

import jojoaky.substance.data.generator.recipe.ShapelessRecipeDef;
import jojoaky.substance.data.generator.recipe.RecipeGeneratorRegistry;
import jojoaky.substance.register.ModFluids;
import jojoaky.substance.register.ModItems;

import static jojoaky.substance.datagen.entries.RecipeConstants.BASE_FLUID;

public class CrystalRecipes {
    public static void initialize() {
        RecipeGeneratorRegistry.accept(
                ShapelessRecipeDef.named("blue_oil_tray")
                        .createFilling()
                        .vanillaShapeless()
                        .manualOnly()
                        .require(ModFluids.BLUE_CRYSTAL_OIL.get(), 3 * BASE_FLUID)
                        .require(ModItems.TRAY)
                        .output(ModItems.BLUE_OIL_TRAY)
                        .build()
        );

        RecipeGeneratorRegistry.accept(
                ShapelessRecipeDef.named("white_oil_tray")
                        .createFilling()
                        .vanillaShapeless()
                        .manualOnly()
                        .require(ModFluids.WHITE_CRYSTAL_OIL.get(), 3 * BASE_FLUID)
                        .require(ModItems.TRAY)
                        .output(ModItems.WHITE_OIL_TRAY)
                        .build()
        );

        RecipeGeneratorRegistry.accept(
                ShapelessRecipeDef.named("blue_crystals")
                        .createPressing()
                        .output(ModItems.BLUE_CRYSTALS)
                        .require(ModItems.BLUE_OIL_TRAY)
                        .build()
        );

        RecipeGeneratorRegistry.accept(
                ShapelessRecipeDef.named("white_crystals")
                        .createPressing()
                        .output(ModItems.WHITE_CRYSTALS)
                        .require(ModItems.WHITE_OIL_TRAY)
                        .build()
        );

        RecipeGeneratorRegistry.accept(
                ShapelessRecipeDef.named("white_crystals_chili")
                        .vanillaShapeless()
                        .require(ModItems.WHITE_CRYSTALS)
                        .require(ModItems.CHILI_PEPPER)
                        .output(ModItems.WHITE_CRYSTALS_CHILI)
                        .build()
        );
    }
}
