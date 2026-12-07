package jojoaky.substance.data;

import com.simibubi.create.AllRecipeTypes;
import com.simibubi.create.api.equipment.potatoCannon.PotatoCannonProjectileType;
import com.simibubi.create.content.processing.recipe.HeatCondition;
import com.simibubi.create.content.processing.recipe.ProcessingRecipe;
import jojoaky.substance.Substance;
import jojoaky.substance.content.flask.FlaskItem;
import jojoaky.substance.content.flask.ModFlasks;
import jojoaky.substance.register.ModFluids;
import jojoaky.substance.register.ModItems;
import jojoaky.substance.register.ModTags;
import net.minecraft.advancements.critereon.UsingItemTrigger;
import net.minecraft.core.registries.Registries;
import net.minecraft.core.component.DataComponents;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.npc.VillagerProfession;
import net.minecraft.world.entity.npc.VillagerTrades;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.Vec3;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import java.util.Arrays;
import java.util.List;
import java.util.Objects;

@GameTestHolder(Substance.MOD_ID)
@PrefixGameTestTemplate(false)
public class DatapatchGameTests {
    @GameTest(template = "gameplay_test")
    public static void piglinBarteringKeepsOneWeightedResult(GameTestHelper helper) {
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
            var stack = stacks.getFirst();
            if (stack.is(ModItems.HERB_SEEDS.get())) {
                helper.assertTrue(stack.getCount() >= 2 && stack.getCount() <= 4, "Herb seed count changed");
                foundHerbSeeds = true;
            } else if (stack.is(ModItems.DRIED_HERB_BUD.get())) {
                helper.assertTrue(stack.getCount() >= 2 && stack.getCount() <= 3, "Dried herb count changed");
                foundDriedHerb = true;
            }
        }
        helper.assertTrue(foundHerbSeeds && foundDriedHerb, "Both Substance barter entries must be reachable");
        helper.succeed();
    }

    @GameTest(template = "gameplay_test")
    public static void outpostPipeUsesAnIndependentRoll(GameTestHelper helper) {
        LootTable table = lootTable(helper, "chests/pillager_outpost");
        var params = new LootParams.Builder(helper.getLevel())
                .withParameter(LootContextParams.ORIGIN, Vec3.ZERO)
                .create(LootContextParamSets.CHEST);
        boolean foundPipe = false;
        boolean foundChestWithoutPipe = false;
        for (long seed = 1; seed <= 32; seed++) {
            var stacks = table.getRandomItems(params, seed);
            long pipeCount = stacks.stream().filter(stack -> stack.is(ModItems.WOODEN_PIPE.get())).count();
            helper.assertTrue(pipeCount <= 1, "The outpost rolls the pipe once for the whole chest");
            helper.assertTrue(stacks.size() > pipeCount, "The outpost loot pool must still generate other items");
            foundPipe |= pipeCount == 1;
            foundChestWithoutPipe |= pipeCount == 0;
        }
        helper.assertTrue(foundPipe && foundChestWithoutPipe, "The independent pipe roll must be reachable and optional");
        helper.succeed();
    }

    @GameTest(template = "gameplay_test")
    public static void merchantTradeCostsAndProgressionArePreserved(GameTestHelper helper) {
        var level = helper.getLevel();
        var villager = Objects.requireNonNull(EntityType.VILLAGER.create(level));
        MerchantOffer methanol = Arrays.stream(VillagerTrades.TRADES.get(VillagerProfession.CLERIC).get(1))
                .map(trade -> trade.getOffer(villager, villager.getRandom()))
                .filter(Objects::nonNull)
                .filter(offer -> offer.getResult().is(ModFluids.METHANOL_FLASK.get()))
                .findFirst().orElseThrow(() -> new IllegalStateException("Missing Substance cleric trade"));
        helper.assertTrue(methanol.getBaseCostA().is(Items.EMERALD) && methanol.getBaseCostA().getCount() == 4,
                "Cleric trade must charge four emeralds");
        helper.assertTrue(methanol.getCostB().is(ModFlasks.EMPTY_FLASK.get()) && methanol.getCostB().getCount() == 4,
                "Cleric trade must require four empty flasks");
        helper.assertTrue(methanol.getMaxUses() == 5 && methanol.getXp() == 2 && methanol.getPriceMultiplier() == 0.05f,
                "Cleric trade limits and pricing changed");

        var wanderer = Objects.requireNonNull(EntityType.WANDERING_TRADER.create(level));
        boolean foundSeeds = Arrays.stream(VillagerTrades.WANDERING_TRADER_TRADES.get(1))
                .map(trade -> trade.getOffer(wanderer, wanderer.getRandom()))
                .filter(Objects::nonNull)
                .anyMatch(offer -> offer.getResult().is(ModItems.EPHEDRA_SEEDS.get())
                        && offer.getResult().getCount() == 3 && offer.getBaseCostA().is(Items.EMERALD)
                        && offer.getBaseCostA().getCount() == 5 && offer.getMaxUses() == 8);
        helper.assertTrue(foundSeeds, "Ephedra seeds must be in the generic wandering trader pool");
        helper.succeed();
    }

    @GameTest(template = "gameplay_test")
    public static void createRecipesKeepTheirVanillaFallbacks(GameTestHelper helper) {
        var server = helper.getLevel().getServer();
        var recipes = server.getRecipeManager();
        boolean createLoaded = ModList.get().isLoaded("create");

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

    @GameTest(template = "gameplay_test")
    public static void advancementRecognizesFiveOccupiedPipeSlots(GameTestHelper helper) {
        var advancement = Objects.requireNonNull(helper.getLevel().getServer().getAdvancements()
                .get(Substance.resource("pipe/full_pipe")), "Missing full pipe advancement");
        var trigger = (UsingItemTrigger.TriggerInstance) advancement.value().criteria().get("requirement").triggerInstance();

        var pipe = ModItems.WOODEN_PIPE.toStack();
        var herb = ModItems.DRIED_HERB_BUD.toStack(5);
        pipe.set(DataComponents.CONTAINER, ItemContainerContents.fromItems(List.of(
                herb, herb, ItemStack.EMPTY, herb, herb)));
        helper.assertFalse(trigger.matches(pipe), "A stack of ingredients must not count as occupied slots");
        pipe.set(DataComponents.CONTAINER, ItemContainerContents.fromItems(List.of(herb, herb, herb, herb, herb)));
        helper.assertTrue(trigger.matches(pipe), "A pipe with all five slots filled must match");
        helper.succeed();
    }

    @GameTest(template = "gameplay_test")
    public static void theCommonSeedAndMobEquipmentTagsLoad(GameTestHelper helper) {
        helper.assertTrue(ModItems.HERB_SEEDS.toStack().is(net.neoforged.neoforge.common.Tags.Items.SEEDS),
                "Herb seeds were missing from c:seeds");
        helper.assertTrue(ModItems.EPHEDRA_SEEDS.toStack().is(ItemTags.VILLAGER_PLANTABLE_SEEDS),
                "Ephedra seeds were missing from the vanilla farmer tag");
        helper.assertTrue(ModItems.CIGARETTE.toStack().is(ModTags.SMOKABLE_ITEM),
                "Cigarettes were missing from substance:smokables");
        helper.assertTrue(EntityType.ZOMBIE.is(ModTags.EntityTypes.ZOMBIES),
                "Zombies were missing from the mob equipment tag");
        helper.succeed();
    }

    @GameTest(template = "gameplay_test")
    public static void createDecodesProcessingParametersAndPotatoCannonAmmo(GameTestHelper helper) {
        if (ModList.get().isLoaded("create")) {
            CreateChecks.assertDecodedData(helper);
        }
        helper.succeed();
    }

    // Keep references to optional Create classes out of the GameTest methods loaded without Create.
    private static class CreateChecks {
        private static void assertDecodedData(GameTestHelper helper) {
            var recipes = helper.getLevel().getRecipeManager();
            var oil = (ProcessingRecipe<?, ?>) recipes
                    .byKey(Substance.resource("mixing/white_crystal_oil_mixing")).orElseThrow().value();
            helper.assertValueEqual(oil.getRequiredHeat(), HeatCondition.HEATED, "white oil mixer heat requirement");
            helper.assertValueEqual(oil.getFluidIngredients().getFirst().amount(), FlaskItem.CAPACITY, "white oil water input");
            helper.assertValueEqual(oil.getFluidResults().getFirst().getAmount(), FlaskItem.CAPACITY, "white oil output");
            var milling = (ProcessingRecipe<?, ?>) recipes
                    .byKey(Substance.resource("milling/pseudoephedrine_ephedra_create_milling")).orElseThrow().value();
            helper.assertValueEqual(milling.getProcessingDuration(), 100, "ephedra milling duration");
            helper.assertTrue(AllRecipeTypes.shouldIgnoreInAutomation(recipes
                            .byKey(Substance.resource("methanol_v_mixing_manual_only")).orElseThrow()),
                    "Create must ignore the manual methanol recipe");
            assertProjectile(helper, ModItems.HERB_BUD.get(), "herb_bud", 10);
            assertProjectile(helper, ModItems.DRIED_HERB_BUD.get(), "dried_herb_bud", 7);
        }

        private static void assertProjectile(GameTestHelper helper, Item item, String path, int reloadTicks) {
            var projectile = PotatoCannonProjectileType.getTypeForItem(helper.getLevel().registryAccess(), item).orElseThrow();
            helper.assertValueEqual(projectile.key().location(), Substance.resource(path), path + " projectile id");
            helper.assertValueEqual(projectile.value().reloadTicks(), reloadTicks, path + " projectile reload ticks");
            helper.assertValueEqual(projectile.value().damage(), 2, path + " projectile damage");
            helper.assertValueEqual(projectile.value().velocityMultiplier(), 1.4f, path + " projectile velocity");
        }
    }

    private static LootTable lootTable(GameTestHelper helper, String path) {
        return helper.getLevel().getServer().reloadableRegistries()
                .getLootTable(ResourceKey.create(Registries.LOOT_TABLE, ResourceLocation.withDefaultNamespace(path)));
    }
}
