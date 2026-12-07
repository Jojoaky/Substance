package jojoaky.substance.client.visual;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Camera;
import net.minecraft.client.renderer.MultiBufferSource;

public record TripRenderContext(PoseStack matrixStack, MultiBufferSource consumers, Camera camera, float tickDelta) {
}
