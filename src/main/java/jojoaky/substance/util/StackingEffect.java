package jojoaky.substance.util;

import net.minecraft.core.Holder;
import net.minecraft.world.effect.MobEffect;

public record StackingEffect(Holder<MobEffect> effect, int durationMultiplier, int durationPerAmplifier, int maxAmplifier) {
}
