package jojoaky.substance.data.datapatch.runtime;

import jojoaky.substance.Substance;
import jojoaky.substance.data.generator.datapatch.DatapatchRegistry;
import jojoaky.substance.data.generator.datapatch.def.LootEntryDef;
import jojoaky.substance.data.generator.datapatch.def.MerchantTradeDef;
import jojoaky.substance.data.generator.datapatch.def.VillagerTradeDef;
import jojoaky.substance.data.generator.datapatch.def.WanderingTraderTradeDef;
import jojoaky.substance.mixin.LootPoolAccessor;
import jojoaky.substance.mixin.LootTableAccessor;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.npc.VillagerProfession;
import net.minecraft.world.item.trading.ItemCost;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.entries.LootPoolSingletonContainer;
import net.minecraft.world.level.storage.loot.entries.LootPoolEntryContainer;
import net.minecraft.world.level.storage.loot.functions.SetItemCountFunction;
import net.minecraft.world.level.storage.loot.predicates.LootItemRandomChanceCondition;
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue;
import net.minecraft.world.level.storage.loot.providers.number.UniformGenerator;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.LootTableLoadEvent;
import net.neoforged.neoforge.event.village.VillagerTradesEvent;
import net.neoforged.neoforge.event.village.WandererTradesEvent;

import java.util.*;


// Currently uses hardcoded items from DatapackRegistry, might upgrade to data-driven approach in the future
public class DatapatchLoader {
    public static volatile Map<ResourceLocation, List<LootEntryDef>> LOOT_PATCHES = Map.of();
    public static volatile Map<VillagerProfession, Map<Integer, List<VillagerTradeDef>>> VILLAGER_TRADES = Map.of();
    public static volatile Map<Integer, List<WanderingTraderTradeDef>> WANDERING_TRADER_TRADES = Map.of();

    public static void register() {
        NeoForge.EVENT_BUS.addListener(DatapatchLoader::onLootTableLoad);
        NeoForge.EVENT_BUS.addListener(DatapatchLoader::onVillagerTrades);
        NeoForge.EVENT_BUS.addListener(DatapatchLoader::onWandererTrades);
    }

    public static void init() {
        Map<ResourceLocation, List<LootEntryDef>> lootPatches = new HashMap<>();
        Map<VillagerProfession, Map<Integer, List<VillagerTradeDef>>> villagerTrades = new HashMap<>();
        Map<Integer, List<WanderingTraderTradeDef>> wanderingTraderTrades = new HashMap<>();

        DatapatchRegistry.LOOT_TABLE_PATCHES.forEach(entry -> lootPatches.computeIfAbsent(entry.getTargetTable(), k -> new ArrayList<>()).add(entry));
        DatapatchRegistry.VILLAGER_TRADES.forEach(trade -> villagerTrades.computeIfAbsent(trade.getProfession(), p -> new HashMap<>()).computeIfAbsent(trade.getLevel(), l -> new ArrayList<>()).add(trade));
        DatapatchRegistry.WANDERING_TRADER_TRADES.forEach(trade -> wanderingTraderTrades.computeIfAbsent(trade.getPool(), p -> new ArrayList<>()).add(trade));

        LOOT_PATCHES = immutableLists(lootPatches);
        VILLAGER_TRADES = immutableNestedLists(villagerTrades);
        WANDERING_TRADER_TRADES = immutableLists(wanderingTraderTrades);

        Substance.LOGGER.info("Loaded hardcoded datapatches: {} loot entries, {} villager trades, {} wandering trades",
                DatapatchRegistry.LOOT_TABLE_PATCHES.size(), DatapatchRegistry.VILLAGER_TRADES.size(), DatapatchRegistry.WANDERING_TRADER_TRADES.size());
    }

    private static void onLootTableLoad(LootTableLoadEvent event) {
        ResourceLocation lootId = event.getName();
        for (LootEntryDef entry : LOOT_PATCHES.getOrDefault(lootId, List.of())) {
            try {
                applyLootPatch(event.getTable(), entry);
            } catch (Exception e) {
                Substance.LOGGER.error("Failed to apply hardcoded loot entry {} to {}: {}", entry.getName(), lootId, e.getMessage());
            }
        }
    }

    private static void onVillagerTrades(VillagerTradesEvent event) {
        VILLAGER_TRADES.getOrDefault(event.getType(), Map.of()).forEach((level, trades) -> {
            for (VillagerTradeDef trade : trades) {
                event.getTrades().get(level.intValue()).add((entity, random) -> createOffer(trade));
            }
        });
    }

    private static void onWandererTrades(WandererTradesEvent event) {
        for (WanderingTraderTradeDef trade : WANDERING_TRADER_TRADES.getOrDefault(1, List.of())) {
            event.getGenericTrades().add((entity, random) -> createOffer(trade));
        }
        for (WanderingTraderTradeDef trade : WANDERING_TRADER_TRADES.getOrDefault(2, List.of())) {
            event.getRareTrades().add((entity, random) -> createOffer(trade));
        }
    }

    static void applyLootPatch(LootTable table, LootEntryDef entry) {
        if (entry.getPlacement() == LootEntryDef.Placement.INDEPENDENT_POOL) {
            table.addPool(LootPool.lootPool()
                    .name(Substance.resource(entry.getName()).toString())
                    .setRolls(ConstantValue.exactly(1.0f))
                    .when(LootItemRandomChanceCondition.randomChance(entry.getChance()))
                    .add(createLootItem(entry))
                    .build());
            return;
        }

        // A weighted barter entry participates in the existing pool's draw.
        // NeoForge exposes pool lookup by name but cannot append entries to a specific pool index.
        List<LootPool> pools = ((LootTableAccessor) table).substance$getPools();
        if (entry.getPoolIndex() >= pools.size()) {
            throw new IllegalArgumentException("Target table has no loot pool at index " + entry.getPoolIndex());
        }
        LootPoolAccessor pool = (LootPoolAccessor) pools.get(entry.getPoolIndex());
        List<LootPoolEntryContainer> entries = new ArrayList<>(pool.substance$getEntries());
        entries.add(createLootItem(entry).setWeight(entry.getWeight()).build());
        pool.substance$setEntries(List.copyOf(entries));
    }

    private static LootPoolSingletonContainer.Builder<?> createLootItem(LootEntryDef entry) {
        return LootItem.lootTableItem(entry.getItem().asItem())
                .apply(SetItemCountFunction.setCount(UniformGenerator.between(entry.getMinCount(), entry.getMaxCount())));
    }

    private static MerchantOffer createOffer(MerchantTradeDef<?> def) {
        try {
            ItemCost primaryCost = new ItemCost(def.getCostA().getItem(), def.getCostA().getCount());
            Optional<ItemCost> secondaryCost = def.getCostB().isEmpty() ? Optional.empty()
                    : Optional.of(new ItemCost(def.getCostB().getItem(), def.getCostB().getCount()));
            return new MerchantOffer(primaryCost, secondaryCost, def.getResult().copy(),
                    def.getMaxUses(), def.getVillagerXp(), def.getPriceMultiplier());
        } catch (Exception e) {
            Substance.LOGGER.error("Failed to create merchant offer for trade {}: {}", def.getName(), e.getMessage());
            return null;
        }
    }

    private static <K, V> Map<K, List<V>> immutableLists(Map<K, List<V>> source) {
        Map<K, List<V>> snapshot = new HashMap<>();
        source.forEach((key, values) -> snapshot.put(key, List.copyOf(values)));
        return Map.copyOf(snapshot);
    }

    private static <K1, K2, V> Map<K1, Map<K2, List<V>>> immutableNestedLists(Map<K1, Map<K2, List<V>>> source) {
        Map<K1, Map<K2, List<V>>> snapshot = new HashMap<>();
        source.forEach((key, values) -> snapshot.put(key, immutableLists(values)));
        return Map.copyOf(snapshot);
    }
}
