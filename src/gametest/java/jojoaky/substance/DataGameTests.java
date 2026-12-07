package jojoaky.substance;

import com.simibubi.create.AllRecipeTypes;
import com.simibubi.create.api.equipment.potatoCannon.PotatoCannonProjectileType;
import com.simibubi.create.content.processing.recipe.HeatCondition;
import com.simibubi.create.content.processing.recipe.ProcessingRecipe;
import jojoaky.substance.content.ItemContainer;
import jojoaky.substance.content.flask.FlaskItem;
import jojoaky.substance.content.flask.ModFlasks;
import jojoaky.substance.content.pipe.PipeItem;
import jojoaky.substance.register.ModFluids;
import jojoaky.substance.register.ModItems;
import jojoaky.substance.register.ModTags;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.advancements.critereon.UsingItemTrigger;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.npc.VillagerProfession;
import net.minecraft.world.entity.npc.VillagerTrades;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.Vec3;

import java.util.Arrays;
import java.util.Objects;

public final class DataGameTests {
    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
    public void piglinBarteringKeepsOneWeightedResult(GameTestHelper helper) {
        var level = helper.getLevel();
        var piglin = Objects.requireNonNull(EntityType.PIGLIN.create(level));
        var params = new LootParams.Builder(level)
                .withParameter(LootContextParams.THIS_ENTITY, piglin)
                .create(LootContextParamSets.PIGLIN_BARTER);
        LootTable table = lootTable(helper, "gameplay/piglin_bartering");
        boolean foundHerbSeeds = false;
        boolean foundDriedHerb = false;
        for (long seed = 1; seed <= 2048; seed++) {
            var stacks = table.getRandomItems(params, seed);
            helper.assertTrue(stacks.size() == 1, "Piglin bartering must produce one result per gold ingot");
            var stack = stacks.get(0);
            if (stack.is(ModItems.HERB_SEEDS)) {
                helper.assertTrue(stack.getCount() >= 2 && stack.getCount() <= 4, "Herb seed count changed");
                foundHerbSeeds = true;
            } else if (stack.is(ModItems.DRIED_HERB_BUD)) {
                helper.assertTrue(stack.getCount() >= 2 && stack.getCount() <= 3, "Dried herb count changed");
                foundDriedHerb = true;
            }
        }
        helper.assertTrue(foundHerbSeeds && foundDriedHerb, "Both Substance barter entries must be reachable");
        helper.succeed();
    }

    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
    public void outpostPipeUsesAnIndependentRoll(GameTestHelper helper) {
        LootTable table = lootTable(helper, "chests/pillager_outpost");
        var params = new LootParams.Builder(helper.getLevel())
                .withParameter(LootContextParams.ORIGIN, Vec3.ZERO)
                .create(LootContextParamSets.CHEST);
        boolean foundPipe = false;
        boolean foundChestWithoutPipe = false;
        for (long seed = 1; seed <= 32; seed++) {
            var stacks = table.getRandomItems(params, seed);
            long pipeCount = stacks.stream().filter(stack -> stack.is(ModItems.WOODEN_PIPE)).count();
            helper.assertTrue(pipeCount <= 1, "The outpost rolls the pipe once for the whole chest");
            helper.assertTrue(stacks.size() > pipeCount, "The outpost loot pool must still generate other items");
            foundPipe |= pipeCount == 1;
            foundChestWithoutPipe |= pipeCount == 0;
        }
        helper.assertTrue(foundPipe && foundChestWithoutPipe, "The independent pipe roll must be reachable and optional");
        helper.succeed();
    }

    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
    public void merchantTradeCostsAndProgressionArePreserved(GameTestHelper helper) {
        var level = helper.getLevel();
        var villager = Objects.requireNonNull(EntityType.VILLAGER.create(level));
        MerchantOffer methanol = Arrays.stream(VillagerTrades.TRADES.get(VillagerProfession.CLERIC).get(1))
                .map(trade -> trade.getOffer(villager, villager.getRandom()))
                .filter(Objects::nonNull)
                .filter(offer -> offer.getResult().is(ModFluids.METHANOL_FLASK))
                .findFirst().orElseThrow(() -> new IllegalStateException("Missing Substance cleric trade"));
        helper.assertTrue(methanol.getBaseCostA().is(Items.EMERALD) && methanol.getBaseCostA().getCount() == 4,
                "Cleric trade must charge four emeralds");
        helper.assertTrue(methanol.getCostB().is(ModFlasks.EMPTY_FLASK) && methanol.getCostB().getCount() == 4,
                "Cleric trade must require four empty flasks");
        helper.assertTrue(methanol.getMaxUses() == 5 && methanol.getXp() == 2 && methanol.getPriceMultiplier() == 0.05f,
                "Cleric trade limits and pricing changed");

        var wanderer = Objects.requireNonNull(EntityType.WANDERING_TRADER.create(level));
        boolean foundSeeds = Arrays.stream(VillagerTrades.WANDERING_TRADER_TRADES.get(1))
                .map(trade -> trade.getOffer(wanderer, wanderer.getRandom()))
                .filter(Objects::nonNull)
                .anyMatch(offer -> offer.getResult().is(ModItems.EPHEDRA_SEEDS)
                        && offer.getResult().getCount() == 3 && offer.getBaseCostA().is(Items.EMERALD)
                        && offer.getBaseCostA().getCount() == 5 && offer.getMaxUses() == 8);
        helper.assertTrue(foundSeeds, "Ephedra seeds must be in the generic wandering trader pool");
        helper.succeed();
    }

    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
    public void createRecipesKeepTheirVanillaFallbacks(GameTestHelper helper) {
        var server = helper.getLevel().getServer();
        var recipes = server.getRecipeManager();
        boolean createLoaded = FabricLoader.getInstance().isModLoaded("create");
        testEnvironmentMatchesRequestedCreate(helper, createLoaded);

        helper.assertTrue(recipes.byKey(Substance.resource("thick_herbal_roll")).isPresent() != createLoaded,
                "Thick herbal roll manual fallback must load only without Create");
        helper.assertTrue(recipes.byKey(Substance.resource("mechanical_crafting/thick_herbal_roll_create_mechanical_crafting"))
                        .isPresent() == createLoaded, "Thick herbal roll mechanical recipe must load only with Create");
        helper.assertTrue(recipes.byKey(Substance.resource("mixing/blue_crystal_oil_mixing")).isPresent() == createLoaded,
                "Create mixing must remain optional");
        helper.assertTrue(recipes.byKey(Substance.resource("acetic_anhydride_v_mixing_manual_only")).isPresent(),
                "Manual flask mixing must remain available when Create is installed");
        helper.succeed();
    }

    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
    public void advancementRecognizesFiveOccupiedPipeSlots(GameTestHelper test) {
        var advancement = Objects.requireNonNull(test.getLevel().getServer().getAdvancements()
                .getAdvancement(Substance.resource("pipe/full_pipe")), "Missing full pipe advancement");
        var trigger = (UsingItemTrigger.TriggerInstance) advancement.getCriteria().get("requirement").getTrigger();
        var pipe = new ItemStack(ModItems.WOODEN_PIPE);
        var contents = new ItemContainer(pipe, PipeItem.PIPE_INVENTORY_SIZE);
        for (int slot = 0; slot < 4; slot++) {
            contents.setItem(slot, new ItemStack(ModItems.DRIED_HERB_BUD, 5));
        }
        test.assertFalse(trigger.matches(pipe), "Stack counts must not count as occupied slots");
        contents.setItem(4, new ItemStack(ModItems.DRIED_HERB_BUD, 5));
        test.assertTrue(trigger.matches(pipe), "The predicate rejected a pipe with every slot occupied");
        test.succeed();
    }

    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
    public void seedAndMobEquipmentTagsLoad(GameTestHelper test) {
        var commonSeeds = TagKey.create(Registries.ITEM, new ResourceLocation("c", "seeds"));
        var farmerSeeds = TagKey.create(Registries.ITEM, new ResourceLocation("minecraft", "villager_plantable_seeds"));
        test.assertTrue(new ItemStack(ModItems.HERB_SEEDS).is(commonSeeds), "Herb seeds were missing from c:seeds");
        test.assertTrue(new ItemStack(ModItems.EPHEDRA_SEEDS).is(farmerSeeds), "Ephedra seeds were missing from the farmer tag");
        test.assertTrue(new ItemStack(ModItems.CIGARETTE).is(ModTags.SMOKABLE_ITEM), "Cigarettes were missing from the smokables tag");
        test.assertTrue(EntityType.ZOMBIE.is(ModTags.EntityTypes.ZOMBIES), "Zombies were missing from the equipment tag");
        test.succeed();
    }

    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
    public void createDecodesProcessingAndProjectileData(GameTestHelper test) {
        if (FabricLoader.getInstance().isModLoaded("create")) {
            CreateChecks.run(test);
        }
        test.succeed();
    }

    private static void testEnvironmentMatchesRequestedCreate(GameTestHelper test, boolean createLoaded) {
        String requested = System.getProperty("substance.gametest.withCreate");
        if (requested != null) {
            test.assertTrue(createLoaded == Boolean.parseBoolean(requested), "Create did not match the requested test environment");
        }
    }

    private static final class CreateChecks {
        private static void run(GameTestHelper test) {
            var recipes = test.getLevel().getRecipeManager();
            var oil = (ProcessingRecipe<?>) recipes
                    .byKey(Substance.resource("mixing/white_crystal_oil_mixing")).orElseThrow();
            test.assertTrue(oil.getRequiredHeat() == HeatCondition.HEATED, "White oil heat requirement changed");
            test.assertTrue(oil.getFluidIngredients().get(0).getRequiredAmount() == FlaskItem.CAPACITY,
                    "White oil water input volume changed");
            test.assertTrue(oil.getFluidResults().get(0).getAmount() == FlaskItem.CAPACITY, "White oil output volume changed");
            var milling = (ProcessingRecipe<?>) recipes
                    .byKey(Substance.resource("milling/pseudoephedrine_ephedra_create_milling")).orElseThrow();
            test.assertTrue(milling.getProcessingDuration() == 100, "Ephedra milling duration changed");
            test.assertTrue(AllRecipeTypes.shouldIgnoreInAutomation(recipes
                            .byKey(Substance.resource("methanol_v_mixing_manual_only")).orElseThrow()),
                    "Create must ignore the manual methanol recipe");
            assertProjectile(test, ModItems.HERB_BUD, "herb_bud", 10);
            assertProjectile(test, ModItems.DRIED_HERB_BUD, "dried_herb_bud", 7);
        }

        private static void assertProjectile(GameTestHelper test, Item item, String path, int reloadTicks) {
            var projectile = PotatoCannonProjectileType.getTypeForItem(test.getLevel().registryAccess(), item).orElseThrow();
            test.assertTrue(projectile.key().location().equals(Substance.resource(path)), "Projectile ID changed: " + path);
            test.assertTrue(projectile.value().reloadTicks() == reloadTicks && projectile.value().damage() == 2
                    && projectile.value().velocityMultiplier() == 1.4f, "Projectile parameters changed: " + path);
        }
    }

    private static LootTable lootTable(GameTestHelper test, String path) {
        return test.getLevel().getServer().getLootData().getLootTable(new ResourceLocation("minecraft", path));
    }
}
