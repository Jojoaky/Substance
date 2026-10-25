package jojoaky.substance.client.shaders;

import jojoaky.substance.Substance;
import jojoaky.substance.client.shader.MobEffectShader;
import jojoaky.substance.register.ModEffects;
import net.minecraft.util.Mth;

public final class RelaxationShader extends MobEffectShader {
    public RelaxationShader() {
        super(ModEffects.RELAXATION, Substance.resource("shaders/post/relaxation.json"));
    }

    @Override
    protected void onRender(float partialTick) {
        super.onRender(partialTick);
        setUniformf("minecraft:blur", "Radius", Math.round(Mth.clamp(getIntensity(), 0, 4)));
    }
}
