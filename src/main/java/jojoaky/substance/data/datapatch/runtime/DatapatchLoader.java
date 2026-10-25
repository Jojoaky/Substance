package jojoaky.substance.data.datapatch.runtime;

import jojoaky.substance.Substance;
import jojoaky.substance.data.generator.datapatch.DatapatchRegistry;
import jojoaky.substance.data.generator.datapatch.def.LootEntryDef;
import jojoaky.substance.data.generator.datapatch.def.MerchantTradeDef;
import jojoaky.substance.data.generator.datapatch.def.VillagerTradeDef;
import jojoaky.substance.data.generator.datapatch.def.WanderingTraderTradeDef;
import jojoaky.substance.datagen.entries.Loot;
import jojoaky.substance.datagen.entries.SecretTrades;
import jojoaky.substance.datagen.entries.Trades;
import jojoaky.substance.mixin.LootPoolAccessor;
import jojoaky.substance.mixin.LootTableAccessor;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.npc.VillagerProfession;
import net.minecraft.world.entity.npc.VillagerTrades;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.trading.ItemCost;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.entries.LootPoolEntryContainer;
import net.minecraft.world.level.storage.loot.entries.LootPoolSingletonContainer;
import net.minecraft.world.level.storage.loot.functions.SetItemCountFunction;
import net.minecraft.world.level.storage.loot.predicates.LootItemRandomChanceCondition;
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue;
import net.minecraft.world.level.storage.loot.providers.number.UniformGenerator;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.LootTableLoadEvent;
import net.neoforged.neoforge.event.village.VillagerTradesEvent;
import net.neoforged.neoforge.event.village.WandererTradesEvent;

import java.util.*;

/**
 * Applies the hard-coded loot patches and trades from {@link DatapatchRegistry}.
 * Definitions are built after registration because they hold item stacks.
 */
public class DatapatchLoader {
    /** Fabric's wandering trader pool 1 is the generic list, pool 2 the rare list. */
    public static final int WANDERING_GENERIC_POOL = 1;
    public static final int WANDERING_RARE_POOL = 2;

    public static volatile Map<ResourceLocation, List<LootEntryDef>> LOOT_PATCHES = Map.of();
    public static volatile Map<VillagerProfession, Map<Integer, List<VillagerTradeDef>>> VILLAGER_TRADES = Map.of();
    public static volatile Map<Integer, List<WanderingTraderTradeDef>> WANDERING_TRADER_TRADES = Map.of();

    public static void register(IEventBus modEventBus) {
        modEventBus.addListener(DatapatchLoader::commonSetup);
        NeoForge.EVENT_BUS.addListener(DatapatchLoader::onLootTableLoad);
        NeoForge.EVENT_BUS.addListener(DatapatchLoader::onVillagerTrades);
        NeoForge.EVENT_BUS.addListener(DatapatchLoader::onWandererTrades);
    }

    private static void commonSetup(FMLCommonSetupEvent event) {
        event.enqueueWork(DatapatchLoader::init);
    }

    public static void init() {
        DatapatchRegistry.clear();
        Trades.initialize();
        SecretTrades.initialize();
        Loot.initialize();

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

    static void onLootTableLoad(LootTableLoadEvent event) {
        for (LootEntryDef entry : LOOT_PATCHES.getOrDefault(event.getName(), Collections.emptyList())) {
            try {
                applyLootPatch(event.getTable(), entry);
            } catch (Exception e) {
                Substance.LOGGER.error("Failed to apply hardcoded loot entry {} to {}: {}", entry.getName(), event.getName(), e.getMessage());
            }
        }
    }

    static void onVillagerTrades(VillagerTradesEvent event) {
        VILLAGER_TRADES.getOrDefault(event.getType(), Collections.emptyMap()).forEach((level, trades) -> {
            List<VillagerTrades.ItemListing> listings = event.getTrades().computeIfAbsent(level, l -> new ArrayList<>());
            trades.forEach(def -> listings.add(listing(def)));
        });
    }

    static void onWandererTrades(WandererTradesEvent event) {
        WANDERING_TRADER_TRADES.forEach((pool, trades) -> {
            List<VillagerTrades.ItemListing> listings = pool == WANDERING_RARE_POOL
                    ? event.getRareTrades()
                    : event.getGenericTrades();
            trades.forEach(def -> listings.add(listing(def)));
        });
    }

    public static void applyLootPatch(LootTable table, LootEntryDef entry) {
        if (entry.getPlacement() == LootEntryDef.Placement.INDEPENDENT_POOL) {
            table.addPool(LootPool.lootPool()
                    .name(Substance.MOD_ID + ":" + entry.getName())
                    .setRolls(ConstantValue.exactly(1.0f))
                    .when(LootItemRandomChanceCondition.randomChance(entry.getChance()))
                    .add(createLootItem(entry))
                    .build());
            return;
        }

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

    private static VillagerTrades.ItemListing listing(MerchantTradeDef<?> def) {
        return (trader, random) -> createOffer(def);
    }

    public static MerchantOffer createOffer(MerchantTradeDef<?> def) {
        try {
            ItemCost costA = cost(def.getCostA());
            Optional<ItemCost> costB = def.getCostB().isEmpty() ? Optional.empty() : Optional.of(cost(def.getCostB()));
            return new MerchantOffer(costA, costB, def.getResult().copy(), def.getMaxUses(), def.getVillagerXp(), def.getPriceMultiplier());
        } catch (Exception e) {
            Substance.LOGGER.error("Failed to create merchant offer for trade {}: {}", def.getName(), e.getMessage());
            return null;
        }
    }

    private static ItemCost cost(ItemStack stack) {
        return new ItemCost(stack.getItem(), stack.getCount());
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
