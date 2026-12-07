package jojoaky.substance.client.visual;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.entity.LivingEntity;

final class TripVisualRenderer {
    private static LivingEntity renderingEntity;

    private TripVisualRenderer() {
    }

    static boolean isRendering(LivingEntity entity) {
        return renderingEntity == entity;
    }

    static void renderEntity(
            TripRenderContext context,
            Minecraft minecraft,
            PoseStack pose,
            LivingEntity entity,
            float alpha
    ) {
        renderingEntity = entity;
        try {
            MultiBufferSource faded = type -> new AlphaConsumer(context.consumers().getBuffer(type), alpha);
            minecraft.getEntityRenderDispatcher().getRenderer(entity).render(
                    entity,
                    entity.getYRot(),
                    context.tickDelta(),
                    pose,
                    faded,
                    minecraft.getEntityRenderDispatcher().getPackedLightCoords(entity, context.tickDelta())
            );
        } finally {
            renderingEntity = null;
        }
    }

    static MultiBufferSource alphaBuffers(TripRenderContext context, float alpha) {
        return type -> new AlphaConsumer(context.consumers().getBuffer(type), alpha);
    }

    private record AlphaConsumer(VertexConsumer delegate, float alpha) implements VertexConsumer {
        @Override
        public VertexConsumer addVertex(float x, float y, float z) {
            delegate.addVertex(x, y, z);
            return this;
        }

        @Override
        public VertexConsumer setColor(int r, int g, int b, int a) {
            delegate.setColor(r, g, b, (int) (a * alpha));
            return this;
        }

        @Override
        public VertexConsumer setUv(float u, float v) {
            delegate.setUv(u, v);
            return this;
        }

        @Override
        public VertexConsumer setUv1(int u, int v) {
            delegate.setUv1(u, v);
            return this;
        }

        @Override
        public VertexConsumer setUv2(int u, int v) {
            delegate.setUv2(u, v);
            return this;
        }

        @Override
        public VertexConsumer setNormal(float x, float y, float z) {
            delegate.setNormal(x, y, z);
            return this;
        }
    }
}
