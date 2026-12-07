package jojoaky.substance.gametest.mixin;

import net.minecraft.gametest.framework.GameTestRegistry;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GameTestRegistry.class)
abstract class GameTestRegistryMixin {
    @Inject(method = "register(Ljava/lang/Class;)V", at = @At("HEAD"), cancellable = true)
    private static void scopeToSubstanceTests(Class<?> testClass, CallbackInfo callback) {
        // Fabric 1.20.1 discovers tests from every dependency in the development run.
        if (!testClass.getName().startsWith("jojoaky.substance.")) {
            callback.cancel();
        }
    }
}
