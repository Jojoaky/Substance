package jojoaky.substance.client.visual;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;

/** The render values used by trip visuals, supplied by NeoForge's level stage event. */
record TripRenderContext(RenderLevelStageEvent event) {
    PoseStack matrixStack() { return event.getPoseStack(); }
    Camera camera() { return event.getCamera(); }
    float tickDelta() { return event.getPartialTick().getGameTimeDeltaPartialTick(true); }
    MultiBufferSource consumers() { return Minecraft.getInstance().renderBuffers().bufferSource(); }
}
