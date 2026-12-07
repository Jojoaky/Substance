package jojoaky.substance.content.consumable.framework;

import com.mojang.serialization.Codec;
import jojoaky.substance.Substance;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.stats.Stats;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.item.component.CustomData;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.List;
import java.util.function.ToIntFunction;

public class ConsumptionDurabilityStrategy implements DurabilityStrategy {
    public static final DeferredRegister.DataComponents COMPONENTS =
            DeferredRegister.createDataComponents(Registries.DATA_COMPONENT_TYPE, Substance.MOD_ID);

    private static final DeferredHolder<DataComponentType<?>, DataComponentType<Integer>> CONSUMPTION =
            COMPONENTS.registerComponentType("consumption", builder -> builder
                    .persistent(Codec.intRange(0, Integer.MAX_VALUE))
                    .networkSynchronized(ByteBufCodecs.VAR_INT));

    private static final String DAMAGE_KEY = "consumption";
    private final ToIntFunction<ItemStack> maxDurabilityProvider;

    public ConsumptionDurabilityStrategy(ToIntFunction<ItemStack> maxDurabilityProvider) {
        this.maxDurabilityProvider = maxDurabilityProvider;
    }

    @Override
    public Item.Properties configureProperties(Item.Properties properties) {
        return properties;
    }

    @Override
    public void onConsumeTick(ConsumableItem item, ItemStack stack, Level level, LivingEntity entity, int useDuration) {
        if (level.isClientSide) return;

        if (!(entity instanceof Player player) || player.isCreative()) return;

        if (isUnbreakable(stack)) return;

        int maxDurability = getConsumeDurability(stack);

        int nextDamage = getCustomDamage(stack) + 1;
        if (nextDamage >= maxDurability) {
            item.onConsumptionBreak(stack, level, entity);
            item.stopConsuming(stack, level, entity, useDuration);
            stack.shrink(1);
            if (!stack.isEmpty()) {
                clearDurability(stack);
            }
        } else {
            setCustomDamage(stack, nextDamage, maxDurability);
        }
    }

    @Override
    public void onStopConsuming(ConsumableItem item, ItemStack stack, Level level, LivingEntity entity, int useDuration) {
        if (entity instanceof Player player) {
            player.awardStat(Stats.ITEM_USED.get(item));
        }
    }

    @Override
    public Boolean isBarVisible(ItemStack stack) {
        // Hide durability bar if item is unbreakable
        if (isUnbreakable(stack)) return false;
        return getCustomDamage(stack) > 0;
    }

    @Override
    public Integer getBarWidth(ItemStack stack) {
        return Math.round(13.0F - (float) getCustomDamage(stack) * 13.0F / (float) getConsumeDurability(stack));
    }

    @Override
    public Integer getBarColor(ItemStack stack) {
        float hue = Math.max(0.0F, (float) (getConsumeDurability(stack) - getCustomDamage(stack)) / (float) getConsumeDurability(stack));
        return Mth.hsvToRgb(hue / 3.0F, 1.0F, 1.0F);
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> tooltipComponents, TooltipFlag isAdvanced) {
        if (isAdvanced.isAdvanced()) {
            if (getCustomDamage(stack) > 0) {
                tooltipComponents.add(Component.translatable(
                        "item.substance.consumption",
                        getConsumeDurability(stack) - getCustomDamage(stack),
                        getConsumeDurability(stack)
                ));
            }
        }
    }

    @Override
    public boolean ignoreComponentChangesForReequip() {
        return true;
    }

    private boolean isUnbreakable(ItemStack stack) {
        return stack.has(DataComponents.UNBREAKABLE);
    }

    private int getConsumeDurability(ItemStack stack) {
        return Math.max(1, maxDurabilityProvider.applyAsInt(stack));
    }

    private int getCustomDamage(ItemStack stack) {
        Integer damage = stack.get(CONSUMPTION.get());
        if (damage != null) {
            return damage;
        }
        CustomData legacy = stack.get(DataComponents.CUSTOM_DATA);
        return legacy != null ? legacy.copyTag().getInt(DAMAGE_KEY) : 0;
    }

    private void setCustomDamage(ItemStack stack, int damage, int maxDurability) {
        stack.set(CONSUMPTION.get(), Mth.clamp(damage, 0, maxDurability));
        clearLegacyDurability(stack);
    }

    private void clearDurability(ItemStack stack) {
        stack.remove(CONSUMPTION.get());
        clearLegacyDurability(stack);
    }

    private void clearLegacyDurability(ItemStack stack) {
        CustomData legacy = stack.get(DataComponents.CUSTOM_DATA);
        if (legacy != null && legacy.contains(DAMAGE_KEY)) {
            CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> tag.remove(DAMAGE_KEY));
        }
    }
}
