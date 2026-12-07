package jojoaky.substance;

import com.simibubi.create.content.fluids.spout.FillingBySpout;
import com.simibubi.create.content.fluids.transfer.GenericItemEmptying;
import io.github.fabricators_of_create.porting_lib.fluids.FluidStack;
import jojoaky.substance.content.flask.FlaskItem;
import jojoaky.substance.content.flask.ModFlasks;
import jojoaky.substance.register.ModEffects;
import jojoaky.substance.register.ModFluids;
import jojoaky.substance.register.ModItems;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.fabricmc.fabric.api.registry.CompostingChanceRegistry;
import net.fabricmc.fabric.api.registry.FuelRegistry;
import net.fabricmc.fabric.api.transfer.v1.context.ContainerItemContext;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidStorage;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;
import net.fabricmc.fabric.api.transfer.v1.item.base.SingleStackStorage;
import net.fabricmc.fabric.api.transfer.v1.transaction.Transaction;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionBrewing;
import net.minecraft.world.item.alchemy.PotionUtils;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.level.material.Fluids;

import java.util.Objects;

@SuppressWarnings("UnstableApiUsage")
public final class FluidGameTests {
    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
    public void chemicalFluidsKeepRegistryIdsAndFlowRates(GameTestHelper test) {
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
            test.assertTrue(fluid.still().getSource() == fluid.still() && fluid.still().getFlowing() == fluid.flowing(), "Fluid links failed: " + name);
            test.assertTrue(fluid.still().getTickDelay(test.getLevel()) == (i >= 6 ? 10 : 5),
                    "Fluid tick delay changed: " + name);
        }
        test.succeed();
    }

    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
    public void ammoniaAppliesToxicEffects(GameTestHelper test) {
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

    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
    public void transferExchangesWholeFlasksAndHonorsRollback(GameTestHelper test) {
        var context = ContainerItemContext.ofSingleSlot(new SingleStackStorage() {
            private ItemStack stack = new ItemStack(ModFlasks.EMPTY_FLASK);

            @Override
            protected ItemStack getStack() {
                return stack;
            }

            @Override
            protected void setStack(ItemStack stack) {
                this.stack = stack;
            }
        });
        var empty = Objects.requireNonNull(context.find(FluidStorage.ITEM));
        var water = FluidVariant.of(Fluids.WATER);
        long capacity = FlaskItem.CAPACITY;
        try (var transaction = Transaction.openOuter()) {
            test.assertTrue(empty.insert(water, capacity - 1, transaction) == 0, "Partial fill should fail");
            test.assertTrue(empty.insert(water, capacity, transaction) == capacity, "Whole fill should succeed");
        }
        test.assertTrue(context.getItemVariant().isOf(ModFlasks.EMPTY_FLASK), "Aborted fill changed the item");
        try (var transaction = Transaction.openOuter()) {
            test.assertTrue(empty.insert(water, capacity, transaction) == capacity, "Fill after rollback failed");
            transaction.commit();
        }
        test.assertTrue(context.getItemVariant().isOf(ModFlasks.WATER_FLASK), "Committed fill did not yield water");

        var full = Objects.requireNonNull(context.find(FluidStorage.ITEM));
        try (var transaction = Transaction.openOuter()) {
            test.assertTrue(full.extract(FluidVariant.of(Fluids.LAVA), capacity, transaction) == 0, "Wrong fluid was drained");
            test.assertTrue(full.extract(water, capacity - 1, transaction) == 0, "Partial drain should fail");
            test.assertTrue(full.extract(water, capacity, transaction) == capacity, "Whole drain should succeed");
        }
        test.assertTrue(context.getItemVariant().isOf(ModFlasks.WATER_FLASK), "Aborted drain changed the item");
        try (var transaction = Transaction.openOuter()) {
            test.assertTrue(full.extract(water, capacity, transaction) == capacity, "Drain after rollback failed");
            transaction.commit();
        }
        test.assertTrue(context.getItemVariant().isOf(ModFlasks.EMPTY_FLASK), "Committed drain did not yield an empty flask");
        test.succeed();
    }

    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
    public void fuelCompostingAndBrewingKeepTheirValues(GameTestHelper test) {
        test.assertTrue(FuelRegistry.INSTANCE.get(ModFlasks.LAVA_FLASK) == 200, "Lava flask burn time changed");
        var waterFuel = FuelRegistry.INSTANCE.get(ModFlasks.WATER_FLASK);
        test.assertTrue(waterFuel == null || waterFuel == 0, "Water flask must not burn");
        test.assertTrue(CompostingChanceRegistry.INSTANCE.get(ModItems.DRIED_TOBACCO_LEAF) == 0.8f,
                "Dried tobacco compost chance changed");

        var awkward = PotionUtils.setPotion(new ItemStack(Items.POTION), Potions.AWKWARD);
        var surge = PotionBrewing.mix(new ItemStack(ModItems.WHITE_CRYSTALS), awkward);
        assertSurge(test, surge, 600, 0);
        assertSurge(test, PotionBrewing.mix(new ItemStack(Items.REDSTONE), surge), 1800, 0);
        assertSurge(test, PotionBrewing.mix(new ItemStack(Items.GLOWSTONE_DUST), surge), 300, 1);
        test.succeed();
    }

    private static void assertSurge(GameTestHelper test, ItemStack stack, int duration, int amplifier) {
        var effects = PotionUtils.getMobEffects(stack);
        test.assertTrue(effects.size() == 1, "Brewing must yield one effect");
        var effect = effects.get(0);
        test.assertTrue(effect.getEffect() == ModEffects.SURGE && effect.getDuration() == duration
                && effect.getAmplifier() == amplifier, "Surge potion effect changed");
    }

    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
    public void createSpoutFillsOneFlaskThatTheDrainAccepts(GameTestHelper test) {
        if (FabricLoader.getInstance().isModLoaded("create")) {
            CreateChecks.run(test);
        }
        test.succeed();
    }

    private static final class CreateChecks {
        private static void run(GameTestHelper test) {
            var level = test.getLevel();
            var input = new ItemStack(ModFlasks.EMPTY_FLASK, 2);
            long capacity = FlaskItem.CAPACITY;
            var fluid = new FluidStack(ModFluids.METHANOL, capacity * 2);
            long amount = FillingBySpout.getRequiredAmountForItem(level, input, fluid);
            test.assertTrue(amount == capacity, "Create spout read a different flask volume");
            var filled = FillingBySpout.fillItem(level, amount, input, fluid);
            test.assertTrue(filled.is(ModFluids.METHANOL_FLASK) && input.getCount() == 1 && fluid.getAmount() == capacity,
                    "Create spout did not exchange one flask");
            test.assertTrue(GenericItemEmptying.canItemBeEmptied(level, filled), "Create drain did not accept the filled flask");
        }
    }
}
