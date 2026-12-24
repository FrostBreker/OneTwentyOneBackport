package fr.frostbreker.onetwentyone.copper;

import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.util.LandRandomPos;
import net.minecraft.world.phys.Vec3;

import java.util.EnumSet;

/** Between two rounds the golem takes a few steps, or waits for a moment. */
class IdleStrollGoal extends Goal {
    private final CopperGolem golem;
    private int waiting;

    IdleStrollGoal(CopperGolem golem) {
        this.golem = golem;
        this.setFlags(EnumSet.of(Flag.MOVE));
    }

    @Override
    public boolean canUse() {
        return this.golem.isResting() && !this.golem.isVehicle();
    }

    @Override
    public void start() {
        this.waiting = 0;
        Vec3 target = this.golem.getRandom().nextBoolean() ? LandRandomPos.getPos(this.golem, 2, 2) : null;
        if (target == null) {
            this.waiting = this.adjustedTickDelay(this.golem.getRandom().nextInt(30, 60));
        } else {
            this.golem.getNavigation().moveTo(target.x, target.y, target.z, 1.0D);
        }
    }

    @Override
    public boolean canContinueToUse() {
        return this.golem.isResting() && (this.waiting > 0 || !this.golem.getNavigation().isDone());
    }

    @Override
    public void tick() {
        this.waiting--;
    }

    @Override
    public void stop() {
        this.golem.getNavigation().stop();
    }
}
