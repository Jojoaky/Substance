package jojoaky.substance.client.shader;

import com.google.gson.JsonSyntaxException;
import com.mojang.blaze3d.systems.RenderSystem;
import jojoaky.substance.Substance;
import jojoaky.substance.mixin.PostChainAccessor;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.PostChain;
import net.minecraft.client.renderer.PostPass;
import net.minecraft.resources.ResourceLocation;

import java.io.IOException;

public class PostShader {
    private final ResourceLocation resource;
    private PostChain postChain;
    private boolean errorLoading;
    private int width;
    private int height;

    public PostShader(ResourceLocation resource) {
        this.resource = resource;
    }

    public void init() {
        close();
        errorLoading = false;
    }

    private void load() {
        Minecraft minecraft = Minecraft.getInstance();
        try {
            postChain = new PostChain(minecraft.getTextureManager(), minecraft.getResourceManager(),
                    minecraft.getMainRenderTarget(), resource);
            width = minecraft.getMainRenderTarget().width;
            height = minecraft.getMainRenderTarget().height;
            postChain.resize(width, height);
        } catch (IOException | JsonSyntaxException ex) {
            Substance.LOGGER.error("Unable to load shader {}", resource, ex);
            postChain = null;
            errorLoading = true;
        }
    }

    private void close() {
        if (postChain != null) postChain.close();
        postChain = null;
    }

    public void setGlobalUniformf(String name, float value) {
        if (postChain == null) return;
        for (PostPass pass : ((PostChainAccessor) postChain).substance$getPasses()) {
            pass.getEffect().safeGetUniform(name).set(value);
        }
    }

    public void setUniformf(String passName, String name, float value) {
        if (postChain == null) return;
        for (PostPass pass : ((PostChainAccessor) postChain).substance$getPasses()) {
            if (pass.getName().equals(passName)) {
                pass.getEffect().safeGetUniform(name).set(value);
            }
        }
    }

    protected boolean shouldRender() { return true; }
    protected void onRender(float partialTick) {}
    protected void update(float partialTick) {}

    public void render(float partialTick) {
        update(partialTick);
        if (!shouldRender()) return;
        if (postChain == null && !errorLoading) load();
        if (postChain == null) return;

        Minecraft minecraft = Minecraft.getInstance();
        if (width != minecraft.getMainRenderTarget().width || height != minecraft.getMainRenderTarget().height) {
            width = minecraft.getMainRenderTarget().width;
            height = minecraft.getMainRenderTarget().height;
            postChain.resize(width, height);
        }

        RenderSystem.disableBlend();
        RenderSystem.disableDepthTest();
        RenderSystem.depthMask(false);
        RenderSystem.resetTextureMatrix();
        onRender(partialTick);
        postChain.process(partialTick);
        RenderSystem.depthMask(true);
        RenderSystem.enableDepthTest();
        RenderSystem.enableBlend();
    }
}
