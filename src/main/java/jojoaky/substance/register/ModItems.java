package jojoaky.substance.register;

import jojoaky.substance.Substance;
import jojoaky.substance.content.consumable.*;
import jojoaky.substance.content.gas_bottle.EmptyGasBottleItem;
import jojoaky.substance.content.gas_bottle.FilledGasBottleItem;
import jojoaky.substance.content.pipe.PipeItem;
import jojoaky.substance.content.tray.EmptyTrayItem;
import jojoaky.substance.content.tray.TrayItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemNameBlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModItems {
    public static final DeferredRegister.Items REGISTRY = DeferredRegister.createItems(Substance.MOD_ID);

    private static final int WOODEN_PIPE_DURABILITY = 2048;
    private static final int BUBBLE_PIPE_DURABILITY = 512;

    // --- consumables ---
    public static final DeferredItem<? extends Item> WHITE_CRYSTALS = REGISTRY.register("white_crystals", () ->
            new CrystalsItem(
                    new Item.Properties()
                            .stacksTo(16)
                            .rarity(Rarity.UNCOMMON),
                    CrystalsItem.Type.WHITE
            )
    );

    public static final DeferredItem<? extends Item> WHITE_CRYSTALS_CHILI = REGISTRY.register("white_crystals_chili", () ->
            new CrystalsItem(
                    new Item.Properties()
                            .stacksTo(16)
                            .rarity(Rarity.RARE),
                    CrystalsItem.Type.WHITE_CHILI
            )
    );

    public static final DeferredItem<? extends Item> BLUE_CRYSTALS = REGISTRY.register("blue_crystals", () ->
            new CrystalsItem(
                    new Item.Properties()
                            .stacksTo(16)
                            .rarity(Rarity.EPIC),
                    CrystalsItem.Type.BLUE
            )
    );

    public static final DeferredItem<? extends Item> HERBAL_ROLL = REGISTRY.register("herbal_roll", () ->
            new JointItem(new Item.Properties()
                    .stacksTo(1)
                    .rarity(Rarity.UNCOMMON)
            )
    );

    public static final DeferredItem<? extends Item> THICK_HERBAL_ROLL = REGISTRY.register("thick_herbal_roll", () ->
            new ThickJointItem(new Item.Properties()
                    .stacksTo(1)
                    .rarity(Rarity.RARE)
            )
    );

    public static final DeferredItem<? extends Item> CIGARETTE = REGISTRY.register("cigarette", () ->
            new CigaretteItem(new Item.Properties()
                    .stacksTo(1)
                    .rarity(Rarity.RARE)
            )
    );

    public static final DeferredItem<? extends Item> WOODEN_PIPE = REGISTRY.register("wooden_pipe", () ->
            new PipeItem(
                    new Item.Properties()
                            .stacksTo(1)
                            .rarity(Rarity.RARE)
                            .durability(WOODEN_PIPE_DURABILITY)
            )
    );

    public static final DeferredItem<? extends Item> BUBBLE_PIPE = REGISTRY.register("bubble_pipe", () ->
            new PipeItem(
                    new Item.Properties()
                            .stacksTo(1)
                            .rarity(Rarity.RARE)
                            .durability(BUBBLE_PIPE_DURABILITY)
            )
    );


    // --- production ---
    public static final DeferredItem<EmptyTrayItem> TRAY = ModTrays.EMPTY_TRAY_ITEM;
    public static final DeferredItem<TrayItem> WHITE_OIL_TRAY = ModTrays.WHITE_CRYSTAL_OIL.itemHolder();
    public static final DeferredItem<TrayItem> BLUE_OIL_TRAY = ModTrays.BLUE_CRYSTAL_OIL.itemHolder();

    public static final DeferredItem<? extends Item> SCULK_CATALYST_CRYSTAL = REGISTRY.register("sculk_catalyst_crystal", () ->
            new Item(new Item.Properties()) {
                @Override
                public ItemStack getCraftingRemainingItem(ItemStack stack) {
                    return new ItemStack(this);
                }

                @Override
                public boolean hasCraftingRemainingItem(ItemStack stack) {
                    return true;
                }
            }
    );

    // --- chemicals ---
    public static final DeferredItem<? extends Item> CYANIDE = REGISTRY.register("cyanide", () ->
            new Item(new Item.Properties())
    );

    public static final DeferredItem<? extends Item> IODINE = REGISTRY.register("iodine", () ->
            new Item(new Item.Properties())
    );

    public static final DeferredItem<? extends Item> PSEUDO = REGISTRY.register("pseudoephedrine", () ->
            new Item(new Item.Properties())
    );

    public static final DeferredItem<? extends Item> WHITE_PHOSPHORUS = REGISTRY.register("white_phosphorus", () ->
            new Item(new Item.Properties())
    );

    public static final DeferredItem<? extends Item> RED_PHOSPHORUS = REGISTRY.register("red_phosphorus", () ->
            new Item(new Item.Properties())
    );

    // plants
    public static final DeferredItem<? extends Item> HERB_SEEDS = REGISTRY.register("herb_seeds", () ->
            new ItemNameBlockItem(ModBlocks.LARGE_HERB.get(), new Item.Properties())
    );

    public static final DeferredItem<? extends Item> HERB_BUD = REGISTRY.register("herb_bud", () ->
            new Item(new Item.Properties())
    );

    public static final DeferredItem<? extends Item> DRIED_HERB_BUD = REGISTRY.register("dried_herb_bud", () ->
            new Item(new Item.Properties())
    );

    public static final DeferredItem<? extends Item> EPHEDRA_SEEDS = REGISTRY.register("ephedra_seeds", () ->
            new ItemNameBlockItem(ModBlocks.EPHEDRA_CROP.get(), new Item.Properties())
    );

    public static final DeferredItem<? extends Item> EPHEDRA_BUNDLE = REGISTRY.register("ephedra_bundle", () ->
            new Item(new Item.Properties())
    );

    public static final DeferredItem<? extends Item> CHILI_SEEDS = REGISTRY.register("chili_seeds", () ->
            new ItemNameBlockItem(ModBlocks.CHILI_CROP.get(), new Item.Properties())
    );

    public static final DeferredItem<? extends Item> CHILI_PEPPER = REGISTRY.register("chili_pepper", () ->
            new Item(new Item.Properties().food(
                    new net.minecraft.world.food.FoodProperties.Builder()
                            .nutrition(1)
                            .saturationModifier(0.2f)
                            .fast()
                            .build()
            ))
    );

    public static final DeferredItem<? extends Item> TOBACCO_SEEDS = REGISTRY.register("tobacco_seeds", () ->
            new ItemNameBlockItem(ModBlocks.TOBACCO.get(), new Item.Properties())
    );

    public static final DeferredItem<? extends Item> RIPE_TOBACCO_LEAF = REGISTRY.register("ripe_tobacco_leaf", () ->
            new Item(new Item.Properties())
    );

    public static final DeferredItem<? extends Item> DRIED_TOBACCO_LEAF = REGISTRY.register("dried_tobacco_leaf", () ->
            new Item(new Item.Properties())
    );


    // gas bottles

    public static final DeferredItem<? extends Item> GAS_BOTTLE = REGISTRY.register("gas_bottle", () ->
            new EmptyGasBottleItem(new Item.Properties()
                    .stacksTo(16)
            )
    );

    public static final DeferredItem<? extends Item> GAS_BOTTLE_OXYGEN = REGISTRY.register("gas_bottle_oxygen", () ->
            new FilledGasBottleItem(new Item.Properties()
                    .craftRemainder(GAS_BOTTLE.get())
                    .stacksTo(16)
            )
    );

    public static final DeferredItem<? extends Item> GAS_BOTTLE_HYDROGEN = REGISTRY.register("gas_bottle_hydrogen", () ->
            new FilledGasBottleItem(new Item.Properties()
                    .craftRemainder(GAS_BOTTLE.get())
                    .stacksTo(16)
            )
    );

    public static final DeferredItem<? extends Item> GAS_BOTTLE_NITROGEN = REGISTRY.register("gas_bottle_nitrogen", () ->
            new FilledGasBottleItem(new Item.Properties()
                    .craftRemainder(GAS_BOTTLE.get())
                    .stacksTo(16)
            )
    );

    static void addToCreativeTab(CreativeModeTab.Output output) {
        // consumables
        output.accept(WHITE_CRYSTALS);
        output.accept(WHITE_CRYSTALS_CHILI);
        output.accept(BLUE_CRYSTALS);
        output.accept(HERBAL_ROLL);
        output.accept(THICK_HERBAL_ROLL);
        output.accept(CIGARETTE);
        output.accept(BUBBLE_PIPE);
        output.accept(WOODEN_PIPE);

        // tools
        output.accept(TRAY);
        output.accept(WHITE_OIL_TRAY);
        output.accept(BLUE_OIL_TRAY);
        output.accept(SCULK_CATALYST_CRYSTAL);

        // plants
        output.accept(EPHEDRA_BUNDLE);
        output.accept(EPHEDRA_SEEDS);
        output.accept(CHILI_PEPPER);
        output.accept(CHILI_SEEDS);
        output.accept(HERB_BUD);
        output.accept(DRIED_HERB_BUD);
        output.accept(HERB_SEEDS);
        output.accept(RIPE_TOBACCO_LEAF);
        output.accept(DRIED_TOBACCO_LEAF);
        output.accept(TOBACCO_SEEDS);

        // chemicals
        output.accept(CYANIDE);
        output.accept(IODINE);
        output.accept(PSEUDO);
        output.accept(WHITE_PHOSPHORUS);
        output.accept(RED_PHOSPHORUS);

        output.accept(GAS_BOTTLE);
        output.accept(GAS_BOTTLE_OXYGEN);
        output.accept(GAS_BOTTLE_HYDROGEN);
        output.accept(GAS_BOTTLE_NITROGEN);
    }

}
