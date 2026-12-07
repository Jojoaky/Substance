package jojoaky.substance.register;

import jojoaky.substance.Substance;
import jojoaky.substance.content.chemical_fluid.ChemicalBucket;
import jojoaky.substance.content.chemical_fluid.ChemicalFluid;
import jojoaky.substance.content.chemical_fluid.ChemicalFluidBlock;
import jojoaky.substance.content.flask.FilledFlaskItem;
import jojoaky.substance.content.flask.ModFlasks;
import net.minecraft.core.registries.Registries;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.common.SoundActions;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.fluids.FluidType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

import java.util.List;
import java.util.function.Supplier;

public class ModFluids {
    public static final DeferredRegister<Fluid> FLUIDS = DeferredRegister.create(Registries.FLUID, Substance.MOD_ID);
    public static final DeferredRegister<FluidType> TYPES = DeferredRegister.create(NeoForgeRegistries.Keys.FLUID_TYPES, Substance.MOD_ID);

    public static final class ChemicalFluidSet {
        private final DeferredHolder<FluidType, FluidType> type;
        private final DeferredHolder<Fluid, FlowingFluid> still;
        private final DeferredHolder<Fluid, FlowingFluid> flowing;
        private final Supplier<? extends Block> block;
        private final Supplier<? extends Item> bucket;
        private final DeferredItem<FilledFlaskItem> flask;
        private final int tint;

        private ChemicalFluidSet(String name, float thickness, float toxicity, int tint) {
            this.tint = tint;
            type = TYPES.register(name, () -> new FluidType(FluidType.Properties.create()
                    .descriptionId("block.substance." + name)
                    .canPushEntity(false)
                    .canSwim(false)
                    .canDrown(false)
                    .sound(SoundActions.BUCKET_FILL, SoundEvents.BUCKET_FILL)
                    .sound(SoundActions.BUCKET_EMPTY, SoundEvents.BUCKET_EMPTY)));
            still = FLUIDS.register(name, () -> new ChemicalFluid.Source(thickness,
                    this::still, this::flowing, this::block, this::bucket, this::type));
            flowing = FLUIDS.register("flowing_" + name, () -> new ChemicalFluid.Flowing(thickness,
                    this::still, this::flowing, this::block, this::bucket, this::type));
            block = ModBlocks.REGISTRY.register(name, () -> new ChemicalFluidBlock(still(),
                    BlockBehaviour.Properties.ofFullCopy(Blocks.WATER), toxicity));
            bucket = ModItems.REGISTRY.register(name + "_bucket", () -> new ChemicalBucket(still(),
                    new Item.Properties().craftRemainder(Items.BUCKET).stacksTo(1), tint));
            flask = ModFlasks.registerForChemicalFluid(name, still, block, tint);
        }

        public FlowingFluid still() { return still.get(); }
        public FlowingFluid flowing() { return flowing.get(); }
        public Block block() { return block.get(); }
        public Item bucket() { return bucket.get(); }
        public FilledFlaskItem flask() { return flask.get(); }
        public FluidType type() { return type.get(); }
        public int tint() { return tint; }
    }

    public static final ChemicalFluidSet phenylaceticAcid = new ChemicalFluidSet("phenylacetic_acid", 1.0f, 1.2f, 0xFFe8d9b0);
    public static final ChemicalFluidSet aceticAnhydride = new ChemicalFluidSet("acetic_anhydride", 1.0f, 2.5f, 0xFFf5e8c7);
    public static final ChemicalFluidSet methanol = new ChemicalFluidSet("methanol", 1.0f, 3.5f, 0xFFa8d4ff);
    public static final ChemicalFluidSet methylamine = new ChemicalFluidSet("methylamine", 1.0f, 3.0f, 0xFFb0ffe8);
    public static final ChemicalFluidSet phenylacetone = new ChemicalFluidSet("phenylacetone", 1.0f, 0.8f, 0xFFffe0a0);
    public static final ChemicalFluidSet ammonia = new ChemicalFluidSet("ammonia", 0.75f, 4.2f, 0xFFd0f0ff);
    public static final ChemicalFluidSet whiteCrystalOil = new ChemicalFluidSet("white_crystal_oil", 2.0f, 3.8f, 0xFFf8f8f8);
    public static final ChemicalFluidSet blueCrystalOil = new ChemicalFluidSet("blue_crystal_oil", 2.0f, 4.0f, 0xFF40c0ff);

    public static final DeferredHolder<Fluid, FlowingFluid> PHENYLACETIC_ACID = phenylaceticAcid.still;
    public static final DeferredHolder<Fluid, FlowingFluid> ACETIC_ANHYDRIDE = aceticAnhydride.still;
    public static final DeferredHolder<Fluid, FlowingFluid> METHANOL = methanol.still;
    public static final DeferredHolder<Fluid, FlowingFluid> METHYLAMINE = methylamine.still;
    public static final DeferredHolder<Fluid, FlowingFluid> PHENYLACETONE = phenylacetone.still;
    public static final DeferredHolder<Fluid, FlowingFluid> AMMONIA = ammonia.still;
    public static final DeferredHolder<Fluid, FlowingFluid> WHITE_CRYSTAL_OIL = whiteCrystalOil.still;
    public static final DeferredHolder<Fluid, FlowingFluid> BLUE_CRYSTAL_OIL = blueCrystalOil.still;

    public static final DeferredItem<FilledFlaskItem> METHANOL_FLASK = methanol.flask;
    public static final DeferredItem<FilledFlaskItem> WHITE_CRYSTAL_OIL_FLASK = whiteCrystalOil.flask;
    public static final DeferredItem<FilledFlaskItem> BLUE_CRYSTAL_OIL_FLASK = blueCrystalOil.flask;

    public static final List<ChemicalFluidSet> ALL_FLUIDS = List.of(phenylaceticAcid, aceticAnhydride, methanol,
            methylamine, phenylacetone, ammonia, whiteCrystalOil, blueCrystalOil);

    static void addToCreativeTab(CreativeModeTab.Output output) {
        ALL_FLUIDS.forEach(fluid -> output.accept(fluid.bucket()));
    }

    public static void addBucketsToToolsTab(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() != CreativeModeTabs.TOOLS_AND_UTILITIES) return;
        for (ChemicalFluidSet fluid : ALL_FLUIDS) {
            event.insertAfter(new ItemStack(Items.MILK_BUCKET), new ItemStack(fluid.bucket()),
                    CreativeModeTab.TabVisibility.PARENT_AND_SEARCH_TABS);
        }
    }
}
