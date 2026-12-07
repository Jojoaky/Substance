package jojoaky.substance;

import com.mojang.authlib.GameProfile;
import jojoaky.substance.content.flask.ModFlasks;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;

import java.util.UUID;

public final class FlaskGameTests {
    private static final BlockPos SOURCE = new BlockPos(2, 1, 2);

    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
    public void returnsFilledFlaskWhenUsingLastEmptyFlask(GameTestHelper test) {
        var player = test.makeMockSurvivalPlayer();
        aimAtSource(test, player);
        var input = new ItemStack(ModFlasks.EMPTY_FLASK);
        player.setItemInHand(InteractionHand.MAIN_HAND, input);

        var result = input.use(test.getLevel(), player, InteractionHand.MAIN_HAND);
        test.assertTrue(result.getObject().is(ModFlasks.WATER_FLASK), "Item use did not return the filled replacement");
        test.assertTrue(result.getResult().consumesAction(), "Filling a flask did not consume the interaction");
        test.assertBlockPresent(Blocks.WATER, SOURCE);
        test.succeed();
    }

    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
    public void stackedFlasksFillOneFromOffhand(GameTestHelper test) {
        var player = test.makeMockSurvivalPlayer();
        aimAtSource(test, player);
        var input = new ItemStack(ModFlasks.EMPTY_FLASK, 3);
        player.setItemInHand(InteractionHand.OFF_HAND, input);

        var result = input.use(test.getLevel(), player, InteractionHand.OFF_HAND);
        test.assertTrue(result.getObject().is(ModFlasks.EMPTY_FLASK) && result.getObject().getCount() == 2,
                "Filling from a stack must leave two empties");
        test.assertTrue(player.getInventory().countItem(ModFlasks.WATER_FLASK) == 1, "Inventory did not receive one filled flask");
        test.assertTrue(result.getResult().consumesAction(), "Filling a flask did not consume the interaction");
        test.succeed();
    }

    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
    public void fullInventoryDropsFilledFlask(GameTestHelper test) {
        var level = test.getLevel();
        var player = new ServerPlayer(level.getServer(), level, new GameProfile(UUID.randomUUID(), "flask-tester"));
        aimAtSource(test, player);
        player.getInventory().items.replaceAll(stack -> new ItemStack(Items.STONE, 64));
        var input = new ItemStack(ModFlasks.EMPTY_FLASK, 2);
        player.setItemInHand(InteractionHand.MAIN_HAND, input);

        var result = input.use(level, player, InteractionHand.MAIN_HAND);
        test.assertTrue(result.getObject().is(ModFlasks.EMPTY_FLASK) && result.getObject().getCount() == 1,
                "One empty flask must remain");
        test.assertItemEntityCountIs(ModFlasks.WATER_FLASK, SOURCE.above(2), 3, 1);
        test.succeed();
    }

    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
    public void creativeFillsWithoutConsumingOrDuplicating(GameTestHelper test) {
        var player = test.makeMockPlayer();
        player.getAbilities().instabuild = true;
        aimAtSource(test, player);
        var input = new ItemStack(ModFlasks.EMPTY_FLASK, 2);
        player.setItemInHand(InteractionHand.MAIN_HAND, input);

        for (int attempt = 0; attempt < 2; attempt++) {
            var result = input.use(test.getLevel(), player, InteractionHand.MAIN_HAND);
            test.assertTrue(result.getObject() == input && input.getCount() == 2, "Creative filling changed the held stack");
        }
        test.assertTrue(player.getInventory().countItem(ModFlasks.WATER_FLASK) == 1, "Creative filling duplicated or lost the output");
        test.succeed();
    }

    private static void aimAtSource(GameTestHelper test, Player player) {
        test.setBlock(SOURCE, Blocks.WATER);
        var position = test.absolutePos(SOURCE);
        player.setPos(position.getX() + 0.5, position.getY() + 1.0, position.getZ() + 0.5);
        player.setXRot(90);
    }
}
