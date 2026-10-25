package jojoaky.substance.gametest;

import jojoaky.substance.Substance;
import jojoaky.substance.register.ModItems;
import jojoaky.substance.register.ModPotions;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.npc.VillagerProfession;
import net.minecraft.world.entity.npc.VillagerTrades;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.level.storage.loot.LootTable;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * Boots the mod on a real server and checks that its data pack content loads in 1.21 format.
 * Run with {@code gradlew runGameTestServer}.
 */
@GameTestHolder(Substance.MOD_ID)
@PrefixGameTestTemplate(false)
public final class DataLoadingGameTests {
    private static final String EMPTY = "gametest/empty";

    private DataLoadingGameTests() {
    }

    @GameTest(template = EMPTY)
    public static void recipesLoad(GameTestHelper helper) {
        MinecraftServer server = helper.getLevel().getServer();
        for (String recipe : new String[]{"tray", "cigarette", "herbal_roll", "dried_herb_smoking",
                "white_crystal_oil_v_mixing_manual_only", "iodine_v_washing_manual_only"}) {
            helper.assertTrue(server.getRecipeManager().byKey(Substance.resource(recipe)).isPresent(),
                    "missing recipe " + recipe);
        }
        // Create is not installed on the test server, so its recipes must be filtered out by their conditions.
        helper.assertFalse(server.getRecipeManager().byKey(Substance.resource("mixing/white_crystal_oil_mixing")).isPresent(),
                "Create recipe loaded without Create");
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public static void advancementsLoad(GameTestHelper helper) {
        MinecraftServer server = helper.getLevel().getServer();
        for (String advancement : new String[]{"substance", "pipe/full_pipe", "herb/place_herb", "misc/all_effects"}) {
            helper.assertTrue(server.getAdvancements().get(Substance.resource(advancement)) != null,
                    "missing advancement " + advancement);
        }
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public static void tagsLoad(GameTestHelper helper) {
        helper.assertTrue(isIn(ModItems.HERB_SEEDS.get(), ResourceLocation.fromNamespaceAndPath("c", "seeds")),
                "herb seeds missing from c:seeds");
        helper.assertTrue(isIn(ModItems.CIGARETTE.get(), Substance.resource("smokables")),
                "cigarette missing from substance:smokables");
        helper.assertTrue(BuiltInRegistries.ENTITY_TYPE.wrapAsHolder(EntityType.ZOMBIE)
                        .is(TagKey.create(Registries.ENTITY_TYPE, Substance.resource("zombies"))),
                "zombie missing from substance:zombies");
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public static void lootPatchesApply(GameTestHelper helper) {
        LootTable pyramid = helper.getLevel().getServer().reloadableRegistries().getLootTable(
                ResourceKey.create(Registries.LOOT_TABLE, ResourceLocation.withDefaultNamespace("chests/desert_pyramid")));
        helper.assertTrue(pyramid.getPool("substance:chili_pyramid_loot") != null,
                "chili pool missing from the desert pyramid");

        LootTable trayShatter = helper.getLevel().getServer().reloadableRegistries().getLootTable(
                ResourceKey.create(Registries.LOOT_TABLE, Substance.resource("gameplay/white_oil_tray_shatter")));
        helper.assertTrue(trayShatter != LootTable.EMPTY, "substance loot tables did not load");
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public static void brewingRecipesRegistered(GameTestHelper helper) {
        ItemStack awkward = PotionContents.createItemStack(Items.POTION, Potions.AWKWARD);
        helper.assertTrue(helper.getLevel().potionBrewing().hasMix(awkward, new ItemStack(ModItems.HERB_BUD.get())),
                "herb bud does not brew relaxation");
        ItemStack relaxation = PotionContents.createItemStack(Items.POTION, ModPotions.RELAXATION.basePotion());
        helper.assertTrue(helper.getLevel().potionBrewing().hasMix(relaxation, new ItemStack(Items.REDSTONE)),
                "relaxation cannot be extended");
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public static void clericSellsBubblePipe(GameTestHelper helper) {
        Villager trader = new Villager(EntityType.VILLAGER, helper.getLevel());
        boolean found = false;
        for (VillagerTrades.ItemListing listing : VillagerTrades.TRADES.get(VillagerProfession.CLERIC).get(1)) {
            MerchantOffer offer;
            try {
                offer = listing.getOffer(trader, helper.getLevel().getRandom());
            } catch (RuntimeException e) {
                continue;
            }
            if (offer != null && offer.getResult().is(ModItems.BUBBLE_PIPE.get())) {
                found = true;
            }
        }
        helper.assertTrue(found, "clerics do not sell bubble pipes");
        helper.succeed();
    }

    private static boolean isIn(Item item, ResourceLocation tag) {
        return BuiltInRegistries.ITEM.wrapAsHolder(item).is(TagKey.create(Registries.ITEM, tag));
    }
}
