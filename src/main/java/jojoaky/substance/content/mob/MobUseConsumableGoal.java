package jojoaky.substance.content.mob;

import jojoaky.substance.Config;
import jojoaky.substance.content.consumable.framework.ConsumableItem;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.Goal;

import java.util.EnumSet;

public class MobUseConsumableGoal extends Goal {
    private final Mob mob;
    private InteractionHand activeHand;
    private int checkCooldown;

    public MobUseConsumableGoal(Mob mob) {
        this.mob = mob;
        setFlags(EnumSet.of(Flag.MOVE, Flag.JUMP));
    }

    @Override
    public boolean canUse() {
        if (mob.isUsingItem() || --checkCooldown > 0) {
            return false;
        }

        int interval = Math.max(1, Config.gameplay().mobUseAttemptInterval());
        checkCooldown = mob.getRandom().nextInt(interval);

        if (mob.getMainHandItem().getItem() instanceof ConsumableItem) {
            activeHand = InteractionHand.MAIN_HAND;
            return true;
        }
        if (mob.getOffhandItem().getItem() instanceof ConsumableItem) {
            activeHand = InteractionHand.OFF_HAND;
            return true;
        }
        return false;
    }

    @Override
    public void start() {
        if (activeHand != null) {
            mob.startUsingItem(activeHand);
        }
    }

    @Override
    public boolean canContinueToUse() {
        return mob.isUsingItem();
    }
}
