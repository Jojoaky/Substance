package jojoaky.substance.client.shaders;

import jojoaky.substance.Substance;
import jojoaky.substance.client.shader.MobEffectShader;
import jojoaky.substance.register.ModEffects;

public final class KeenShader extends MobEffectShader {
    public KeenShader() {
        super(ModEffects.KEEN, Substance.resource("shaders/post/keen.json"));
    }
}
