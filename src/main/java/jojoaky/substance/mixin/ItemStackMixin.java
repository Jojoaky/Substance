package jojoaky.substance.mixin;

import jojoaky.substance.content.consumable.framework.DynamicDurabilityItem;
import jojoaky.substance.content.pipe.PipeItem;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;

import java.util.function.Consumer;

@Mixin(ItemStack.class)
public abstract class ItemStackMixin {
    @Inject(
            method = "hurtAndBreak(ILnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/entity/LivingEntity;Ljava/util/function/Consumer;)V",
            at = @At("HEAD")
    )
    private <T extends LivingEntity> void onPipeItemBreak(
            int amount,
            ServerLevel level,
            @Nullable LivingEntity entity,
            Consumer<Item> onBreak,
            CallbackInfo ci
    ) {
        ItemStack stack = (ItemStack)(Object) this;

        if (entity == null) return;

        // Only spill the contents when this damage actually breaks the pipe.
        if (stack.getItem() instanceof PipeItem
                && stack.getDamageValue() + amount >= stack.getMaxDamage()) {
            PipeItem.dropContents(stack, entity.level(), entity.position());
        }
    }

    @Inject(
            method = "getMaxDamage",
            at = @At("HEAD"),
            cancellable = true
    )
    private void substance$getMaxDamage(CallbackInfoReturnable<Integer> cir) {
        ItemStack self = (ItemStack) (Object) this;

        if (self.getItem() instanceof DynamicDurabilityItem item) {
            cir.setReturnValue(item.getMaxDamage(self));
        }
    }
}