package jojoaky.substance.client.shaders;

import jojoaky.substance.Substance;
import jojoaky.substance.client.shader.MobEffectShader;
import jojoaky.substance.register.ModEffects;

public final class WarpShader extends MobEffectShader {
    public WarpShader() {
        super(ModEffects.WARP, Substance.resource("shaders/post/warp.json"));
    }
}
