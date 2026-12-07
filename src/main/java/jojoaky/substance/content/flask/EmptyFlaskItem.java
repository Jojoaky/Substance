package jojoaky.substance.content.flask;

import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

import java.util.Set;

public class EmptyFlaskItem extends FlaskItem {
    public EmptyFlaskItem(Properties settings) {
        super(settings);
    }

    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);

        BlockHitResult blockHitResult = getPlayerPOVHitResult(level, player, ClipContext.Fluid.SOURCE_ONLY);
        if (blockHitResult.getType() != HitResult.Type.BLOCK) {
            return InteractionResultHolder.pass(stack);
        }

        BlockPos blockPos = blockHitResult.getBlockPos();

        if (level.getFluidState(blockPos).is(FluidTags.WATER)) {
            level.playSound(player, player.getX(), player.getY(), player.getZ(), SoundEvents.BOTTLE_FILL, SoundSource.NEUTRAL, 1.0F, 1.0F);
            level.gameEvent(player, GameEvent.FLUID_PICKUP, blockPos);

            player.awardStat(Stats.ITEM_USED.get(this));

            ItemStack filled = stack;
            if (!player.getAbilities().instabuild || !player.getInventory().hasAnyOf(Set.of(ModFlasks.WATER_FLASK))) {
                filled = ItemUtils.createFilledResult(stack, player, new ItemStack(ModFlasks.WATER_FLASK));
            }
            return InteractionResultHolder.sidedSuccess(filled, level.isClientSide());
        }

        return InteractionResultHolder.pass(stack);
    }
}