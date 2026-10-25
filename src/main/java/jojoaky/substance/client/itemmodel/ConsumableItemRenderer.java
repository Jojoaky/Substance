package jojoaky.substance.client.itemmodel;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import jojoaky.substance.Substance;
import jojoaky.substance.content.pipe.PipeItem;
import jojoaky.substance.util.ItemContainer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderDispatcher;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

/** Selects the Fabric models by display context and pipe contents. */
public final class ConsumableItemRenderer extends BlockEntityWithoutLevelRenderer {
    public ConsumableItemRenderer(BlockEntityRenderDispatcher dispatcher, EntityModelSet models) {
        super(dispatcher, models);
    }

    @Override
    public void renderByItem(ItemStack stack, ItemDisplayContext context, PoseStack poses,
                             MultiBufferSource buffers, int light, int overlay) {
        Item item = stack.getItem();
        boolean equipped = context == ItemDisplayContext.THIRD_PERSON_LEFT_HAND
                || context == ItemDisplayContext.THIRD_PERSON_RIGHT_HAND
                || context == ItemDisplayContext.HEAD;
        String suffix = equipped ? "_equipped" : "_flat";
        if (item instanceof PipeItem && !new ItemContainer(stack, PipeItem.PIPE_INVENTORY_SIZE).isEmpty()) {
            suffix += "_lit";
        }

        ResourceLocation id = Substance.resource("item/" + BuiltInRegistries.ITEM.getKey(item).getPath() + suffix);
        BakedModel model = Minecraft.getInstance().getModelManager()
                .getModel(ModelResourceLocation.standalone(id));
        poses.pushPose();
        try {
            poses.translate(0.5, 0.5, 0.5);
            model = model.applyTransform(context, poses, false);
            poses.translate(-0.5, -0.5, -0.5);

            ItemRenderer renderer = Minecraft.getInstance().getItemRenderer();
            for (BakedModel pass : model.getRenderPasses(stack, true)) {
                for (var renderType : pass.getRenderTypes(stack, true)) {
                    VertexConsumer vertices = ItemRenderer.getFoilBufferDirect(
                            buffers, renderType, true, stack.hasFoil());
                    renderer.renderModelLists(pass, stack, light, overlay, poses, vertices);
                }
            }
        } finally {
            poses.popPose();
        }
    }
}
