package jojoaky.substance.content.pipe;

import jojoaky.substance.Substance;
import jojoaky.substance.register.ModPipeIngredients;
import net.neoforged.neoforge.registries.NewRegistryEvent;
import net.neoforged.neoforge.registries.RegisterEvent;
import net.neoforged.neoforge.registries.RegistryBuilder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import org.jetbrains.annotations.Nullable;

public class PipeRegistry {

    public static final ResourceKey<Registry<PipeSmokableItem>> PIPE_DATA_KEY =
            ResourceKey.createRegistryKey(Substance.resource("pipe_smokables"));

    public static final Registry<PipeSmokableItem> PIPE_DATA_REGISTRY =
            new RegistryBuilder<>(PIPE_DATA_KEY).sync(true).create();

    public static PipeSmokableItem register(PipeSmokableItem entry) {
        ResourceLocation itemId = BuiltInRegistries.ITEM.getKey(entry.item());
        return Registry.register(PIPE_DATA_REGISTRY, itemId, entry);
    }

    public static boolean isPipeSmokableItem(Item item) {
        return getItem(item) != null;
    }

    public static @Nullable PipeSmokableItem getItem(Item item) {
        ResourceLocation id = BuiltInRegistries.ITEM.getKey(item);
        return PIPE_DATA_REGISTRY.get(id);
    }

    public static void registerRegistry(NewRegistryEvent event) {
        event.register(PIPE_DATA_REGISTRY);
    }

    public static void registerIngredients(RegisterEvent event) {
        event.register(PIPE_DATA_KEY, helper -> ModPipeIngredients.initialize());
    }
}