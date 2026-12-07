package jojoaky.substance;

import jojoaky.substance.content.ItemContainer;
import jojoaky.substance.content.crops.ChiliCropBlock;
import jojoaky.substance.content.crops.LargeHerbBlock;
import jojoaky.substance.content.mob.MobUseConsumableGoal;
import jojoaky.substance.content.pipe.PipeItem;
import jojoaky.substance.content.pipe.PipeRegistry;
import jojoaky.substance.content.tray.EmptyTrayBlock;
import jojoaky.substance.content.tray.TrayBlock;
import jojoaky.substance.register.ModBlocks;
import jojoaky.substance.register.ModEffects;
import jojoaky.substance.register.ModItems;
import jojoaky.substance.register.ModTrays;
import com.simibubi.create.content.contraptions.actors.harvester.HarvesterMovementBehaviour;
import com.simibubi.create.content.contraptions.behaviour.MovementContext;
import com.simibubi.create.content.contraptions.mounted.MountedContraption;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.BubbleColumnBlock;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.level.block.DoublePlantBlock;
import net.minecraft.world.level.block.entity.DispenserBlockEntity;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate.StructureBlockInfo;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(Substance.MOD_ID)
@PrefixGameTestTemplate(false)
public final class GameplayTests {
    private static final String TEMPLATE = "gameplay_test";
    private static final BlockPos CENTER = new BlockPos(4, 2, 4);

    @GameTest(template = TEMPLATE)
    public static void legacyPipeMigratesAndPreservesSlots(GameTestHelper test) {
        ItemStack pipe = new ItemStack(ModItems.WOODEN_PIPE.get());
        CompoundTag herb = new CompoundTag();
        herb.putByte("Slot", (byte) 4);
        herb.putString("id", "substance:dried_herb_bud");
        herb.putByte("Count", (byte) 7);
        CompoundTag herbTag = new CompoundTag();
        herbTag.putInt("CustomModelData", 12);
        herb.put("tag", herbTag);
        ListTag inventory = new ListTag();
        inventory.add(herb);
        CustomData.update(DataComponents.CUSTOM_DATA, pipe, tag -> {
            tag.put("Inventory", inventory);
            tag.putString("unrelated", "keep");
        });

        var registries = test.getLevel().registryAccess();
        var container = new ItemContainer(pipe, PipeItem.PIPE_INVENTORY_SIZE, registries);
        test.assertTrue(container.getItem(0).isEmpty(), "Migration collapsed empty slots");
        test.assertTrue(container.getItem(4).is(ModItems.DRIED_HERB_BUD.get()), "Migration lost the herb");
        test.assertValueEqual(container.getItem(4).getCount(), 7, "legacy stack count");
        test.assertValueEqual(container.getItem(4).get(DataComponents.CUSTOM_MODEL_DATA).value(), 12, "nested custom model data");
        container.writeContents();

        ItemStack reloaded = ItemStack.parse(registries, pipe.save(registries)).orElseThrow();
        var restored = new ItemContainer(reloaded, PipeItem.PIPE_INVENTORY_SIZE, registries);
        test.assertTrue(restored.getItem(0).isEmpty(), "Round trip collapsed empty slots");
        test.assertTrue(ItemStack.matches(restored.getItem(4), container.getItem(4)), "Round trip changed a nested stack");
        var customData = reloaded.get(DataComponents.CUSTOM_DATA);
        test.assertTrue(customData != null && !customData.contains("Inventory"), "Migration retained duplicate legacy inventory");
        test.assertValueEqual(customData.copyTag().getString("unrelated"), "keep", "unrelated item data");
        test.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void pipeDropsContentsOnlyOnBreak(GameTestHelper test) {
        var level = test.getLevel();
        var carrier = test.spawnWithNoFreeWill(EntityType.ZOMBIE, CENTER);
        ItemStack pipe = new ItemStack(ModItems.WOODEN_PIPE.get());
        var container = new ItemContainer(pipe, PipeItem.PIPE_INVENTORY_SIZE, level.registryAccess());
        container.setItem(2, new ItemStack(ModItems.DRIED_TOBACCO_LEAF.get(), 4));
        test.assertTrue(PipeRegistry.isPipeSmokableItem(ModItems.DRIED_TOBACCO_LEAF.get()), "Pipe ingredient not registered");
        test.assertFalse(PipeRegistry.isPipeSmokableItem(Items.STONE), "Accepted an invalid pipe ingredient");

        pipe.setDamageValue(pipe.getMaxDamage() - 2);
        pipe.hurtAndBreak(1, carrier, EquipmentSlot.MAINHAND);
        test.assertFalse(PipeItem.isEmpty(pipe), "Pipe lost storage on a non-breaking use");
        test.assertItemEntityNotPresent(ModItems.DRIED_TOBACCO_LEAF.get(), CENTER, 2);
        pipe.hurtAndBreak(1, carrier, EquipmentSlot.MAINHAND);

        test.assertTrue(pipe.isEmpty(), "Pipe did not break");
        test.assertItemEntityCountIs(ModItems.DRIED_TOBACCO_LEAF.get(), CENTER, 2, 4);
        test.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void smokeFromOffhandOnlyDamagesThePipe(GameTestHelper test) {
        var player = test.makeMockPlayer(GameType.SURVIVAL);
        var sword = new ItemStack(Items.DIAMOND_SWORD);
        var pipe = new ItemStack(ModItems.WOODEN_PIPE.get());
        var container = new ItemContainer(pipe, PipeItem.PIPE_INVENTORY_SIZE, test.getLevel().registryAccess());
        container.setItem(0, new ItemStack(ModItems.DRIED_TOBACCO_LEAF.get()));
        player.setItemInHand(InteractionHand.MAIN_HAND, sword);
        player.setItemInHand(InteractionHand.OFF_HAND, pipe);

        pipe.use(test.getLevel(), player, InteractionHand.OFF_HAND);
        test.assertTrue(player.isUsingItem() && player.getUsedItemHand() == InteractionHand.OFF_HAND,
                "The pipe did not start smoking in the offhand");
        pipe.onUseTick(test.getLevel(), player, pipe.getUseDuration(player));

        test.assertValueEqual(pipe.getDamageValue(), 1, "offhand pipe damage");
        test.assertValueEqual(sword.getDamageValue(), 0, "main hand damage");
        test.assertFalse(PipeItem.isEmpty(pipe), "The first smoke tick spilled the pipe contents");
        test.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void consumablesKeepDurabilityAndEffectScaling(GameTestHelper test) {
        var level = test.getLevel();
        var player = test.makeMockPlayer(GameType.SURVIVAL);
        var roll = new ItemStack(ModItems.HERBAL_ROLL.get(), 2);
        int duration = roll.getUseDuration(player);
        int durability = Config.gameplay().herbalRollDurability();
        var savedWear = new CompoundTag();
        savedWear.putInt("consumption", durability - 2);
        roll.set(DataComponents.CUSTOM_DATA, CustomData.of(savedWear));
        for (int tick = 0; tick < 2; tick++) {
            roll.getItem().onUseTick(level, player, roll, duration - tick);
        }

        test.assertValueEqual(roll.getCount(), 1, "roll count after durability exhaustion");
        test.assertFalse(roll.isBarVisible(), "Broken roll retained damage on the next roll");
        test.assertLivingEntityHasMobEffect(player, ModEffects.RELAXATION, 0);
        player.removeEffect(ModEffects.WARP);

        var crystals = new ItemStack(ModItems.WHITE_CRYSTALS.get(), 2);
        int crystalDuration = crystals.getUseDuration(player);
        crystals.finishUsingItem(level, player);
        test.assertValueEqual(crystals.getCount(), 1, "crystal count after completing use");
        test.assertLivingEntityHasMobEffect(player, ModEffects.SURGE, 0);
        test.assertValueEqual(player.getEffect(ModEffects.SURGE).getDuration(), crystalDuration * 20, "white crystal Surge duration");
        test.assertValueEqual(player.getEffect(ModEffects.WARP).getDuration(), crystalDuration * 10, "white crystal Warp duration");
        test.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void farmerPicksUpCustomSeedsAndMobsGetSmokingGoal(GameTestHelper test) {
        var villager = test.spawnWithNoFreeWill(EntityType.VILLAGER, CENTER);
        var villagerData = villager.getVillagerData();
        villager.setVillagerData(villagerData.setProfession(net.minecraft.world.entity.npc.VillagerProfession.FARMER));
        test.assertTrue(villager.wantsToPickUp(new ItemStack(ModItems.EPHEDRA_SEEDS.get())), "Farmer rejected ephedra seeds");
        test.assertFalse(villager.wantsToPickUp(new ItemStack(Items.STONE)), "Farmer picked up a non-seed");
        var zombie = test.spawn(EntityType.ZOMBIE, CENTER.east(2));
        test.assertTrue(zombie.goalSelector.getAvailableGoals().stream()
                .anyMatch(goal -> goal.getGoal() instanceof MobUseConsumableGoal), "Zombie lacked a consumable goal");
        test.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void relaxationAndSurgeKeepGameplayHooks(GameTestHelper test) {
        var player = test.makeMockPlayer(GameType.SURVIVAL);
        var spawn = test.absolutePos(CENTER).getCenter();
        player.moveTo(spawn.x, spawn.y + 2, spawn.z);
        var zombie = test.spawnWithNoFreeWill(EntityType.ZOMBIE, CENTER);
        player.addEffect(new MobEffectInstance(ModEffects.RELAXATION, 200));
        zombie.setTarget(player);
        test.assertTrue(zombie.getTarget() == null, "Zombie targeted a relaxed player");
        zombie.hurt(test.getLevel().damageSources().playerAttack(player), 2);
        test.assertFalse(player.hasEffect(ModEffects.RELAXATION), "Attacking retained Relaxation");
        test.assertLivingEntityHasMobEffect(player, MobEffects.DARKNESS, 0);

        player.addEffect(new MobEffectInstance(ModEffects.SURGE, 200));
        test.assertTrue(player.tryToStartFallFlying(), "Surge did not start flight without an elytra");
        player.aiStep();
        test.assertTrue(player.isFallFlying(), "Surge did not sustain flight without an elytra");
        test.assertTrue(ModEffects.SURGE.get().isFlyingWithoutUsableElytra(player), "Rocket boost gate did not recognize Surge-only flight");
        player.setItemSlot(EquipmentSlot.CHEST, new ItemStack(Items.ELYTRA));
        test.assertFalse(ModEffects.SURGE.get().isFlyingWithoutUsableElytra(player), "Rocket boost gate rejected a usable elytra");
        test.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void effectAttributesAndMiningUseGameplayConfig(GameTestHelper test) {
        var player = test.makeMockPlayer(GameType.SURVIVAL);
        var state = Blocks.STONE.defaultBlockState();
        double baseSpeed = player.getAttributeValue(Attributes.MOVEMENT_SPEED);
        float baseDigSpeed = player.getDigSpeed(state, test.absolutePos(CENTER));
        player.addEffect(new MobEffectInstance(ModEffects.KEEN, 200));
        test.assertValueEqual(player.getDigSpeed(state, test.absolutePos(CENTER)),
                baseDigSpeed * Config.gameplay().keenMiningSpeedMultiplier(), "Keen mining speed");

        player.addEffect(new MobEffectInstance(MobEffects.LEVITATION, 200));
        player.addEffect(new MobEffectInstance(ModEffects.SURGE, 200, 1));
        test.assertFalse(player.tryToStartFallFlying(), "Surge took off while levitating");
        double surgeSpeed = baseSpeed * (1.0 + Config.gameplay().surgeMovementSpeedBonus() * 2);
        test.assertValueEqual(player.getAttributeValue(Attributes.MOVEMENT_SPEED), surgeSpeed, "Surge II movement speed");
        ModEffects.SURGE.get().refreshAfterConfigChange(player, 0);
        test.assertValueEqual(player.getAttributeValue(Attributes.MOVEMENT_SPEED),
                baseSpeed * (1.0 + Config.gameplay().surgeMovementSpeedBonus()), "refreshed Surge movement speed");
        player.removeEffect(ModEffects.SURGE);
        test.assertValueEqual(player.getAttributeValue(Attributes.MOVEMENT_SPEED), baseSpeed, "movement speed after Surge");
        test.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void cropsHarvestThroughPlayerAndDispenser(GameTestHelper test) {
        var level = test.getLevel();
        test.setBlock(CENTER.below(), Blocks.DIRT);
        DoublePlantBlock.placeAt(level,
                ModBlocks.LARGE_HERB.get().defaultBlockState().setValue(LargeHerbBlock.AGE, LargeHerbBlock.MAX_AGE),
                test.absolutePos(CENTER), Block.UPDATE_ALL);

        var player = test.makeMockPlayer(GameType.SURVIVAL);
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.SHEARS));
        test.useBlock(CENTER.above(), player);
        test.assertBlockProperty(CENTER, LargeHerbBlock.AGE, LargeHerbBlock.AGE_AFTER_HARVEST);
        test.assertBlockProperty(CENTER.above(), LargeHerbBlock.AGE, LargeHerbBlock.AGE_AFTER_HARVEST);
        test.assertValueEqual(player.getMainHandItem().getDamageValue(), 1, "player shears damage");
        test.assertItemEntityPresent(ModItems.HERB_BUD.get(), CENTER, 2);

        var crop = CENTER.east(2);
        test.setBlock(crop.below(), Blocks.DIRT);
        test.setBlock(crop, ModBlocks.CHILI_CROP.get().defaultBlockState().setValue(ChiliCropBlock.AGE, ChiliCropBlock.MAX_AGE));
        var dispenser = crop.east();
        test.setBlock(dispenser, Blocks.DISPENSER.defaultBlockState().setValue(DispenserBlock.FACING, Direction.WEST));
        DispenserBlockEntity inventory = test.getBlockEntity(dispenser);
        inventory.setItem(0, new ItemStack(Items.SHEARS));
        test.setBlock(dispenser.east(), Blocks.REDSTONE_BLOCK);
        test.succeedWhen(() -> {
            test.assertBlockProperty(crop, ChiliCropBlock.AGE, ChiliCropBlock.AGE_AFTER_HARVEST);
            test.assertValueEqual(inventory.getItem(0).getDamageValue(), 1, "dispenser shears damage");
            test.assertItemEntityPresent(ModItems.CHILI_PEPPER.get(), crop, 2);
        });
    }

    @GameTest(template = TEMPLATE)
    public static void createHarvesterCutsOnlyMatureCrops(GameTestHelper test) {
        if (ModList.get().isLoaded("create")) {
            CreateHarvesterCheck.run(test);
        }
        test.succeed();
    }

    private static final class CreateHarvesterCheck {
        private static void run(GameTestHelper test) {
            var level = test.getLevel();
            var pos = test.absolutePos(CENTER);
            test.setBlock(CENTER.below(), Blocks.DIRT);
            var crop = ModBlocks.LARGE_HERB.get().defaultBlockState();
            var harvester = new HarvesterMovementBehaviour();
            var contraption = new MountedContraption();
            contraption.getStorage().initialize();
            var context = new MovementContext(level, new StructureBlockInfo(BlockPos.ZERO,
                    Blocks.AIR.defaultBlockState(), null), contraption);
            context.position = pos.getCenter();

            test.setBlock(CENTER, crop);
            harvester.visitNewPosition(context, pos);
            test.assertBlockProperty(CENTER, LargeHerbBlock.AGE, 0);
            test.assertItemEntityNotPresent(ModItems.HERB_BUD.get(), CENTER, 2);

            DoublePlantBlock.placeAt(level, crop.setValue(LargeHerbBlock.AGE, LargeHerbBlock.MAX_AGE),
                    pos, Block.UPDATE_ALL);
            harvester.visitNewPosition(context, pos.above());
            test.assertBlockProperty(CENTER, LargeHerbBlock.AGE, LargeHerbBlock.AGE_AFTER_HARVEST);
            test.assertBlockProperty(CENTER.above(), LargeHerbBlock.AGE, LargeHerbBlock.AGE_AFTER_HARVEST);
            test.assertItemEntityPresent(ModItems.HERB_BUD.get(), CENTER, 2);
        }
    }

    @GameTest(template = TEMPLATE)
    public static void stackedDispenserBottlesKeepTheEmptyAndFilledItems(GameTestHelper test) {
        test.setBlock(CENTER.below(), Blocks.SOUL_SAND);
        test.setBlock(CENTER, Blocks.BUBBLE_COLUMN.defaultBlockState().setValue(BubbleColumnBlock.DRAG_DOWN, false));
        var dispenser = CENTER.east();
        test.setBlock(dispenser, Blocks.DISPENSER.defaultBlockState().setValue(DispenserBlock.FACING, Direction.WEST));
        DispenserBlockEntity inventory = test.getBlockEntity(dispenser);
        inventory.setItem(0, new ItemStack(ModItems.GAS_BOTTLE.get(), 2));
        test.setBlock(dispenser.east(), Blocks.REDSTONE_BLOCK);
        test.succeedWhen(() -> {
            test.assertTrue(inventory.getItem(0).is(ModItems.GAS_BOTTLE.get()), "Dispenser replaced a whole stack of empty bottles");
            test.assertValueEqual(inventory.getItem(0).getCount(), 1, "remaining empty bottles");
            test.assertContainerContains(dispenser, ModItems.GAS_BOTTLE_OXYGEN.get());
        });
    }

    @GameTest(template = TEMPLATE)
    public static void trayFillsDriesAndShatters(GameTestHelper test) {
        test.setBlock(CENTER.below(), Blocks.STONE);
        test.setBlock(CENTER, ModTrays.EMPTY_TRAY.get().defaultBlockState().setValue(EmptyTrayBlock.FACING, Direction.EAST));
        var player = test.makeMockPlayer(GameType.SURVIVAL);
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
            test.assertBlockPresent(ModTrays.EMPTY_TRAY.get(), CENTER);
            test.assertBlockProperty(CENTER, EmptyTrayBlock.FACING, Direction.EAST);
            test.assertValueEqual(player.getMainHandItem().getDamageValue(), 1, "shattering tool damage");
            test.assertItemEntityCountIs(ModItems.WHITE_CRYSTALS.get(), CENTER, 2, 1);
            test.succeed();
        });
    }
}
