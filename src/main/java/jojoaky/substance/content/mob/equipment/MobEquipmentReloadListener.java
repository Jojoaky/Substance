package jojoaky.substance.content.mob.equipment;

import com.google.gson.JsonElement;
import com.mojang.serialization.JsonOps;
import jojoaky.substance.Substance;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

public class MobEquipmentReloadListener extends SimpleJsonResourceReloadListener {
    static final Comparator<MobEquipment> DEFINITION_ORDER = Comparator
            .comparingInt(MobEquipment::priority).reversed()
            .thenComparing(Comparator.comparingInt(MobEquipment::specificity).reversed())
            .thenComparing(MobEquipment::id);

    private final Consumer<List<MobEquipment>> consumer;

    public MobEquipmentReloadListener(Consumer<List<MobEquipment>> consumer) {
        super(Substance.GSON, MobEquipmentRegistry.DIRECTORY);
        this.consumer = consumer;
    }

    @Override
    protected void apply(
            Map<ResourceLocation, JsonElement> loaded,
            @NotNull ResourceManager resourceManager,
            @NotNull ProfilerFiller profiler
    ) {
        List<MobEquipment> definitions = new ArrayList<>();

        loaded.forEach((id, json) ->
                RawMobEquipment.CODEC.parse(JsonOps.INSTANCE, json)
                        .resultOrPartial(error -> Substance.LOGGER.error(
                                "Error parsing mob equipment {}: {}", id, error))
                        .ifPresent(raw -> definitions.addAll(raw.toMobEquipment(id)))
        );

        definitions.sort(DEFINITION_ORDER);
        consumer.accept(definitions);
        Substance.LOGGER.info("Loaded {} mob equipment definitions", definitions.size());
    }
}
