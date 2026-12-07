package jojoaky.substance.client.shader;

import jojoaky.substance.Config;
import jojoaky.substance.client.shaders.DreadShader;
import jojoaky.substance.client.shaders.HallucinationShader;
import jojoaky.substance.client.shaders.HazeShader;
import jojoaky.substance.client.shaders.KeenShader;
import jojoaky.substance.client.shaders.RelaxationShader;
import jojoaky.substance.client.shaders.SurgeShader;
import jojoaky.substance.client.shaders.WarpShader;
import net.minecraft.client.DeltaTracker;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import net.neoforged.neoforge.client.event.RegisterClientReloadListenersEvent;
import net.neoforged.neoforge.client.event.RenderFrameEvent;

import java.util.List;

public final class PostShaderManager {
    public static boolean lazyLoadShaders = false;

    private static final List<PostShader> SHADERS = List.of(
            new DreadShader(), new HallucinationShader(), new HazeShader(), new KeenShader(),
            new RelaxationShader(), new SurgeShader(), new WarpShader()
    );

    private PostShaderManager() {
    }

    public static void registerReloadListener(RegisterClientReloadListenersEvent event) {
        event.registerReloadListener((ResourceManagerReloadListener) manager -> {
            for (PostShader shader : SHADERS) {
                shader.reload(Config.get().enableShaderEffects);
            }
        });
    }

    public static void renderShaders(DeltaTracker deltaTracker) {
        float partialTick = deltaTracker.getGameTimeDeltaPartialTick(false);
        float tickDelta = deltaTracker.getGameTimeDeltaTicks();
        for (PostShader shader : SHADERS) {
            shader.render(partialTick, tickDelta);
        }
    }

    public static void renderAfterFrame(RenderFrameEvent.Post event) {
        if (Config.get().enableShaderEffects && Config.get().visualEffectsInMenus) {
            renderShaders(event.getPartialTick());
        }
    }
}
