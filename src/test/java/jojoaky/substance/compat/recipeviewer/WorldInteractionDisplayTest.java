package jojoaky.substance.compat.recipeviewer;

import net.minecraft.SharedConstants;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.fluids.FluidType;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class WorldInteractionDisplayTest {
    @BeforeAll
    static void bootstrapMinecraft() {
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
    }

    @Test
    void preservesFluidAlternativesAndCatalystAmountsInMillibuckets() {
        WorldInteractionDisplay display = WorldInteractionDisplay.builder(id())
                .leftItem(Ingredient.of(Items.GLASS_BOTTLE))
                .rightFluidCatalyst(List.of(Fluids.WATER, Fluids.LAVA), FluidType.BUCKET_VOLUME)
                .output(new ItemStack(Items.POTION))
                .instruction("test.fill")
                .build();

        assertFalse(display.leftInputs().getFirst().isCatalyst());
        var fluid = assertInstanceOf(WorldInteractionDisplay.FluidInput.class, display.rightInputs().getFirst());
        assertTrue(fluid.isCatalyst());
        assertEquals(1_000L, fluid.amount());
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

        var input = assertInstanceOf(WorldInteractionDisplay.ItemInput.class, display.leftInputs().getFirst());
        assertEquals(2, input.count());
        assertTrue(display.rightInputs().getFirst().isCatalyst());
        assertEquals(100, display.durationTicks());
        assertEquals(List.of(5), display.instructionArguments());

        result.setCount(1);
        display.outputs().getFirst().setCount(2);
        assertEquals(3, display.outputs().getFirst().getCount());
        assertTrue(display.outputs().get(1).is(Items.BOWL));
    }

    private static ResourceLocation id() {
        return ResourceLocation.fromNamespaceAndPath("substance", "world_interaction/test");
    }
}
