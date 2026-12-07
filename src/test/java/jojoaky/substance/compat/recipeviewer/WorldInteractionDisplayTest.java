package jojoaky.substance.compat.recipeviewer;

import net.fabricmc.fabric.api.transfer.v1.fluid.FluidConstants;
import net.minecraft.SharedConstants;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.material.Fluids;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SuppressWarnings("UnstableApiUsage")
class WorldInteractionDisplayTest {
    @BeforeAll
    static void bootstrapMinecraft() {
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
    }

    @Test
    void preservesFluidAlternativesAndCatalystAmountsInDroplets() {
        WorldInteractionDisplay display = WorldInteractionDisplay.builder(id())
                .leftItem(Ingredient.of(Items.GLASS_BOTTLE))
                .rightFluidCatalyst(List.of(Fluids.WATER, Fluids.LAVA), FluidConstants.BUCKET)
                .output(new ItemStack(Items.POTION))
                .instruction("test.fill")
                .build();

        assertFalse(display.leftInputs().get(0).isCatalyst());
        var fluid = assertInstanceOf(WorldInteractionDisplay.FluidInput.class, display.rightInputs().get(0));
        assertTrue(fluid.isCatalyst());
        assertEquals(81_000L, fluid.amount());
        assertEquals(List.of(Fluids.WATER, Fluids.LAVA), fluid.fluids());
        assertThrows(IllegalArgumentException.class, () -> WorldInteractionDisplay.FluidInput.of(Fluids.WATER, 0));
    }

    @Test
    void preservesCountedInputsTimedInstructionsAndIndependentOutputs() {
        ItemStack result = new ItemStack(Items.AMETHYST_SHARD, 3);
        WorldInteractionDisplay display = WorldInteractionDisplay.builder(id())
                .leftItem(Ingredient.of(Items.AMETHYST_BLOCK), 2)
                .rightItemCatalyst(Ingredient.of(Items.IRON_PICKAXE))
                .output(result)
                .output(new ItemStack(Items.BOWL))
                .instruction("test.dry", 5)
                .duration(100)
                .build();

        var input = assertInstanceOf(WorldInteractionDisplay.ItemInput.class, display.leftInputs().get(0));
        assertEquals(2, input.count());
        assertTrue(display.rightInputs().get(0).isCatalyst());
        assertEquals(100, display.durationTicks());
        assertEquals(List.of(5), display.instructionArguments());

        result.setCount(1);
        display.outputs().get(0).setCount(2);
        assertEquals(3, display.outputs().get(0).getCount());
        assertTrue(display.outputs().get(1).is(Items.BOWL));
    }

    private static ResourceLocation id() {
        return new ResourceLocation("substance", "world_interaction/test");
    }
}
