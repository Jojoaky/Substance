package jojoaky.substance.datagen.entries;

import jojoaky.substance.data.generator.datapatch.DatapatchRegistry;
import jojoaky.substance.data.generator.datapatch.def.LootEntryDef;
import jojoaky.substance.register.ModItems;
import net.minecraft.resources.ResourceLocation;

import java.util.Arrays;
import java.util.stream.Stream;

public class Loot {
    static final ResourceLocation outpostChest = ResourceLocation.fromNamespaceAndPath("minecraft", "chests/pillager_outpost");
    static final ResourceLocation mansionChest = ResourceLocation.fromNamespaceAndPath("minecraft", "chests/woodland_mansion");
    static final ResourceLocation pillagerDrop = ResourceLocation.fromNamespaceAndPath("minecraft", "entities/pillager");
    static final ResourceLocation vindicatorDrop = ResourceLocation.fromNamespaceAndPath("minecraft", "entities/vindicator");
    public static ResourceLocation desertPyramid = ResourceLocation.fromNamespaceAndPath("minecraft", "chests/desert_pyramid");
    public static ResourceLocation desertVillage = ResourceLocation.fromNamespaceAndPath("minecraft", "chests/village/village_desert_house");
    public static ResourceLocation savannaVillage = ResourceLocation.fromNamespaceAndPath("minecraft", "chests/village/village_savanna_house");


    static final ResourceLocation[] ALL_VILLAGE_CHESTS = new ResourceLocation[]{
            // Desert
            ResourceLocation.fromNamespaceAndPath("minecraft", "chests/village/village_desert_house"),
            // Plains
            ResourceLocation.fromNamespaceAndPath("minecraft", "chests/village/village_plains_house"),
            // Savanna
            ResourceLocation.fromNamespaceAndPath("minecraft", "chests/village/village_savanna_house"),
            // Snowy
            ResourceLocation.fromNamespaceAndPath("minecraft", "chests/village/village_snowy_house"),
            // Taiga
            ResourceLocation.fromNamespaceAndPath("minecraft", "chests/village/village_taiga_house"),
    };

    public static void initialize() {
        DatapatchRegistry.accept(
                LootEntryDef.named("wooden_pipe_outpost", outpostChest)
                        .drops(ModItems.WOODEN_PIPE)
                        .chance(0.4f)
                        .count(1.0f, 1.0f),

                LootEntryDef.named("wooden_pipe_mansion", mansionChest)
                        .drops(ModItems.WOODEN_PIPE)
                        .chance(0.6f)
                        .count(1.0f, 1.0f),

                LootEntryDef.named("wooden_pipe_pillager", pillagerDrop)
                        .drops(ModItems.WOODEN_PIPE)
                        .chance(0.01f)
                        .count(1.0f, 1.0f),

                LootEntryDef.named("wooden_pipe_vindicator", vindicatorDrop)
                        .drops(ModItems.WOODEN_PIPE)
                        .chance(0.01f)
                        .count(1.0f, 1.0f),

                LootEntryDef.named("chili_pyramid_loot", desertPyramid)
                        .drops(ModItems.CHILI_PEPPER)
                        .chance(0.9f)
                        .count(1.0f, 4.0f),

                LootEntryDef.named("chili_desert_village_loot", desertVillage)
                        .drops(ModItems.CHILI_PEPPER)
                        .weightedInPool(0, 3)
                        .count(1.0f, 2.0f),

                LootEntryDef.named("chili_savanna_village_loot", savannaVillage)
                        .drops(ModItems.CHILI_PEPPER)
                        .weightedInPool(0, 3)
                        .count(1.0f, 2.0f)
        );

        Stream<LootEntryDef> villageBubblePipeLoot = Arrays.stream(ALL_VILLAGE_CHESTS)
                .map(chestLocation -> LootEntryDef.named("bubble_pipe_" + chestLocation.getPath().replace('/', '_'), chestLocation)
                        .drops(ModItems.BUBBLE_PIPE)
                        .weightedInPool(0, 1)
                        .count(1.0f, 1.0f)
                );

        DatapatchRegistry.accept(villageBubblePipeLoot);
    }
}
