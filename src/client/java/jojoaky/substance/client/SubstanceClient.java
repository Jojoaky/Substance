package jojoaky.substance.client;

import jojoaky.substance.Substance;
import jojoaky.substance.client.config.ClientConfigSync;
import jojoaky.substance.client.config.SubstanceConfigScreen;
import jojoaky.substance.client.itemmodel.PipeItemModel;
import jojoaky.substance.client.itemmodel.SmokableItemModel;
import jojoaky.substance.client.screen.PipeScreen;
import jojoaky.substance.client.shader.PostShaderManager;
import jojoaky.substance.client.visual.TripVisuals;
import jojoaky.substance.config.ConfigSync;
import jojoaky.substance.content.chemical_fluid.ChemicalBucket;
import jojoaky.substance.content.consumable.framework.ConsumableItem;
import jojoaky.substance.content.flask.FilledFlaskItem;
import jojoaky.substance.content.flask.ModFlasks;
import jojoaky.substance.content.pipe.PipeItem;
import jojoaky.substance.register.ModFluids;
import jojoaky.substance.register.ModTrays;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ModelEvent;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import net.neoforged.neoforge.client.event.RenderFrameEvent;
import net.neoforged.neoforge.client.extensions.common.IClientFluidTypeExtensions;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import net.neoforged.neoforge.common.NeoForge;

@Mod(value = Substance.MOD_ID, dist = Dist.CLIENT)
public final class SubstanceClient {
    public SubstanceClient(IEventBus modBus, ModContainer container) {
        container.registerExtensionPoint(IConfigScreenFactory.class, new SubstanceConfigScreen());
        ConfigSync.setClientHandler(ClientConfigSync::apply);
        NeoForge.EVENT_BUS.addListener(ClientPlayerNetworkEvent.LoggingOut.class, ClientConfigSync::logout);
        NeoForge.EVENT_BUS.addListener(RenderFrameEvent.Post.class, PostShaderManager::renderAfterFrame);
        TripVisuals.init();

        modBus.addListener(this::setup);
        modBus.addListener(this::registerScreens);
        modBus.addListener(this::registerItemColors);
        modBus.addListener(this::registerBlockColors);
        modBus.addListener(this::registerModels);
        modBus.addListener(this::registerExtensions);
        modBus.addListener(PostShaderManager::registerReloadListener);
    }

    private void setup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            for (ModFluids.ChemicalFluidSet fluid : ModFluids.ALL_FLUIDS) {
                ItemBlockRenderTypes.setRenderLayer(fluid.still(), RenderType.translucent());
                ItemBlockRenderTypes.setRenderLayer(fluid.flowing(), RenderType.translucent());
            }
        });
    }

    private void registerScreens(RegisterMenuScreensEvent event) {
        event.register(Substance.PIPE_MENU.get(), PipeScreen::new);
    }

    private void registerItemColors(RegisterColorHandlersEvent.Item event) {
        event.register((stack, index) -> ((ChemicalBucket) stack.getItem()).getColor(index),
                BuiltInRegistries.ITEM.stream()
                        .filter(ChemicalBucket.class::isInstance)
                        .toArray(ChemicalBucket[]::new));
        event.register((stack, index) -> ((FilledFlaskItem) stack.getItem()).getColor(index),
                ModFlasks.ALL_FLASK_ENTRIES.stream()
                        .map(ModFlasks.FlaskEntry::flask)
                        .filter(flask -> !flask.useCustomModel)
                        .toArray(FilledFlaskItem[]::new));
    }

    private void registerBlockColors(RegisterColorHandlersEvent.Block event) {
        event.register((state, level, pos, index) -> index == 0 ? ModFluids.whiteCrystalOil.tint() : -1,
                ModTrays.WHITE_CRYSTAL_OIL.block());
        event.register((state, level, pos, index) -> index == 0 ? ModFluids.blueCrystalOil.tint() : -1,
                ModTrays.BLUE_CRYSTAL_OIL.block());
    }

    private void registerModels(ModelEvent.RegisterAdditional event) {
        BuiltInRegistries.ITEM.forEach(item -> {
            if (item instanceof PipeItem) {
                PipeItemModel.of(item).getModelLocations().forEach(event::register);
            } else if (item instanceof ConsumableItem consumable && consumable.hasCustomRenderModel()) {
                SmokableItemModel.of(item).getModelLocations().forEach(event::register);
            }
        });
    }

    private void registerExtensions(RegisterClientExtensionsEvent event) {
        BuiltInRegistries.ITEM.forEach(item -> {
            if (item instanceof PipeItem) {
                event.registerItem(PipeItemModel.of(item), item);
            } else if (item instanceof ConsumableItem consumable && consumable.hasCustomRenderModel()) {
                event.registerItem(SmokableItemModel.of(item), item);
            }
        });
        for (ModFluids.ChemicalFluidSet fluid : ModFluids.ALL_FLUIDS) {
            event.registerFluidType(new IClientFluidTypeExtensions() {
                @Override
                public ResourceLocation getStillTexture() {
                    return Substance.resource("block/chemical_still");
                }

                @Override
                public ResourceLocation getFlowingTexture() {
                    return Substance.resource("block/chemical_flow");
                }

                @Override
                public ResourceLocation getOverlayTexture() {
                    return Substance.resource("block/chemical_overlay");
                }

                @Override
                public int getTintColor() {
                    return fluid.tint();
                }
            }, fluid.type());
        }
    }
}
