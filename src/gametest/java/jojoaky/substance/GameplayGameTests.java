package jojoaky.substance;

import com.simibubi.create.content.contraptions.actors.harvester.HarvesterMovementBehaviour;
import com.simibubi.create.content.contraptions.behaviour.MovementContext;
import com.simibubi.create.content.contraptions.mounted.MountedContraption;
import jojoaky.substance.content.crops.ChiliCropBlock;
import jojoaky.substance.content.crops.LargeHerbBlock;
import jojoaky.substance.content.tray.EmptyTrayBlock;
import jojoaky.substance.content.tray.TrayBlock;
import jojoaky.substance.register.ModBlocks;
import jojoaky.substance.register.ModEffects;
import jojoaky.substance.register.ModItems;
import jojoaky.substance.register.ModTrays;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.BubbleColumnBlock;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.level.block.DoublePlantBlock;
import net.minecraft.world.level.block.entity.DispenserBlockEntity;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate.StructureBlockInfo;

public final class GameplayGameTests {
    private static final String TEMPLATE = FabricGameTest.EMPTY_STRUCTURE;
    private static final BlockPos CENTER = new BlockPos(4, 2, 4);

    @GameTest(template = TEMPLATE)
    public void consumablesKeepDurabilityAndEffectScaling(GameTestHelper test) {
        var level = test.getLevel();
        var player = test.makeMockSurvivalPlayer();
        var roll = new ItemStack(ModItems.HERBAL_ROLL, 2);
        int duration = roll.getUseDuration();
        int durability = Config.gameplay().herbalRollDurability();
        roll.getOrCreateTag().putInt("consumption", durability - 2);
        for (int tick = 0; tick < 2; tick++) {
            roll.getItem().onUseTick(level, player, roll, duration - tick);
        }

        test.assertTrue(roll.getCount() == 1, "roll count after durability exhaustion");
        test.assertFalse(roll.isBarVisible(), "Broken roll retained damage on the next roll");
        test.assertTrue(player.hasEffect(ModEffects.RELAXATION) && player.getEffect(ModEffects.RELAXATION).getAmplifier() == 0, "Missing expected effect");
        player.removeEffect(ModEffects.WARP);

        var crystals = new ItemStack(ModItems.WHITE_CRYSTALS, 2);
        int crystalDuration = crystals.getUseDuration();
        crystals.finishUsingItem(level, player);
        test.assertTrue(crystals.getCount() == 1, "crystal count after completing use");
        test.assertTrue(player.hasEffect(ModEffects.SURGE) && player.getEffect(ModEffects.SURGE).getAmplifier() == 0, "Missing expected effect");
        test.assertTrue(player.getEffect(ModEffects.SURGE).getDuration() == crystalDuration * 20, "white crystal Surge duration");
        test.assertTrue(player.getEffect(ModEffects.WARP).getDuration() == crystalDuration * 10, "white crystal Warp duration");
        test.succeed();
    }

    @GameTest(template = TEMPLATE)
    public void farmerPicksUpCustomSeeds(GameTestHelper test) {
        var villager = test.spawnWithNoFreeWill(EntityType.VILLAGER, CENTER);
        var villagerData = villager.getVillagerData();
        villager.setVillagerData(villagerData.setProfession(net.minecraft.world.entity.npc.VillagerProfession.FARMER));
        test.assertTrue(villager.wantsToPickUp(new ItemStack(ModItems.EPHEDRA_SEEDS)), "Farmer rejected ephedra seeds");
        test.assertFalse(villager.wantsToPickUp(new ItemStack(Items.STONE)), "Farmer picked up a non-seed");
        test.succeed();
    }

    @GameTest(template = TEMPLATE)
    public void relaxationAndSurgeKeepGameplayHooks(GameTestHelper test) {
        var player = test.makeMockSurvivalPlayer();
        var spawn = test.absolutePos(CENTER).getCenter();
        player.moveTo(spawn.x, spawn.y + 2, spawn.z);
        var zombie = test.spawnWithNoFreeWill(EntityType.ZOMBIE, CENTER);
        player.addEffect(new MobEffectInstance(ModEffects.RELAXATION, 200));
        zombie.setTarget(player);
        test.assertTrue(zombie.getTarget() == null, "Zombie targeted a relaxed player");
        zombie.hurt(test.getLevel().damageSources().playerAttack(player), 2);
        test.assertFalse(player.hasEffect(ModEffects.RELAXATION), "Attacking retained Relaxation");
        test.assertTrue(player.hasEffect(MobEffects.DARKNESS) && player.getEffect(MobEffects.DARKNESS).getAmplifier() == 0, "Missing expected effect");

        player.addEffect(new MobEffectInstance(ModEffects.SURGE, 200));
        test.assertTrue(player.tryToStartFallFlying(), "Surge did not start flight without an elytra");
        player.aiStep();
        test.assertTrue(player.isFallFlying(), "Surge did not sustain flight without an elytra");
        test.assertTrue(ModEffects.SURGE.isFlyingWithoutUsableElytra(player), "Rocket boost gate did not recognize Surge-only flight");
        player.setItemSlot(EquipmentSlot.CHEST, new ItemStack(Items.ELYTRA));
        test.assertFalse(ModEffects.SURGE.isFlyingWithoutUsableElytra(player), "Rocket boost gate rejected a usable elytra");
        test.succeed();
    }

    @GameTest(template = TEMPLATE)
    public void effectAttributesAndMiningUseGameplayConfig(GameTestHelper test) {
        var player = test.makeMockSurvivalPlayer();
        var state = Blocks.STONE.defaultBlockState();
        double baseSpeed = player.getAttributeValue(Attributes.MOVEMENT_SPEED);
        float baseDigSpeed = player.getDestroySpeed(state);
        player.addEffect(new MobEffectInstance(ModEffects.KEEN, 200));
        test.assertTrue(player.getDestroySpeed(state) == baseDigSpeed * Config.gameplay().keenMiningSpeedMultiplier(),
                "Keen mining speed changed");

        player.addEffect(new MobEffectInstance(MobEffects.LEVITATION, 200));
        player.addEffect(new MobEffectInstance(ModEffects.SURGE, 200, 1));
        test.assertFalse(player.tryToStartFallFlying(), "Surge took off while levitating");
        double surgeSpeed = baseSpeed * (1.0 + Config.gameplay().surgeMovementSpeedBonus() * 2);
        test.assertTrue(Math.abs(player.getAttributeValue(Attributes.MOVEMENT_SPEED) - surgeSpeed) < 1e-6, "Surge II movement speed");
        ModEffects.SURGE.refreshAfterConfigChange(player, 0);
        double refreshedSpeed = baseSpeed * (1.0 + Config.gameplay().surgeMovementSpeedBonus());
        test.assertTrue(Math.abs(player.getAttributeValue(Attributes.MOVEMENT_SPEED) - refreshedSpeed) < 1e-6,
                "Refreshed Surge movement speed changed");
        player.removeEffect(ModEffects.SURGE);
        test.assertTrue(player.getAttributeValue(Attributes.MOVEMENT_SPEED) == baseSpeed, "Surge speed bonus persisted");
        test.succeed();
    }

    @GameTest(template = TEMPLATE)
    public void cropsHarvestThroughPlayerAndDispenser(GameTestHelper test) {
        var level = test.getLevel();
        test.setBlock(CENTER.below(), Blocks.DIRT);
        DoublePlantBlock.placeAt(level,
                ModBlocks.LARGE_HERB.defaultBlockState().setValue(LargeHerbBlock.AGE, LargeHerbBlock.MAX_AGE),
                test.absolutePos(CENTER), Block.UPDATE_ALL);

        var player = test.makeMockSurvivalPlayer();
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.SHEARS));
        test.useBlock(CENTER.above(), player);
        test.assertBlockProperty(CENTER, LargeHerbBlock.AGE, LargeHerbBlock.AGE_AFTER_HARVEST);
        test.assertBlockProperty(CENTER.above(), LargeHerbBlock.AGE, LargeHerbBlock.AGE_AFTER_HARVEST);
        test.assertTrue(player.getMainHandItem().getDamageValue() == 1, "player shears damage");
        test.assertItemEntityPresent(ModItems.HERB_BUD, CENTER, 2);

        var crop = CENTER.west(2);
        test.setBlock(crop.below(), Blocks.DIRT);
        test.setBlock(crop, ModBlocks.CHILI_CROP.defaultBlockState().setValue(ChiliCropBlock.AGE, ChiliCropBlock.MAX_AGE));
        var dispenser = crop.west();
        test.setBlock(dispenser, Blocks.DISPENSER.defaultBlockState().setValue(DispenserBlock.FACING, Direction.EAST));
        var inventory = (DispenserBlockEntity) test.getBlockEntity(dispenser);
        inventory.setItem(0, new ItemStack(Items.SHEARS));
        test.setBlock(dispenser.west(), Blocks.REDSTONE_BLOCK);
        test.succeedWhen(() -> {
            test.assertBlockProperty(crop, ChiliCropBlock.AGE, ChiliCropBlock.AGE_AFTER_HARVEST);
            test.assertTrue(inventory.getItem(0).getDamageValue() == 1, "dispenser shears damage");
            test.assertItemEntityPresent(ModItems.CHILI_PEPPER, crop, 2);
        });
    }

    @GameTest(template = TEMPLATE)
    public void createHarvesterCutsOnlyMatureCrops(GameTestHelper test) {
        if (FabricLoader.getInstance().isModLoaded("create")) {
            CreateHarvesterCheck.run(test);
        }
        test.succeed();
    }

    private static final class CreateHarvesterCheck {
        private static void run(GameTestHelper test) {
            var level = test.getLevel();
            var pos = test.absolutePos(CENTER);
            test.setBlock(CENTER.below(), Blocks.DIRT);
            var crop = ModBlocks.LARGE_HERB.defaultBlockState();
            var harvester = new HarvesterMovementBehaviour();
            var contraption = new MountedContraption();
            contraption.getStorage().initialize();
            var context = new MovementContext(level, new StructureBlockInfo(BlockPos.ZERO,
                    Blocks.AIR.defaultBlockState(), null), contraption);
            context.position = pos.getCenter();

            test.setBlock(CENTER, crop);
            harvester.visitNewPosition(context, pos);
            test.assertBlockProperty(CENTER, LargeHerbBlock.AGE, 0);
            test.assertItemEntityNotPresent(ModItems.HERB_BUD, CENTER, 2);

            DoublePlantBlock.placeAt(level, crop.setValue(LargeHerbBlock.AGE, LargeHerbBlock.MAX_AGE),
                    pos, Block.UPDATE_ALL);
            harvester.visitNewPosition(context, pos.above());
            test.assertBlockProperty(CENTER, LargeHerbBlock.AGE, LargeHerbBlock.AGE_AFTER_HARVEST);
            test.assertBlockProperty(CENTER.above(), LargeHerbBlock.AGE, LargeHerbBlock.AGE_AFTER_HARVEST);
            test.assertItemEntityPresent(ModItems.HERB_BUD, CENTER, 2);
        }
    }

    @GameTest(template = TEMPLATE)
    public void stackedDispenserBottlesKeepTheEmptyAndFilledItems(GameTestHelper test) {
        test.setBlock(CENTER.below(), Blocks.SOUL_SAND);
        test.setBlock(CENTER, Blocks.BUBBLE_COLUMN.defaultBlockState().setValue(BubbleColumnBlock.DRAG_DOWN, false));
        var dispenser = CENTER.east();
        test.setBlock(dispenser, Blocks.DISPENSER.defaultBlockState().setValue(DispenserBlock.FACING, Direction.WEST));
        var inventory = (DispenserBlockEntity) test.getBlockEntity(dispenser);
        inventory.setItem(0, new ItemStack(ModItems.GAS_BOTTLE, 2));
        test.setBlock(dispenser.east(), Blocks.REDSTONE_BLOCK);
        test.succeedWhen(() -> {
            test.assertTrue(inventory.getItem(0).is(ModItems.GAS_BOTTLE), "Dispenser replaced a whole stack of empty bottles");
            test.assertTrue(inventory.getItem(0).getCount() == 1, "remaining empty bottles");
            test.assertContainerContains(dispenser, ModItems.GAS_BOTTLE_OXYGEN);
        });
    }

    @GameTest(template = TEMPLATE)
    public void trayFillsDriesAndShatters(GameTestHelper test) {
        test.setBlock(CENTER.below(), Blocks.STONE);
        test.setBlock(CENTER, ModTrays.EMPTY_TRAY.defaultBlockState().setValue(EmptyTrayBlock.FACING, Direction.EAST));
        var player = test.makeMockSurvivalPlayer();
        var oil = ModTrays.WHITE_CRYSTAL_OIL;

        for (int fill = 1; fill <= 3; fill++) {
            player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(oil.filledFlask()));
            test.useBlock(CENTER, player);
            test.assertBlockProperty(CENTER, TrayBlock.LEVEL, fill);
            test.assertTrue(player.getMainHandItem().is(oil.emptyFlask()), "A full flask did not return an empty flask");
        }
        test.assertBlockProperty(CENTER, TrayBlock.DRIED, false);

        test.runAfterDelay(TrayBlock.DRY_DELAY_TICKS + 1, () -> {
            test.assertBlockProperty(CENTER, TrayBlock.DRIED, true);
            player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(oil.emptyFlask()));
            test.useBlock(CENTER, player);
            test.assertBlockProperty(CENTER, TrayBlock.DRIED, true);

            player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.IRON_PICKAXE));
            test.useBlock(CENTER, player);
            test.assertBlockPresent(ModTrays.EMPTY_TRAY, CENTER);
            test.assertBlockProperty(CENTER, EmptyTrayBlock.FACING, Direction.EAST);
            test.assertTrue(player.getMainHandItem().getDamageValue() == 1, "shattering tool damage");
            test.assertItemEntityCountIs(ModItems.WHITE_CRYSTALS, CENTER, 2, 1);
            test.succeed();
        });
    }
}
