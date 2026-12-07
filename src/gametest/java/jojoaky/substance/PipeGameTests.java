package jojoaky.substance;

import jojoaky.substance.content.ItemContainer;
import jojoaky.substance.content.pipe.PipeItem;
import jojoaky.substance.content.pipe.PipeRegistry;
import jojoaky.substance.register.ModItems;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public final class PipeGameTests {
    private static final BlockPos CENTER = new BlockPos(4, 2, 4);

    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
    public void savedPipePreservesSlotsAndNestedTags(GameTestHelper test) {
        var pipe = new ItemStack(ModItems.WOODEN_PIPE);
        var herb = new ItemStack(ModItems.DRIED_HERB_BUD, 7);
        herb.getOrCreateTag().putInt("CustomModelData", 12);
        var entry = herb.save(new CompoundTag());
        entry.putByte("Slot", (byte) 4);
        var inventory = new ListTag();
        inventory.add(entry);
        pipe.getOrCreateTag().put("Inventory", inventory);
        pipe.getOrCreateTag().putString("unrelated", "keep");

        var contents = new ItemContainer(pipe, PipeItem.PIPE_INVENTORY_SIZE);
        contents.writeToNbt();
        var reloaded = ItemStack.of(pipe.save(new CompoundTag()));
        var restored = new ItemContainer(reloaded, PipeItem.PIPE_INVENTORY_SIZE);
        test.assertTrue(restored.getItem(0).isEmpty(), "Reading saved contents collapsed empty slots");
        test.assertTrue(ItemStack.matches(herb, restored.getItem(4)), "Saved slot lost its item, count or nested tag");
        test.assertTrue("keep".equals(reloaded.getOrCreateTag().getString("unrelated")), "Unrelated pipe tag was lost");
        test.succeed();
    }

    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
    public void pipeDropsContentsOnlyOnBreak(GameTestHelper test) {
        var carrier = test.spawnWithNoFreeWill(EntityType.ZOMBIE, CENTER);
        var pipe = new ItemStack(ModItems.WOODEN_PIPE);
        var contents = new ItemContainer(pipe, PipeItem.PIPE_INVENTORY_SIZE);
        contents.setItem(2, new ItemStack(ModItems.DRIED_TOBACCO_LEAF, 4));
        test.assertTrue(PipeRegistry.isPipeSmokableItem(ModItems.DRIED_TOBACCO_LEAF), "Tobacco was not registered");
        test.assertFalse(PipeRegistry.isPipeSmokableItem(Items.STONE), "Stone was accepted as an ingredient");

        pipe.setDamageValue(pipe.getMaxDamage() - 2);
        pipe.hurtAndBreak(1, carrier, entity -> entity.broadcastBreakEvent(InteractionHand.MAIN_HAND));
        test.assertFalse(new ItemContainer(pipe, PipeItem.PIPE_INVENTORY_SIZE).isEmpty(), "Pipe lost storage on a non-breaking use");
        test.assertItemEntityNotPresent(ModItems.DRIED_TOBACCO_LEAF, CENTER, 2);

        pipe.hurtAndBreak(1, carrier, entity -> entity.broadcastBreakEvent(InteractionHand.MAIN_HAND));
        test.assertTrue(pipe.isEmpty(), "Pipe did not break");
        test.assertItemEntityCountIs(ModItems.DRIED_TOBACCO_LEAF, CENTER, 2, 4);
        test.succeed();
    }

    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
    public void smokingOffhandDamagesThePipe(GameTestHelper test) {
        var player = test.makeMockSurvivalPlayer();
        var sword = new ItemStack(Items.DIAMOND_SWORD);
        var pipe = new ItemStack(ModItems.WOODEN_PIPE);
        new ItemContainer(pipe, PipeItem.PIPE_INVENTORY_SIZE).setItem(0, new ItemStack(ModItems.DRIED_TOBACCO_LEAF));
        player.setItemInHand(InteractionHand.MAIN_HAND, sword);
        player.setItemInHand(InteractionHand.OFF_HAND, pipe);

        pipe.use(test.getLevel(), player, InteractionHand.OFF_HAND);
        test.assertTrue(player.isUsingItem() && player.getUsedItemHand() == InteractionHand.OFF_HAND,
                "The pipe did not start smoking in the offhand");
        pipe.getItem().onUseTick(test.getLevel(), player, pipe, pipe.getUseDuration());
        test.assertTrue(pipe.getDamageValue() == 1, "The active pipe did not take one point of damage");
        test.assertTrue(sword.getDamageValue() == 0, "The main hand item took damage");
        test.assertFalse(new ItemContainer(pipe, PipeItem.PIPE_INVENTORY_SIZE).isEmpty(), "The first smoke tick spilled the pipe contents");
        test.succeed();
    }
}
