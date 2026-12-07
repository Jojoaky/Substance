package jojoaky.substance.content.flask;

import jojoaky.substance.register.ModItems;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.registries.DeferredItem;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.Supplier;

public class ModFlasks {
    public record FlaskEntry(Supplier<? extends FlowingFluid> fluidSupplier, DeferredItem<FilledFlaskItem> itemHolder,
                             Supplier<? extends Block> blockSupplier, int tint) {
        public FlowingFluid still() { return fluidSupplier.get(); }
        public FilledFlaskItem flask() { return itemHolder.get(); }
        public Block block() { return blockSupplier.get(); }
    }

    public static final DeferredItem<EmptyFlaskItem> EMPTY_FLASK = ModItems.REGISTRY.register("flask",
            () -> new EmptyFlaskItem(new Item.Properties().stacksTo(16)));

    private static final List<FlaskEntry> ENTRIES = new ArrayList<>();
    public static final List<FlaskEntry> ALL_FLASK_ENTRIES = Collections.unmodifiableList(ENTRIES);

    public static final DeferredItem<FilledFlaskItem> WATER_FLASK =
            registerFlask("water", () -> Fluids.WATER, () -> Blocks.WATER, 0xFF4F96F4, false);
    public static final DeferredItem<FilledFlaskItem> LAVA_FLASK =
            registerFlask("lava", () -> Fluids.LAVA, () -> Blocks.LAVA, 0, true);

    public static DeferredItem<FilledFlaskItem> registerForChemicalFluid(String name, Supplier<? extends FlowingFluid> still,
                                                                        Supplier<? extends Block> block, int tint) {
        return registerFlask(name, still, block, tint, false);
    }

    private static DeferredItem<FilledFlaskItem> registerFlask(String name, Supplier<? extends FlowingFluid> still,
                                                               Supplier<? extends Block> block, int tint, boolean customModel) {
        var flask = ModItems.REGISTRY.register(name + "_flask", () -> new FilledFlaskItem(still.get(),
                new Item.Properties().craftRemainder(EMPTY_FLASK.get()).stacksTo(16), tint, customModel));
        ENTRIES.add(new FlaskEntry(still, flask, block, tint));
        return flask;
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerItem(Capabilities.FluidHandler.ITEM, (stack, context) -> new FlaskFluidHandler(stack), EMPTY_FLASK);
        for (FlaskEntry entry : ALL_FLASK_ENTRIES) {
            event.registerItem(Capabilities.FluidHandler.ITEM, (stack, context) -> new FlaskFluidHandler(stack), entry.itemHolder());
        }
    }

    public static void addToCreativeTab(CreativeModeTab.Output output) {
        output.accept(EMPTY_FLASK);
        for (FlaskEntry entry : ALL_FLASK_ENTRIES) {
            output.accept(entry.itemHolder());
        }
    }
}
