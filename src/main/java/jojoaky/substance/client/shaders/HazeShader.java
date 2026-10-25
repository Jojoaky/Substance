package jojoaky.substance.client.shaders;

import jojoaky.substance.Substance;
import jojoaky.substance.client.shader.MobEffectShader;
import jojoaky.substance.register.ModEffects;

public final class HazeShader extends MobEffectShader {
    public HazeShader() {
        super(ModEffects.HAZE, Substance.resource("shaders/post/haze.json"));
    }
}
