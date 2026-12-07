package jojoaky.substance.register;

import jojoaky.substance.Substance;
import jojoaky.substance.content.flask.ModFlasks;
import jojoaky.substance.content.tray.EmptyTrayBlock;
import jojoaky.substance.content.tray.EmptyTrayItem;
import jojoaky.substance.content.tray.TrayBlock;
import jojoaky.substance.content.tray.TrayItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.FlowingFluid;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;
import org.jetbrains.annotations.Nullable;

import java.util.function.Supplier;

public class ModTrays {
    public record TrayEntry(Supplier<FlowingFluid> fluidSupplier, Supplier<? extends Item> flaskSupplier,
                            DeferredItem<TrayItem> itemHolder, DeferredBlock<TrayBlock> blockHolder) {
        public FlowingFluid fluid() { return fluidSupplier.get(); }
        public Item filledFlask() { return flaskSupplier.get(); }
        public Item emptyFlask() { return ModFlasks.EMPTY_FLASK.get(); }
        public TrayItem filledTray() { return itemHolder.get(); }
        public TrayBlock block() { return blockHolder.get(); }
    }

    public static final DeferredBlock<EmptyTrayBlock> EMPTY_TRAY = ModBlocks.REGISTRY.register("tray",
            () -> new EmptyTrayBlock(trayProperties()));
    public static final DeferredItem<EmptyTrayItem> EMPTY_TRAY_ITEM = ModItems.REGISTRY.register("tray",
            () -> new EmptyTrayItem(EMPTY_TRAY.get(), new Item.Properties().stacksTo(16)));

    public static final TrayEntry WHITE_CRYSTAL_OIL = register("white_oil_tray",
            ModFluids.WHITE_CRYSTAL_OIL, ModFluids.WHITE_CRYSTAL_OIL_FLASK);
    public static final TrayEntry BLUE_CRYSTAL_OIL = register("blue_oil_tray",
            ModFluids.BLUE_CRYSTAL_OIL, ModFluids.BLUE_CRYSTAL_OIL_FLASK);

    private static TrayEntry register(String name, Supplier<FlowingFluid> fluid, Supplier<? extends Item> flask) {
        var block = ModBlocks.REGISTRY.register(name, () -> new TrayBlock(trayProperties(),
                flask, ModFlasks.EMPTY_FLASK, Substance.resource("gameplay/" + name + "_shatter")));
        var item = ModItems.REGISTRY.register(name, () -> new TrayItem(block.get(), new Item.Properties()
                .stacksTo(16).craftRemainder(EMPTY_TRAY_ITEM.get())));
        return new TrayEntry(fluid, flask, item, block);
    }

    private static BlockBehaviour.Properties trayProperties() {
        return BlockBehaviour.Properties.of().sound(SoundType.METAL).strength(0.5F).noOcclusion();
    }

    public static @Nullable TrayEntry getForFlask(Item item) {
        if (item == WHITE_CRYSTAL_OIL.filledFlask()) return WHITE_CRYSTAL_OIL;
        if (item == BLUE_CRYSTAL_OIL.filledFlask()) return BLUE_CRYSTAL_OIL;
        return null;
    }
}