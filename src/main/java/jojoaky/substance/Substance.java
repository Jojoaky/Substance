package jojoaky.substance;

import com.google.gson.Gson;
import jojoaky.substance.config.ConfigSync;
import jojoaky.substance.content.GameplayEvents;
import jojoaky.substance.content.consumable.framework.ConsumptionDurabilityStrategy;
import jojoaky.substance.content.flask.ModFlasks;
import jojoaky.substance.content.mob.equipment.MobEquipmentRegistry;
import jojoaky.substance.content.pipe.PipeMenu;
import jojoaky.substance.content.pipe.PipeRegistry;
import jojoaky.substance.data.datapatch.runtime.DatapatchLoader;
import jojoaky.substance.data.generator.recipe.TagPopulatedCondition;
import jojoaky.substance.datagen.DataGen;
import jojoaky.substance.datagen.entries.Loot;
import jojoaky.substance.datagen.entries.SecretTrades;
import jojoaky.substance.datagen.entries.Trades;
import jojoaky.substance.register.ModBlocks;
import jojoaky.substance.register.ModCreativeTab;
import jojoaky.substance.register.ModDispenserBehavior;
import jojoaky.substance.register.ModEffects;
import jojoaky.substance.register.ModFluids;
import jojoaky.substance.register.ModItems;
import jojoaky.substance.register.ModRegisterDatapatch;
import jojoaky.substance.register.ModSounds;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackSource;
import net.minecraft.world.inventory.MenuType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.neoforged.neoforge.event.AddPackFindersEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Mod(Substance.MOD_ID)
public class Substance {
    public static final String MOD_ID = "substance";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);
    public static final Gson GSON = new Gson();

    private static final DeferredRegister<MenuType<?>> MENUS = DeferredRegister.create(Registries.MENU, MOD_ID);
    public static final DeferredHolder<MenuType<?>, MenuType<PipeMenu>> PIPE_MENU =
            MENUS.register("pipe_menu", () -> IMenuTypeExtension.create(PipeMenu::new));

    public static ResourceLocation resource(String path) {
        return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
    }

    public Substance(IEventBus modBus) {
        Config.HANDLER.load();

        MENUS.register(modBus);
        ModItems.REGISTRY.register(modBus);
        ModBlocks.REGISTRY.register(modBus);
        ModFluids.FLUIDS.register(modBus);
        ModFluids.TYPES.register(modBus);
        ModEffects.EFFECTS.register(modBus);
        ModEffects.POTIONS.register(modBus);
        ModSounds.REGISTRY.register(modBus);
        ModCreativeTab.REGISTRY.register(modBus);
        WelcomeHandler.ATTACHMENTS.register(modBus);
        ConsumptionDurabilityStrategy.COMPONENTS.register(modBus);
        TagPopulatedCondition.register(modBus);

        modBus.addListener(this::setup);
        modBus.addListener(this::registerPacks);
        modBus.addListener(ModFluids::addBucketsToToolsTab);
        modBus.addListener(ModFlasks::registerCapabilities);
        modBus.addListener(ConfigSync::register);
        modBus.addListener(PipeRegistry::registerRegistry);
        modBus.addListener(PipeRegistry::registerIngredients);
        modBus.addListener(DataGen::gatherData);

        IEventBus gameBus = NeoForge.EVENT_BUS;
        GameplayEvents.register(gameBus);
        gameBus.addListener(ConfigSync::onPlayerLogin);
        gameBus.addListener(WelcomeHandler::onPlayerLogin);
        gameBus.addListener(WelcomeHandler::onEndServerTick);
        gameBus.addListener(WelcomeHandler::onServerStopped);
        gameBus.addListener(ModEffects::registerBrewingRecipes);
        gameBus.addListener(MobEquipmentRegistry::registerReloadListener);
        DatapatchLoader.register();
    }

    private void setup(FMLCommonSetupEvent event) {
        event.enqueueWork(() -> {
            Config.refreshDreadDistantEntityTypes();
            ModDispenserBehavior.initialize();

            Trades.initialize();
            SecretTrades.initialize();
            Loot.initialize();
            ModRegisterDatapatch.initialize();
        });
    }

    private void registerPacks(AddPackFindersEvent event) {
        event.addPackFinders(resource("resourcepacks/programmer_art"), PackType.CLIENT_RESOURCES,
                Component.literal("Substance legacy programmer art"), PackSource.BUILT_IN, false, Pack.Position.TOP);
    }
}
