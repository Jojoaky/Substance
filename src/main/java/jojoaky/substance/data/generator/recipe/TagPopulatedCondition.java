package jojoaky.substance.data.generator.recipe;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import jojoaky.substance.Substance;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.conditions.ICondition;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

public record TagPopulatedCondition(ResourceLocation registry, ResourceLocation tag) implements ICondition {
    public static final MapCodec<TagPopulatedCondition> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            ResourceLocation.CODEC.fieldOf("registry").forGetter(TagPopulatedCondition::registry),
            ResourceLocation.CODEC.fieldOf("tag").forGetter(TagPopulatedCondition::tag)
    ).apply(instance, TagPopulatedCondition::new));

    public TagPopulatedCondition(TagKey<?> tag) {
        this(tag.registry().location(), tag.location());
    }

    public static void register(IEventBus modBus) {
        DeferredRegister<MapCodec<? extends ICondition>> conditions =
                DeferredRegister.create(NeoForgeRegistries.Keys.CONDITION_CODECS, Substance.MOD_ID);
        conditions.register("tag_populated", () -> CODEC);
        conditions.register(modBus);
    }

    @Override
    public boolean test(IContext context) {
        return !context.getTag(TagKey.create(ResourceKey.createRegistryKey(registry), tag)).isEmpty();
    }

    @Override
    public MapCodec<? extends ICondition> codec() {
        return CODEC;
    }
}
