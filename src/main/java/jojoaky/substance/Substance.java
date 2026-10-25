package jojoaky.substance;

import com.google.gson.Gson;
import com.mojang.logging.LogUtils;
import jojoaky.substance.content.flask.ModFlasks;
import jojoaky.substance.content.mob.equipment.MobEquipmentRegistry;
import jojoaky.substance.data.datapatch.runtime.DatapatchLoader;
import jojoaky.substance.datagen.ModDataGenerators;
import jojoaky.substance.register.*;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackSource;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.event.AddPackFindersEvent;
import org.slf4j.Logger;

@Mod(Substance.MOD_ID)
public final class Substance {
    public static final String MOD_ID = "substance";
    public static final Logger LOGGER = LogUtils.getLogger();
    public static final Gson GSON = new Gson();

    public static ResourceLocation resource(String path) {
        return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
    }

    public Substance(IEventBus modEventBus, ModContainer modContainer) {
        modEventBus.addListener(ModDataGenerators::gatherData);

        Config.register(modContainer, modEventBus);

        ModItems.register(modEventBus);
        ModMenus.register(modEventBus);
        ModFlasks.register(modEventBus);
        ModFluids.register(modEventBus);
        ModBlocks.register(modEventBus);
        ModTrays.register(modEventBus);
        ModDispenserBehavior.register(modEventBus);

        ModTags.initialize();

        ModEffects.register(modEventBus);
        ModPotions.register(modEventBus);
        ModSounds.register(modEventBus);

        ModCreativeTab.register(modEventBus);

        ModPipeIngredients.register(modEventBus);
        MobEquipmentRegistry.initialize();
        WelcomeHandler.register(modEventBus);
        DatapatchLoader.register(modEventBus);

        modEventBus.addListener(Substance::addPackFinders);
    }

    private static void addPackFinders(AddPackFindersEvent event) {
        if (event.getPackType() == PackType.CLIENT_RESOURCES) {
            event.addPackFinders(
                    resource("resourcepacks/programmer_art"),
                    PackType.CLIENT_RESOURCES,
                    Component.literal("Substance Programmer Art"),
                    PackSource.BUILT_IN,
                    false,
                    Pack.Position.TOP
            );
        }
    }
}
