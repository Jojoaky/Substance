package jojoaky.substance.client.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import jojoaky.substance.register.ModEffects;
import net.minecraft.client.player.LocalPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(LocalPlayer.class)
public abstract class LocalPlayerMixin {
    // Let Player.tryToStartFallFlying decide whether Surge can start gliding.
    @ModifyExpressionValue(
            method = "aiStep",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/world/item/ItemStack;canElytraFly(Lnet/minecraft/world/entity/LivingEntity;)Z")
    )
    private boolean allowSurgeTakeoff(boolean chestItemCanFly) {
        return chestItemCanFly || ((LocalPlayer) (Object) this).hasEffect(ModEffects.SURGE);
    }
}
