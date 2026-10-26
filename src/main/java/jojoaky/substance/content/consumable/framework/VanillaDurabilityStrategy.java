package jojoaky.substance.content.consumable.framework;

import net.minecraft.stats.Stats;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class VanillaDurabilityStrategy implements DurabilityStrategy {

    @Override
    public void onConsumeTick(ConsumableItem item, ItemStack stack, Level level, LivingEntity entity, int useDuration) {
        if (!level.isClientSide) {
            if (stack.getDamageValue() + 1 >= stack.getMaxDamage()) {
                item.stopConsuming(stack, level, entity, useDuration);
            }
            // Damage the hand that is using the item; a pipe smoked from the offhand must not wear down the main hand.
            stack.hurtAndBreak(1, entity, LivingEntity.getSlotForHand(entity.getUsedItemHand()));
        }
    }

    @Override
    public void onStopConsuming(ConsumableItem item, ItemStack stack, Level level, LivingEntity entity, int useDuration) {
        if (entity instanceof Player player) {
            player.awardStat(Stats.ITEM_USED.get(item));
        }
    }
}
