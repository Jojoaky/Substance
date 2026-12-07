package jojoaky.substance.client.shaders;

import jojoaky.substance.Config;
import jojoaky.substance.Substance;
import jojoaky.substance.client.shader.MobEffectShader;
import jojoaky.substance.register.ModEffects;
import net.minecraft.util.Mth;

public class DreadShader extends MobEffectShader {
    public DreadShader() {
        super(ModEffects.DREAD, Substance.resource("shaders/post/dread.json"));
    }

    @Override
    public float getIntensity() {
        return super.getIntensity() * Mth.clamp(Config.get().dreadVisualStrength, 0.0f, 2.0f);
    }

    @Override
    protected boolean shouldRender() {
        return Config.get().enableDreadVisuals && super.shouldRender();
    }

    @Override
    protected void onRender(float partialTicks) {
        super.onRender(partialTicks);
    }
}
