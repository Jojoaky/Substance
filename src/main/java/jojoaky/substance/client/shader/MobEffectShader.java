package jojoaky.substance.client.shader;

import jojoaky.substance.Config;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.player.Player;

public class MobEffectShader extends PostShader {
    private static final float FADE_IN_TICKS = 120.0f;
    private static final float FADE_OUT_TICKS = 80.0f;

    private final Holder<MobEffect> effect;
    private float lastTick;
    private float intensity;
    private float lastShaderTime;

    public MobEffectShader(Holder<MobEffect> effect, ResourceLocation resource) {
        super(resource);
        this.effect = effect;
    }

    public float getIntensity() {
        return intensity * Config.get().visualEffectStrength;
    }

    @Override
    protected void onRender(float partialTick) {
        Minecraft minecraft = Minecraft.getInstance();
        float time = Util.getMillis() / 1000.0f;
        setGlobalUniformf("ShaderGameTime", time);
        setGlobalUniformf("FrameTime", time - lastShaderTime);
        setGlobalUniformf("Intensity", getIntensity());
        setGlobalUniformf("NauseatingIntensity", getIntensity()
                * minecraft.options.screenEffectScale().get().floatValue());
        lastShaderTime = time;
    }

    @Override
    protected void update(float partialTick) {
        Player player = Minecraft.getInstance().player;
        if (player == null) {
            intensity = 0;
            lastTick = 0;
            return;
        }
        MobEffectInstance active = player.getEffect(effect);
        if (active == null) {
            intensity = 0;
            lastTick = 0;
            return;
        }
        float now = player.tickCount + partialTick;
        if (lastTick == 0) lastTick = now;
        float delta = Mth.clamp(now - lastTick, 0.0001f, 1f);
        float multiplier = (float) Math.pow(active.getAmplifier() + 1.0f, 0.6f);
        boolean fadingOut = active.getDuration() >= 0 && active.getDuration() < FADE_OUT_TICKS;
        intensity += (fadingOut ? -delta / FADE_OUT_TICKS : delta / FADE_IN_TICKS) * multiplier;
        intensity = Mth.clamp(intensity, 0, multiplier);
        lastTick = now;
    }

    @Override
    protected boolean shouldRender() {
        Player player = Minecraft.getInstance().player;
        return player != null && player.hasEffect(effect);
    }
}
