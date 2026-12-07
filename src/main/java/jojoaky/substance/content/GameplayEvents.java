package jojoaky.substance.content;

import jojoaky.substance.content.mob.MobUseConsumableGoal;
import jojoaky.substance.content.mob.equipment.MobEquipmentRegistry;
import jojoaky.substance.register.ModEffects;
import jojoaky.substance.register.ModTags;
import net.minecraft.server.TickTask;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.FireworkRocketItem;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.living.FinalizeSpawnEvent;
import net.neoforged.neoforge.event.entity.living.LivingChangeTargetEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

import java.util.Collections;
import java.util.Set;
import java.util.WeakHashMap;

public final class GameplayEvents {
    private static final Set<Mob> PENDING_EQUIPMENT = Collections.synchronizedSet(
            Collections.newSetFromMap(new WeakHashMap<>()));

    private GameplayEvents() {
    }

    public static void register(IEventBus gameBus) {
        gameBus.addListener(EventPriority.LOWEST, GameplayEvents::queueEquipment);
        gameBus.addListener(EventPriority.LOWEST, GameplayEvents::onMobJoin);
        gameBus.addListener(GameplayEvents::cancelRelaxedTarget);
        gameBus.addListener(GameplayEvents::forgetRelaxedTarget);
        gameBus.addListener(GameplayEvents::boostSurgeFlight);
        gameBus.addListener(GameplayEvents::applyKeenSpeed);
        gameBus.addListener(GameplayEvents::preventSurgeRocketBoost);
    }

    private static void queueEquipment(FinalizeSpawnEvent event) {
        if (!event.isSpawnCancelled()) {
            PENDING_EQUIPMENT.add(event.getEntity());
        }
    }

    private static void onMobJoin(EntityJoinLevelEvent event) {
        if (!(event.getEntity() instanceof Mob mob) || !(event.getLevel() instanceof ServerLevel level)) {
            return;
        }

        if (mob.getType().is(ModTags.EntityTypes.CAN_SMOKE)
                && mob.goalSelector.getAvailableGoals().stream()
                        .noneMatch(goal -> goal.getGoal() instanceof MobUseConsumableGoal)) {
            mob.goalSelector.addGoal(3, new MobUseConsumableGoal(mob));
        }

        if (PENDING_EQUIPMENT.remove(mob)) {
            // Complete vanilla spawn and entity insertion before evaluating equipment loot.
            var server = level.getServer();
            server.tell(new TickTask(server.getTickCount(), () -> {
                if (mob.isAlive() && mob.level() == level) {
                    MobEquipmentRegistry.applyRandomEquipment(mob);
                }
            }));
        }
    }

    private static void cancelRelaxedTarget(LivingChangeTargetEvent event) {
        LivingEntity target = event.getNewAboutToBeSetTarget();
        if (event.getTargetType() == LivingChangeTargetEvent.LivingTargetType.MOB_TARGET
                && target != null && ModEffects.RELAXATION.get().isAppliedTo(target)) {
            event.setCanceled(true);
        }
    }

    private static void forgetRelaxedTarget(EntityTickEvent.Pre event) {
        if (event.getEntity() instanceof Mob mob && mob.getTarget() != null
                && ModEffects.RELAXATION.get().isAppliedTo(mob.getTarget())) {
            mob.setTarget(null);
        }
    }

    private static void boostSurgeFlight(PlayerTickEvent.Post event) {
        ModEffects.SURGE.get().applyElytraBoost(event.getEntity());
    }

    private static void applyKeenSpeed(PlayerEvent.BreakSpeed event) {
        event.setNewSpeed(ModEffects.KEEN.get().applyMiningSpeed(event.getEntity(), event.getNewSpeed()));
    }

    private static void preventSurgeRocketBoost(PlayerInteractEvent.RightClickItem event) {
        if (event.getItemStack().getItem() instanceof FireworkRocketItem
                && ModEffects.SURGE.get().isFlyingWithoutUsableElytra(event.getEntity())) {
            event.setCancellationResult(InteractionResult.FAIL);
            event.setCanceled(true);
        }
    }
}
