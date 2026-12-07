package jojoaky.substance.client.mixin;

import jojoaky.substance.Config;
import jojoaky.substance.client.shader.PostShaderManager;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.renderer.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GameRenderer.class)
public abstract class GameRendererMixin {
    @Inject(method = "render", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/LevelRenderer;doEntityOutline()V"))
    private void renderShaders(DeltaTracker deltaTracker, boolean renderLevel, CallbackInfo ci) {
        if (Config.get().enableShaderEffects && !Config.get().visualEffectsInMenus) {
            PostShaderManager.renderShaders(deltaTracker);
        }
    }
}
