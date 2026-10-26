package jojoaky.substance.mixin;

import jojoaky.substance.register.ModEffects;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(LocalPlayer.class)
public abstract class LocalPlayerMixin {
    /**
     * NeoForge's client only tries to start gliding when the chest item can fly, so Surge would never take off.
     * Fabric API skipped this check and left the decision to {@link Player#tryToStartFallFlying()}.
     */
    @Redirect(
            method = "aiStep",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/item/ItemStack;canElytraFly(Lnet/minecraft/world/entity/LivingEntity;)Z"
            )
    )
    private boolean substance$allowSurgeTakeoff(ItemStack chest, LivingEntity entity) {
        return ModEffects.SURGE.get().useAsElytra((Player) entity, chest).canElytraFly(entity);
    }
}
