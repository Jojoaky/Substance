package jojoaky.substance.data.datapatch.runtime;

import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import jojoaky.substance.data.generator.datapatch.DatapatchRegistry;
import jojoaky.substance.data.generator.datapatch.def.LootEntryDef;
import jojoaky.substance.data.generator.datapatch.def.VillagerTradeDef;
import jojoaky.substance.mixin.LootPoolAccessor;
import jojoaky.substance.mixin.LootTableAccessor;
import jojoaky.substance.register.ModFluids;
import jojoaky.substance.register.ModItems;
import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.npc.VillagerProfession;
import net.minecraft.world.entity.npc.VillagerTrades;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.neoforged.neoforge.event.village.VillagerTradesEvent;
import net.neoforged.neoforge.event.village.WandererTradesEvent;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class DatapatchLoaderTest {
    private static final ResourceLocation PIGLIN_BARTERING =
            ResourceLocation.withDefaultNamespace("gameplay/piglin_bartering");

    @BeforeAll
    static void loadDatapatches() {
        DatapatchLoader.init();
    }

    @Test
    void loadsEveryMasterPatch() {
        assertEquals(14, DatapatchRegistry.LOOT_TABLE_PATCHES.size());
        assertEquals(30, DatapatchRegistry.VILLAGER_TRADES.size());
        assertEquals(2, DatapatchRegistry.WANDERING_TRADER_TRADES.size());
        assertEquals(2, DatapatchLoader.LOOT_PATCHES.get(PIGLIN_BARTERING).size());
    }

    @Test
    void independentPatchAddsAChancedPool() {
        LootTable table = LootTable.lootTable().withPool(pool()).build();
        LootEntryDef entry = LootEntryDef.named("test_independent", PIGLIN_BARTERING)
                .drops(ModItems.WOODEN_PIPE)
                .chance(0.4f);

        DatapatchLoader.applyLootPatch(table, entry);

        List<LootPool> pools = ((LootTableAccessor) table).substance$getPools();
        assertEquals(2, pools.size());
        assertEquals("substance:test_independent", pools.get(1).getName());
    }

    @Test
    void weightedPatchJoinsTheTargetPool() {
        LootTable table = LootTable.lootTable().withPool(pool()).build();
        LootEntryDef entry = LootEntryDef.named("test_weighted", PIGLIN_BARTERING)
                .drops(ModItems.HERB_SEEDS)
                .weightedInPool(0, 40);

        DatapatchLoader.applyLootPatch(table, entry);

        List<LootPool> pools = ((LootTableAccessor) table).substance$getPools();
        assertEquals(1, pools.size(), "weighted patches must not add pools");
        assertEquals(2, ((LootPoolAccessor) pools.getFirst()).substance$getEntries().size());
    }

    @Test
    void weightedPatchRejectsMissingPool() {
        LootTable table = LootTable.lootTable().withPool(pool()).build();
        LootEntryDef entry = LootEntryDef.named("test_missing", PIGLIN_BARTERING)
                .drops(ModItems.HERB_SEEDS)
                .weightedInPool(3, 1);

        assertThrows(IllegalArgumentException.class, () -> DatapatchLoader.applyLootPatch(table, entry));
    }

    @Test
    void villagerTradesReachTheirProfessionAndLevel() {
        Int2ObjectOpenHashMap<List<VillagerTrades.ItemListing>> trades = new Int2ObjectOpenHashMap<>();
        DatapatchLoader.onVillagerTrades(new VillagerTradesEvent(trades, VillagerProfession.CLERIC, RegistryAccess.EMPTY));

        // Level 1: empty flask, bubble pipe, methanol flask, secret cigarette. Level 2: white crystals. Level 3: blue crystals.
        assertEquals(4, trades.get(1).size());
        assertEquals(1, trades.get(2).size());
        assertEquals(1, trades.get(3).size());
    }

    @Test
    void secondaryCostIsKeptOnOffers() {
        VillagerTradeDef methanol = DatapatchRegistry.VILLAGER_TRADES.stream()
                .filter(def -> def.getName().equals("cleric_methanol_flask"))
                .findFirst().orElseThrow();

        MerchantOffer offer = DatapatchLoader.createOffer(methanol);

        assertNotNull(offer);
        assertTrue(offer.getItemCostA().test(new net.minecraft.world.item.ItemStack(Items.EMERALD, 4)));
        assertTrue(offer.getItemCostB().isPresent());
        assertEquals(ModFluids.METHANOL.flask().get(), offer.getResult().getItem());
    }

    @Test
    void wanderingTradesGoToTheGenericList() {
        List<VillagerTrades.ItemListing> generic = new ArrayList<>();
        List<VillagerTrades.ItemListing> rare = new ArrayList<>();
        DatapatchLoader.onWandererTrades(new WandererTradesEvent(generic, rare, RegistryAccess.EMPTY));

        assertEquals(2, generic.size());
        assertEquals(0, rare.size());
    }

    private static LootPool.Builder pool() {
        return LootPool.lootPool().add(LootItem.lootTableItem(Items.GOLD_NUGGET));
    }
}
