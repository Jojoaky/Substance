package jojoaky.substance.client.shaders;

import jojoaky.substance.Config;
import jojoaky.substance.Substance;
import jojoaky.substance.client.shader.MobEffectShader;
import jojoaky.substance.register.ModEffects;
import net.minecraft.util.Mth;

public class HallucinationShader extends MobEffectShader {
    public HallucinationShader() {
        super(ModEffects.HALLUCINATION, Substance.resource("shaders/post/hallucination.json"));
    }

    @Override
    public float getIntensity() {
        return super.getIntensity() * Mth.clamp(Config.get().hallucinationVisualStrength, 0.0f, 2.0f);
    }

    @Override
    protected boolean shouldRender() {
        return Config.get().enableHallucinationVisuals && super.shouldRender();
    }

    @Override
    protected void onRender(float partialTicks) {
        super.onRender(partialTicks);
    }
}
