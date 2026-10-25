package jojoaky.substance.content.mob.equipment;

import jojoaky.substance.Substance;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSet;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.AddReloadListenerEvent;

import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public final class MobEquipmentRegistry {
    public static final String DIRECTORY = "mob_equipment";

    public static final LootContextParamSet MOB_EQUIPMENT_LOOT_PARAMS = LootContextParamSets.EQUIPMENT;

    private static volatile List<MobEquipment> equipmentDefinitions = List.of();

    private MobEquipmentRegistry() {
    }

    public static void initialize() {
        NeoForge.EVENT_BUS.addListener(MobEquipmentRegistry::addReloadListener);
    }

    private static void addReloadListener(AddReloadListenerEvent event) {
        event.addListener(new MobEquipmentReloadListener(MobEquipmentRegistry::replaceDefinitions));
    }

    public static void applyRandomEquipment(Mob mob) {
        if (!(mob.level() instanceof ServerLevel serverLevel)) {
            return;
        }

        Set<EquipmentSlot> assigned = EnumSet.noneOf(EquipmentSlot.class);
        for (MobEquipment definition : equipmentDefinitions) {
            if (!definition.matches(mob.getType())) {
                continue;
            }

            for (Map.Entry<EquipmentSlot, ResourceLocation> entry : definition.equipment().entrySet()) {
                EquipmentSlot slot = entry.getKey();
                if (definition.shouldSkipSlot(assigned.contains(slot), !mob.getItemBySlot(slot).isEmpty())) {
                    continue;
                }

                List<ItemStack> generated = generateItems(serverLevel, mob, entry.getValue());
                if (generated.size() == 1 && !generated.get(0).isEmpty()) {
                    mob.setItemSlot(slot, generated.get(0));
                    assigned.add(slot);
                } else if (generated.size() > 1) {
                    Substance.LOGGER.error(
                            "Mob equipment loot table {} for definition {} generated {} items; expected at most one.",
                            entry.getValue(), definition.id(), generated.size()
                    );
                }
            }
        }
    }

    private static List<ItemStack> generateItems(ServerLevel level, Mob mob, ResourceLocation id) {
        ResourceKey<LootTable> key = ResourceKey.create(Registries.LOOT_TABLE, id);
        LootTable lootTable = level.getServer().reloadableRegistries().getLootTable(key);
        LootParams params = new LootParams.Builder(level)
                .withParameter(LootContextParams.THIS_ENTITY, mob)
                .withParameter(LootContextParams.ORIGIN, mob.position())
                .create(MOB_EQUIPMENT_LOOT_PARAMS);
        return lootTable.getRandomItems(params);
    }

    private static void replaceDefinitions(List<MobEquipment> definitions) {
        equipmentDefinitions = List.copyOf(definitions);
    }
}
