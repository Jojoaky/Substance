package jojoaky.substance.client.shader;

import com.google.gson.JsonSyntaxException;
import com.mojang.blaze3d.systems.RenderSystem;
import jojoaky.substance.Substance;
import jojoaky.substance.client.mixin.PostChainAccessor;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.EffectInstance;
import net.minecraft.client.renderer.PostChain;
import net.minecraft.client.renderer.PostPass;
import net.minecraft.resources.ResourceLocation;

import java.io.IOException;
import java.util.List;

import static jojoaky.substance.client.shader.PostShaderManager.lazyLoadShaders;

public class PostShader {

    private boolean errorLoading = false;
    private int width;
    private int height;

    public PostShader(ResourceLocation resource) {
        this.resource = resource;
    }

    void reload(boolean enabled) {
        close();
        errorLoading = false;
        if (enabled && !lazyLoadShaders) load(Minecraft.getInstance());
    }

    private final ResourceLocation resource;
    private PostChain postChain = null;

    private void load(Minecraft minecraft) {
        close();
        Substance.LOGGER.info("Loading shader {}", resource);
        try {
            postChain = new PostChain(
                    minecraft.getTextureManager(),
                    minecraft.getResourceManager(),
                    minecraft.getMainRenderTarget(),
                    resource
            );
            resize(minecraft.getMainRenderTarget().width, minecraft.getMainRenderTarget().height);
        } catch (IOException | JsonSyntaxException ex) {
            Substance.LOGGER.error("Unable to load shader '{}': invalid post chain JSON or missing shader resource", resource, ex);
            errorLoading = true;
            postChain = null;
        }
    }

    private void close() {
        if (postChain != null) {
            postChain.close();
            postChain = null;
        }
    }

    public boolean isLoaded() {
        return postChain != null;
    }

    public boolean hasError() {
        return errorLoading;
    }

    public void setGlobalUniformf(String name, float value) {
        if (postChain != null) {
            postChain.setUniform(name, value);
        }
    }

    @SuppressWarnings("resource")
    public void setUniformf(String passName, String name, float value) {
        if (postChain == null) return;

        List<PostPass> passes = ((PostChainAccessor) postChain).substance$getPasses();

        for (PostPass pass : passes) {
            if (!pass.getName().equals(passName)) continue;
            EffectInstance effect = pass.getEffect();
            effect.safeGetUniform(name).set(value);
        }
    }

    protected boolean shouldRender() { return true; }
    protected void onRender(float partialTicks) {}
    protected void update(float partialTicks) {}

    public void render(float partialTicks, float tickDelta) {
        update(partialTicks);

        if (shouldRender()) {
            if (!isLoaded() && !hasError()) {
                load(Minecraft.getInstance());
            }

            if (postChain == null) return;

            var target = Minecraft.getInstance().getMainRenderTarget();
            if (width != target.width || height != target.height) {
                resize(target.width, target.height);
            }

            RenderSystem.disableBlend();
            RenderSystem.disableDepthTest();
            RenderSystem.depthMask(false);

            RenderSystem.resetTextureMatrix();

            onRender(partialTicks);

            postChain.process(tickDelta);
            target.bindWrite(true);

            RenderSystem.depthMask(true);
            RenderSystem.enableDepthTest();
            RenderSystem.enableBlend();
        } else {
            if (lazyLoadShaders) close();
        }
    }

    private void resize(int width, int height) {
        postChain.resize(width, height);
        this.width = width;
        this.height = height;
    }
}
