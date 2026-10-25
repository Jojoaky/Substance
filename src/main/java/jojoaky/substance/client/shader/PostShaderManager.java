package jojoaky.substance.client.shader;

import jojoaky.substance.Config;
import jojoaky.substance.Substance;
import jojoaky.substance.client.shaders.*;
import net.minecraft.client.Minecraft;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import net.neoforged.neoforge.client.event.RegisterClientReloadListenersEvent;
import net.neoforged.neoforge.client.event.RenderFrameEvent;
import net.neoforged.neoforge.common.NeoForge;

import java.util.List;

public final class PostShaderManager {
    private static final List<PostShader> SHADERS = List.of(
            new DreadShader(), new HallucinationShader(), new HazeShader(),
            new KeenShader(), new RelaxationShader(), new SurgeShader(), new WarpShader());

    private PostShaderManager() {}

    public static void registerReloadListener(RegisterClientReloadListenersEvent event) {
        event.registerReloadListener((ResourceManagerReloadListener) manager -> {
            for (PostShader shader : SHADERS) shader.init();
        });
    }

    public static void init() {
        NeoForge.EVENT_BUS.addListener(PostShaderManager::render);
    }

    private static void render(RenderFrameEvent.Post event) {
        Minecraft minecraft = Minecraft.getInstance();
        if (!Config.get().enableShaderEffects || minecraft.level == null) return;
        if (!Config.get().visualEffectsInMenus && minecraft.screen != null) return;
        float partialTick = event.getPartialTick().getGameTimeDeltaPartialTick(true);
        for (PostShader shader : SHADERS) shader.render(partialTick);
    }
}
