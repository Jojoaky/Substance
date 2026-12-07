package jojoaky.substance;

import com.simibubi.create.content.fluids.spout.FillingBySpout;
import com.simibubi.create.content.fluids.transfer.GenericItemEmptying;
import jojoaky.substance.content.flask.FlaskItem;
import jojoaky.substance.content.flask.ModFlasks;
import jojoaky.substance.register.ModEffects;
import jojoaky.substance.register.ModFluids;
import jojoaky.substance.register.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import net.neoforged.neoforge.registries.datamaps.builtin.NeoForgeDataMaps;

import java.util.Objects;

@GameTestHolder(Substance.MOD_ID)
@PrefixGameTestTemplate(false)
public class RegistrationGameTests {
    @GameTest(template = "gameplay_test")
    public static void chemicalFluidsKeepRegistryIdsAndFlowRates(GameTestHelper test) {
        var names = new String[]{"phenylacetic_acid", "acetic_anhydride", "methanol", "methylamine",
                "phenylacetone", "ammonia", "white_crystal_oil", "blue_crystal_oil"};
        for (int i = 0; i < names.length; i++) {
            var fluid = ModFluids.ALL_FLUIDS.get(i);
            String name = names[i];
            test.assertTrue(BuiltInRegistries.FLUID.get(Substance.resource(name)) == fluid.still(), "Source ID changed: " + name);
            test.assertTrue(BuiltInRegistries.FLUID.get(Substance.resource("flowing_" + name)) == fluid.flowing(), "Flowing ID changed: " + name);
            test.assertTrue(BuiltInRegistries.BLOCK.get(Substance.resource(name)) == fluid.block(), "Block ID changed: " + name);
            test.assertTrue(BuiltInRegistries.ITEM.get(Substance.resource(name + "_bucket")) == fluid.bucket(), "Bucket ID changed: " + name);
            test.assertTrue(BuiltInRegistries.ITEM.get(Substance.resource(name + "_flask")) == fluid.flask(), "Flask ID changed: " + name);
            test.assertTrue(fluid.still().getSource() == fluid.still() && fluid.still().getFlowing() == fluid.flowing()
                    && fluid.flowing().getFluidType() == fluid.type(), "Fluid links failed: " + name);
            test.assertTrue(fluid.still().getTickDelay(test.getLevel()) == (i >= 6 ? 10 : 5),
                    "Fluid tick delay changed: " + name);
        }
        test.succeed();
    }

    @GameTest(template = "gameplay_test")
    public static void fluidCapabilityTransfersWholeFlaskWithoutMutatingOnSimulation(GameTestHelper test) {
        var original = ModFlasks.EMPTY_FLASK.toStack();
        var handler = Objects.requireNonNull(original.getCapability(Capabilities.FluidHandler.ITEM));
        var water = new FluidStack(Fluids.WATER, 1000);
        int capacity = handler.getTankCapacity(0);
        test.assertTrue(capacity == 10, "A flask holds ten millibuckets");
        test.assertTrue(handler.fill(water.copyWithAmount(9), FluidAction.EXECUTE) == 0, "Partial fill should fail");
        test.assertTrue(handler.fill(water, FluidAction.SIMULATE) == capacity && handler.getContainer() == original,
                "Fill simulation should leave the flask empty");
        test.assertTrue(handler.fill(water, FluidAction.EXECUTE) == capacity && handler.getContainer().is(ModFlasks.WATER_FLASK.get()),
                "A successful fill must replace the empty flask");
        test.assertTrue(handler.drain(new FluidStack(Fluids.LAVA, capacity), FluidAction.EXECUTE).isEmpty(),
                "Drain with the wrong fluid should fail");
        test.assertTrue(handler.drain(9, FluidAction.EXECUTE).isEmpty(), "Partial drain should fail");
        test.assertTrue(handler.drain(capacity, FluidAction.SIMULATE).getAmount() == capacity
                && handler.getContainer().is(ModFlasks.WATER_FLASK.get()), "Drain simulation changed the flask");
        test.assertTrue(handler.drain(capacity, FluidAction.EXECUTE).getAmount() == capacity
                && handler.getContainer().is(ModFlasks.EMPTY_FLASK.get()), "Drain must return the empty flask");
        var stacked = ModFlasks.EMPTY_FLASK.toStack(2);
        test.assertTrue(Objects.requireNonNull(stacked.getCapability(Capabilities.FluidHandler.ITEM))
                .fill(water, FluidAction.EXECUTE) == 0 && stacked.getCount() == 2, "A direct transfer cannot lose a stacked flask");
        test.succeed();
    }

    @GameTest(template = "gameplay_test")
    public static void waterSourceFillsLastFlaskInHand(GameTestHelper test) {
        var source = new BlockPos(2, 1, 2);
        test.setBlock(source, Blocks.WATER);
        var position = test.absolutePos(source);
        var player = test.makeMockPlayer(GameType.SURVIVAL);
        player.moveTo(position.getX() + 0.5, position.getY() + 1.0, position.getZ() + 0.5);
        player.setXRot(90);
        var flask = ModFlasks.EMPTY_FLASK.toStack();
        player.setItemInHand(InteractionHand.MAIN_HAND, flask);
        var result = flask.use(test.getLevel(), player, InteractionHand.MAIN_HAND);
        test.assertTrue(result.getResult().consumesAction() && result.getObject().is(ModFlasks.WATER_FLASK.get()),
                "The exchanged flask must be the stack returned to the hand");
        test.assertBlockPresent(Blocks.WATER, source);
        test.succeed();
    }

    @GameTest(template = "gameplay_test")
    public static void ammoniaAppliesToxicEffects(GameTestHelper test) {
        var position = new BlockPos(2, 1, 2);
        var animal = test.spawnWithNoFreeWill(EntityType.COW, position);
        var state = ModFluids.ammonia.block().defaultBlockState();
        test.succeedWhen(() -> {
            state.entityInside(test.getLevel(), test.absolutePos(position), animal);
            test.assertTrue(animal.hasEffect(MobEffects.POISON) && animal.hasEffect(ModEffects.HAZE)
                    && animal.hasEffect(MobEffects.BLINDNESS) && animal.getHealth() < animal.getMaxHealth(),
                    "Ammonia must damage living entities and apply poison, haze, and blindness");
        });
    }

    @GameTest(template = "gameplay_test")
    public static void lavaFuelCompostingAndBrewingKeepTheirValues(GameTestHelper test) {
        test.assertTrue(ModFlasks.LAVA_FLASK.toStack().getBurnTime(RecipeType.SMELTING) == 200,
                "Lava flask burn time changed");
        test.assertTrue(ModFlasks.WATER_FLASK.toStack().getBurnTime(RecipeType.SMELTING) == 0,
                "Water flask must not burn");
        var compost = ModItems.DRIED_TOBACCO_LEAF.getData(NeoForgeDataMaps.COMPOSTABLES);
        test.assertTrue(compost != null && compost.chance() == 0.8f, "Dried tobacco compost chance changed");

        var brewing = test.getLevel().potionBrewing();
        var awkward = PotionContents.createItemStack(Items.POTION, Potions.AWKWARD);
        var surge = brewing.mix(ModItems.WHITE_CRYSTALS.toStack(), awkward);
        var longSurge = brewing.mix(new ItemStack(Items.REDSTONE), surge);
        var strongSurge = brewing.mix(new ItemStack(Items.GLOWSTONE_DUST), surge);
        assertSurge(test, surge, 600, 0);
        assertSurge(test, longSurge, 1800, 0);
        assertSurge(test, strongSurge, 300, 1);
        test.succeed();
    }

    @GameTest(template = "gameplay_test")
    public static void createSpoutAndDrainExchangeOneFlask(GameTestHelper test) {
        if (ModList.get().isLoaded("create")) {
            CreateChecks.run(test);
        }
        test.succeed();
    }

    private static void assertSurge(GameTestHelper test, ItemStack stack, int duration, int amplifier) {
        var effects = stack.getOrDefault(DataComponents.POTION_CONTENTS, PotionContents.EMPTY)
                .getAllEffects().iterator();
        test.assertTrue(effects.hasNext(), "Brewing did not yield an effect");
        var effect = effects.next();
        test.assertTrue(effect.getEffect().equals(ModEffects.SURGE) && effect.getDuration() == duration
                && effect.getAmplifier() == amplifier && !effects.hasNext(), "Surge potion effect changed");
    }

    private static class CreateChecks {
        static void run(GameTestHelper test) {
            var level = test.getLevel();
            var input = ModFlasks.EMPTY_FLASK.toStack(2);
            var fluid = new FluidStack(ModFluids.METHANOL.get(), 15);
            int amount = FillingBySpout.getRequiredAmountForItem(level, input, fluid);
            test.assertTrue(amount == FlaskItem.CAPACITY, "Create spout read a different flask volume");
            var filled = FillingBySpout.fillItem(level, amount, input, fluid);
            test.assertTrue(filled.is(ModFluids.METHANOL_FLASK.get()) && input.getCount() == 1 && fluid.getAmount() == 5,
                    "Create spout must swap one flask for ten millibuckets");
            var drained = GenericItemEmptying.emptyItem(level, filled, false);
            test.assertTrue(drained.getFirst().getAmount() == FlaskItem.CAPACITY && drained.getFirst().is(ModFluids.METHANOL.get())
                    && drained.getSecond().is(ModFlasks.EMPTY_FLASK.get()) && filled.isEmpty(),
                    "Create drain must return the fluid and an empty flask");
        }
    }
}
