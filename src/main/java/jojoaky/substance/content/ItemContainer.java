package jojoaky.substance.content;

import com.mojang.serialization.Dynamic;
import net.minecraft.SharedConstants;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.util.datafix.DataFixers;
import net.minecraft.util.datafix.fixes.References;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.component.ItemContainerContents;

public class ItemContainer extends SimpleContainer {
    private static final String LEGACY_INVENTORY = "Inventory";
    private static final int FABRIC_DATA_VERSION = 3465;

    private final ItemStack stack;

    public ItemContainer(ItemStack stack, int size, HolderLookup.Provider registries) {
        super(size);
        this.stack = stack;
        ItemContainerContents contents = stack.get(DataComponents.CONTAINER);
        if (contents != null) {
            contents.copyInto(getItems());
        } else {
            readLegacyInventory(registries);
        }
    }

    public static boolean isEmpty(ItemStack stack) {
        ItemContainerContents contents = stack.get(DataComponents.CONTAINER);
        if (contents != null) {
            return contents.nonEmptyStream().findAny().isEmpty();
        }
        CustomData legacy = stack.get(DataComponents.CUSTOM_DATA);
        return legacy == null || !legacy.contains(LEGACY_INVENTORY)
                || legacy.copyTag().getList(LEGACY_INVENTORY, Tag.TAG_COMPOUND).isEmpty();
    }

    private void readLegacyInventory(HolderLookup.Provider registries) {
        CustomData legacy = stack.get(DataComponents.CUSTOM_DATA);
        if (legacy == null || !legacy.contains(LEGACY_INVENTORY)) {
            return;
        }

        // Minecraft leaves the nested Fabric stacks in custom_data when upgrading the outer stack.
        ListTag inventory = legacy.copyTag().getList(LEGACY_INVENTORY, Tag.TAG_COMPOUND);
        int dataVersion = SharedConstants.getCurrentVersion().getDataVersion().getVersion();
        for (int i = 0; i < inventory.size(); i++) {
            CompoundTag entry = inventory.getCompound(i);
            int slot = entry.getByte("Slot") & 255;
            if (slot < getContainerSize()) {
                entry.remove("Slot");
                Tag upgraded = DataFixers.getDataFixer().update(
                        References.ITEM_STACK, new Dynamic<>(NbtOps.INSTANCE, entry),
                        FABRIC_DATA_VERSION, dataVersion).getValue();
                ItemStack.parse(registries, upgraded).ifPresent(item -> getItems().set(slot, item));
            }
        }
    }

    @Override
    public void setChanged() {
        writeContents();
        super.setChanged();
    }

    public void writeContents() {
        ItemContainerContents contents = ItemContainerContents.fromItems(getItems());
        if (contents == ItemContainerContents.EMPTY) {
            stack.remove(DataComponents.CONTAINER);
        } else {
            stack.set(DataComponents.CONTAINER, contents);
        }

        CustomData legacy = stack.get(DataComponents.CUSTOM_DATA);
        if (legacy != null && legacy.contains(LEGACY_INVENTORY)) {
            CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> tag.remove(LEGACY_INVENTORY));
        }
    }
}
