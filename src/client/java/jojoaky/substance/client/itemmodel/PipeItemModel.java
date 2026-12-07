package jojoaky.substance.client.itemmodel;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import jojoaky.substance.Substance;
import jojoaky.substance.content.pipe.PipeItem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;

import java.util.Collection;
import java.util.List;

import static net.minecraft.world.item.ItemDisplayContext.*;

public final class PipeItemModel implements IClientItemExtensions {

    private final ModelResourceLocation flatModel;
    private final ModelResourceLocation equippedModel;
    private final ModelResourceLocation flatLitModel;
    private final ModelResourceLocation equippedLitModel;
    private final Collection<ItemDisplayContext> supportedContexts;

    private PipeItemModel(String name, Collection<ItemDisplayContext> contexts) {
        this.supportedContexts = contexts;

        var base = Substance.resource("item/" + name);
        this.flatModel = ModelResourceLocation.standalone(base.withSuffix("_flat"));
        this.equippedModel = ModelResourceLocation.standalone(base.withSuffix("_equipped"));
        this.flatLitModel = ModelResourceLocation.standalone(base.withSuffix("_flat_lit"));
        this.equippedLitModel = ModelResourceLocation.standalone(base.withSuffix("_equipped_lit"));
    }

    public List<ModelResourceLocation> getModelLocations() {
        return List.of(flatModel, equippedModel, flatLitModel, equippedLitModel);
    }

    private boolean usesEquippedModel(ItemDisplayContext context) {
        return supportedContexts.contains(context);
    }

    private boolean isContainerEmpty(ItemStack stack) {
        return PipeItem.isEmpty(stack);
    }

    private void render(
            ItemStack stack,
            ItemDisplayContext context,
            PoseStack poseStack,
            MultiBufferSource buffers,
            int light,
            int overlay
    ) {
        poseStack.pushPose();

        boolean useEquipped = usesEquippedModel(context);
        boolean isEmpty = isContainerEmpty(stack);
        ModelResourceLocation modelLocation;
        if (useEquipped) {
            modelLocation = isEmpty ? equippedModel : equippedLitModel;
        } else {
            modelLocation = isEmpty ? flatModel : flatLitModel;
        }

        var itemRenderer = Minecraft.getInstance().getItemRenderer();
        var model = itemRenderer.getItemModelShaper().getModelManager().getModel(modelLocation);

        poseStack.translate(0.5, 0.5, 0.5);
        model = model.applyTransform(context, poseStack, false);
        poseStack.translate(-0.5, -0.5, -0.5);

        var renderType = useEquipped
                ? Sheets.translucentItemSheet()
                : RenderType.cutout();

        VertexConsumer vertexConsumer =
                ItemRenderer.getFoilBufferDirect(buffers, renderType, true, stack.hasFoil());

        itemRenderer.renderModelLists(model, stack, light, overlay, poseStack, vertexConsumer);

        poseStack.popPose();
    }

    private BlockEntityWithoutLevelRenderer renderer;

    @Override
    public BlockEntityWithoutLevelRenderer getCustomRenderer() {
        if (renderer == null) {
            Minecraft minecraft = Minecraft.getInstance();
            renderer = new BlockEntityWithoutLevelRenderer(minecraft.getBlockEntityRenderDispatcher(), minecraft.getEntityModels()) {
                @Override
                public void renderByItem(ItemStack stack, ItemDisplayContext context, PoseStack poseStack,
                                         MultiBufferSource buffers, int light, int overlay) {
                    PipeItemModel.this.render(stack, context, poseStack, buffers, light, overlay);
                }
            };
        }
        return renderer;
    }

    public static PipeItemModel of(Item item) {
        String name = BuiltInRegistries.ITEM.getKey(item).getPath();
        return new PipeItemModel(name, List.of(THIRD_PERSON_LEFT_HAND, THIRD_PERSON_RIGHT_HAND, HEAD));
    }
}
