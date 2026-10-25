package jojoaky.substance.client.shaders;

import jojoaky.substance.Substance;
import jojoaky.substance.client.shader.MobEffectShader;
import jojoaky.substance.register.ModEffects;

public final class SurgeShader extends MobEffectShader {
    public SurgeShader() {
        super(ModEffects.SURGE, Substance.resource("shaders/post/surge.json"));
    }
}
