package jojoaky.substance;

import jojoaky.substance.content.flask.FilledFlaskItem;
import jojoaky.substance.content.flask.ModFlasks;
import jojoaky.substance.client.screen.PipeScreen;
import jojoaky.substance.client.itemmodel.ConsumableItemRenderer;
import jojoaky.substance.client.shader.PostShaderManager;
import jojoaky.substance.client.visual.TripVisuals;
import jojoaky.substance.content.consumable.framework.ConsumableItem;
import jojoaky.substance.content.pipe.PipeItem;
import jojoaky.substance.register.ModBlocks;
import jojoaky.substance.register.ModFluids;
import jojoaky.substance.register.ModMenus;
import jojoaky.substance.register.ModTrays;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import net.neoforged.neoforge.client.event.ModelEvent;
import net.neoforged.neoforge.client.extensions.common.IClientFluidTypeExtensions;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import org.jetbrains.annotations.NotNull;

/** Registers client-only extensions for Substance. */
@Mod(value = Substance.MOD_ID, dist = Dist.CLIENT)
public final class SubstanceClient {
    public SubstanceClient(IEventBus modEventBus, ModContainer container) {
        container.registerExtensionPoint(IConfigScreenFactory.class, ConfigurationScreen::new);
        modEventBus.addListener(SubstanceClient::clientSetup);
        modEventBus.addListener(SubstanceClient::registerItemColors);
        modEventBus.addListener(SubstanceClient::registerBlockColors);
        modEventBus.addListener(SubstanceClient::registerMenuScreens);
        modEventBus.addListener(SubstanceClient::registerClientExtensions);
        modEventBus.addListener(SubstanceClient::registerAdditionalModels);
        modEventBus.addListener(PostShaderManager::registerReloadListener);
        PostShaderManager.init();
        TripVisuals.init();
    }

    private static void registerMenuScreens(RegisterMenuScreensEvent event) {
        event.register(ModMenus.PIPE_MENU.get(), PipeScreen::new);
    }

    @SuppressWarnings("deprecation")
    private static void clientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            ItemBlockRenderTypes.setRenderLayer(ModBlocks.LARGE_HERB.get(), RenderType.cutout());
            ItemBlockRenderTypes.setRenderLayer(ModBlocks.EPHEDRA_CROP.get(), RenderType.cutout());
            ItemBlockRenderTypes.setRenderLayer(ModBlocks.CHILI_CROP.get(), RenderType.cutout());
            ItemBlockRenderTypes.setRenderLayer(ModBlocks.TOBACCO.get(), RenderType.cutout());
            ItemBlockRenderTypes.setRenderLayer(ModTrays.EMPTY_TRAY.get(), RenderType.cutout());
            ItemBlockRenderTypes.setRenderLayer(ModTrays.WHITE_CRYSTAL_OIL.block(), RenderType.translucent());
            ItemBlockRenderTypes.setRenderLayer(ModTrays.BLUE_CRYSTAL_OIL.block(), RenderType.translucent());
            for (ModFluids.ChemicalFluidSet fluid : ModFluids.ALL_FLUIDS) {
                ItemBlockRenderTypes.setRenderLayer(fluid.still().get(), RenderType.translucent());
                ItemBlockRenderTypes.setRenderLayer(fluid.flowing().get(), RenderType.translucent());
            }
        });
    }

    private static void registerItemColors(RegisterColorHandlersEvent.Item event) {
        for (ModFlasks.FlaskEntry entry : ModFlasks.ALL_FLASK_ENTRIES) {
            if (!entry.useCustomModel()) {
                event.register(
                        (stack, tintIndex) ->
                                ((FilledFlaskItem) stack.getItem()).getColor(tintIndex),
                        entry.flask().get()
                );
            }
        }

        for (ModFluids.ChemicalFluidSet fluid : ModFluids.ALL_FLUIDS) {
            event.register(
                    (stack, tintIndex) -> fluid.bucket().get().getColor(tintIndex),
                    fluid.bucket().get()
            );
        }
    }

    private static void registerBlockColors(RegisterColorHandlersEvent.Block event) {
        event.register((state, view, pos, tintIndex) ->
                tintIndex == 0 ? ModFluids.WHITE_CRYSTAL_OIL.tint() : -1,
                ModTrays.WHITE_CRYSTAL_OIL.block());
        event.register((state, view, pos, tintIndex) ->
                tintIndex == 0 ? ModFluids.BLUE_CRYSTAL_OIL.tint() : -1,
                ModTrays.BLUE_CRYSTAL_OIL.block());
    }

    private static boolean hasCustomModel(Item item) {
        return item instanceof PipeItem
                || item instanceof ConsumableItem consumable && consumable.hasCustomRenderModel();
    }

    private static void registerAdditionalModels(ModelEvent.RegisterAdditional event) {
        for (Item item : BuiltInRegistries.ITEM) {
            if (!hasCustomModel(item)) continue;
            String path = "item/" + BuiltInRegistries.ITEM.getKey(item).getPath();
            event.register(ModelResourceLocation.standalone(Substance.resource(path + "_flat")));
            event.register(ModelResourceLocation.standalone(Substance.resource(path + "_equipped")));
            if (item instanceof PipeItem) {
                event.register(ModelResourceLocation.standalone(Substance.resource(path + "_flat_lit")));
                event.register(ModelResourceLocation.standalone(Substance.resource(path + "_equipped_lit")));
            }
        }
    }

    private static void registerClientExtensions(RegisterClientExtensionsEvent event) {
        ResourceLocation stillTexture = Substance.resource("block/chemical_still");
        ResourceLocation flowingTexture = Substance.resource("block/chemical_flow");
        ResourceLocation overlayTexture = Substance.resource("block/chemical_overlay");

        for (ModFluids.ChemicalFluidSet fluid : ModFluids.ALL_FLUIDS) {
            event.registerFluidType(new IClientFluidTypeExtensions() {
                @Override
                public @NotNull ResourceLocation getStillTexture() {
                    return stillTexture;
                }

                @Override
                public @NotNull ResourceLocation getFlowingTexture() {
                    return flowingTexture;
                }

                @Override
                public @NotNull ResourceLocation getOverlayTexture() {
                    return overlayTexture;
                }

                @Override
                public int getTintColor() {
                    return fluid.tint();
                }
            }, fluid.fluidType().get());
        }

        IClientItemExtensions extension = new IClientItemExtensions() {
            private ConsumableItemRenderer renderer;

            @Override
            public ConsumableItemRenderer getCustomRenderer() {
                if (renderer == null) {
                    Minecraft minecraft = Minecraft.getInstance();
                    renderer = new ConsumableItemRenderer(
                            minecraft.getBlockEntityRenderDispatcher(), minecraft.getEntityModels());
                }
                return renderer;
            }
        };
        for (Item item : BuiltInRegistries.ITEM) {
            if (hasCustomModel(item)) event.registerItem(extension, item);
        }
    }
}
