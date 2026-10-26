package jojoaky.substance.gametest;

import jojoaky.substance.Config;
import jojoaky.substance.Substance;
import jojoaky.substance.content.consumable.framework.ConsumableItem;
import jojoaky.substance.content.consumable.framework.VanillaDurabilityStrategy;
import jojoaky.substance.register.ModEffects;
import jojoaky.substance.register.ModItems;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import net.neoforged.neoforge.registries.datamaps.builtin.Compostable;
import net.neoforged.neoforge.registries.datamaps.builtin.NeoForgeDataMaps;

/** Checks effect and item behaviour that only shows up in a running game. */
@GameTestHolder(Substance.MOD_ID)
@PrefixGameTestTemplate(false)
public final class EffectGameTests {
    private static final String EMPTY = "gametest/empty";
    private static final ResourceLocation SURGE_SPEED = Substance.resource("surge_movement_speed_bonus");

    private EffectGameTests() {
    }

    @GameTest(template = EMPTY)
    public static void surgeAddsMovementSpeed(GameTestHelper helper) {
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        player.addEffect(new MobEffectInstance(ModEffects.SURGE, 200, 1));

        AttributeModifier modifier = player.getAttribute(Attributes.MOVEMENT_SPEED).getModifier(SURGE_SPEED);
        helper.assertTrue(modifier != null, "Surge did not add its movement speed modifier");
        helper.assertValueEqual(Config.gameplay().surgeMovementSpeedBonus() * 2.0, modifier.amount(),
                "Surge II speed bonus");

        player.removeEffect(ModEffects.SURGE);
        helper.assertTrue(player.getAttribute(Attributes.MOVEMENT_SPEED).getModifier(SURGE_SPEED) == null,
                "Surge speed modifier stayed after the effect ended");
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public static void surgeConfigRefreshRestoresSpeed(GameTestHelper helper) {
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        player.addEffect(new MobEffectInstance(ModEffects.SURGE, 200, 0));
        player.getAttribute(Attributes.MOVEMENT_SPEED).removeModifier(SURGE_SPEED);

        ModEffects.SURGE.get().refreshAfterConfigChange(player, 0);

        helper.assertTrue(player.getAttribute(Attributes.MOVEMENT_SPEED).getModifier(SURGE_SPEED) != null,
                "refreshing Surge after a config change did not reapply the speed bonus");
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public static void surgeLetsPlayersGlideWithoutElytra(GameTestHelper helper) {
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        player.setOnGround(false);
        helper.assertFalse(player.tryToStartFallFlying(), "player glided without Surge or an elytra");

        player.addEffect(new MobEffectInstance(ModEffects.SURGE, 200, 0));
        helper.assertTrue(ModEffects.SURGE.get().useAsElytra(player, ItemStack.EMPTY).canElytraFly(player),
                "Surge does not count as usable flight equipment, so the client cannot take off");
        helper.assertTrue(player.tryToStartFallFlying(), "Surge did not let the player start gliding");
        helper.assertTrue(player.isFallFlying(), "player is not gliding after Surge takeoff");
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public static void surgeDoesNotGlideUnderLevitation(GameTestHelper helper) {
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        player.setOnGround(false);
        player.addEffect(new MobEffectInstance(ModEffects.SURGE, 200, 0));
        player.addEffect(new MobEffectInstance(MobEffects.LEVITATION, 200, 0));

        helper.assertFalse(player.tryToStartFallFlying(), "Surge glided while levitating");
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public static void keenMultipliesMiningSpeed(GameTestHelper helper) {
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        float base = player.getDestroySpeed(Blocks.STONE.defaultBlockState());

        player.addEffect(new MobEffectInstance(ModEffects.KEEN, 200, 0));

        helper.assertValueEqual(base * Config.gameplay().keenMiningSpeedMultiplier(),
                player.getDestroySpeed(Blocks.STONE.defaultBlockState()), "Keen mining speed");
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public static void plantsAreCompostable(GameTestHelper helper) {
        assertCompostable(helper, ModItems.HERB_BUD.get(), 0.6f);
        assertCompostable(helper, ModItems.DRIED_HERB_BUD.get(), 0.8f);
        assertCompostable(helper, ModItems.CHILI_PEPPER.get(), 0.65f);
        assertCompostable(helper, ModItems.EPHEDRA_SEEDS.get(), 0.3f);
        assertCompostable(helper, ModItems.TOBACCO_SEEDS.get(), 0.3f);
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public static void pipeDamagesTheHandUsingIt(GameTestHelper helper) {
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        ItemStack sword = new ItemStack(Items.DIAMOND_SWORD);
        ItemStack pipe = new ItemStack(ModItems.WOODEN_PIPE.get());
        player.setItemInHand(InteractionHand.MAIN_HAND, sword);
        player.setItemInHand(InteractionHand.OFF_HAND, pipe);
        player.startUsingItem(InteractionHand.OFF_HAND);

        new VanillaDurabilityStrategy().onConsumeTick(
                (ConsumableItem) pipe.getItem(), pipe, helper.getLevel(), player, 1);

        helper.assertValueEqual(1, pipe.getDamageValue(), "pipe damage");
        helper.assertValueEqual(0, sword.getDamageValue(), "main hand damage");
        helper.succeed();
    }

    private static void assertCompostable(GameTestHelper helper, Item item, float chance) {
        Compostable compostable = item.builtInRegistryHolder().getData(NeoForgeDataMaps.COMPOSTABLES);
        helper.assertTrue(compostable != null, item + " is not compostable");
        helper.assertValueEqual(chance, compostable.chance(), item + " compost chance");
    }
}
