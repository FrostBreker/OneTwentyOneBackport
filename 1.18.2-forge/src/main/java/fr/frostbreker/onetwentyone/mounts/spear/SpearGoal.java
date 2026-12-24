package fr.frostbreker.onetwentyone.mounts.spear;

import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.Goal;

import java.util.EnumSet;

/** A monster with a spear runs at its target, goes through, turns and comes again. */
public class SpearGoal extends Goal {
    private final PathfinderMob mob;
    private SpearTactics tactics;

    public SpearGoal(PathfinderMob mob) {
        this.mob = mob;
        this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    private boolean isArmed() {
        return this.mob.getTarget() != null && this.mob.getMainHandItem().getItem() instanceof SpearItem;
    }

    @Override
    public boolean canUse() {
        return this.isArmed() && !this.mob.isUsingItem();
    }

    @Override
    public boolean canContinueToUse() {
        return this.tactics != null && !this.tactics.isDone() && this.isArmed();
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    @Override
    public void start() {
        this.mob.setAggressive(true);
        this.tactics = new SpearTactics();
    }

    @Override
    public void stop() {
        this.mob.getNavigation().stop();
        this.mob.setAggressive(false);
        this.mob.stopUsingItem();
        this.tactics = null;
    }

    @Override
    public void tick() {
        if (this.tactics != null && this.mob.getTarget() != null) {
            this.mob.lookAt(this.mob.getTarget(), 30.0F, 30.0F);
            this.mob.getLookControl().setLookAt(this.mob.getTarget(), 30.0F, 30.0F);
            this.tactics.tick(this.mob, this.mob.getTarget());
        }
    }
}
