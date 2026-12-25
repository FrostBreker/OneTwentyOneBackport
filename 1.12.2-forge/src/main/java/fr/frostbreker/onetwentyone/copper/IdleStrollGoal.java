package fr.frostbreker.onetwentyone.copper;

import fr.frostbreker.onetwentyone.util.Later;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.entity.ai.RandomPositionGenerator;
import net.minecraft.util.math.Vec3d;

/** Between two rounds the golem takes a few steps, or waits for a moment. */
class IdleStrollGoal extends EntityAIBase {
    private final CopperGolem golem;
    private int waiting;

    IdleStrollGoal(CopperGolem golem) {
        this.golem = golem;
        this.setMutexBits(1);
    }

    @Override
    public boolean shouldExecute() {
        return this.golem.isResting() && !this.golem.isBeingRidden();
    }

    @Override
    public void startExecuting() {
        this.waiting = 0;
        Vec3d target = this.golem.getRNG().nextBoolean() ? RandomPositionGenerator.findRandomTarget(this.golem, 2, 2) : null;
        if (target == null) {
            this.waiting = Later.nextInt(this.golem.getRNG(), 30, 60);
        } else {
            this.golem.getNavigator().tryMoveToXYZ(target.x, target.y, target.z, 1.0D);
        }
    }

    @Override
    public boolean shouldContinueExecuting() {
        return this.golem.isResting() && (this.waiting > 0 || !this.golem.getNavigator().noPath());
    }

    @Override
    public void updateTask() {
        this.waiting--;
    }

    @Override
    public void resetTask() {
        this.golem.getNavigator().clearPath();
    }
}
