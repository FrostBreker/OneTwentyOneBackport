package fr.frostbreker.onetwentyone.mounts;

import fr.frostbreker.onetwentyone.common.compat.C;
import net.minecraft.entity.EntityCreature;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.entity.ai.RandomPositionGenerator;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;

/** Runs from place to place for 5 to 6 seconds after a hit, or to the nearest water when on fire. */
public class PanicAwhileGoal extends EntityAIBase {
    private final EntityCreature mob;
    private final double speed;
    private int ticksLeft;
    private boolean running;

    public PanicAwhileGoal(EntityCreature mob, double speed) {
        this.mob = mob;
        this.speed = speed;
        this.setMutexBits(5);
    }

    public boolean isRunning() {
        return this.running;
    }

    @Override
    public boolean shouldExecute() {
        return this.mob.getLastDamageSource() != null
                && (this.mob.getRevengeTarget() != null || this.mob.isBurning());
    }

    @Override
    public boolean shouldContinueExecuting() {
        return this.ticksLeft > 0;
    }

    @Override
    public void startExecuting() {
        this.running = true;
        this.ticksLeft = 100 + this.mob.getRNG().nextInt(21);
        this.mob.getNavigator().clearPath();
    }

    @Override
    public void resetTask() {
        this.running = false;
        this.mob.getNavigator().clearPath();
    }

    @Override
    public void updateTask() {
        this.ticksLeft--;
        if (!this.mob.getNavigator().noPath()) {
            return;
        }
        Vec3d target = this.mob.isBurning() ? this.findWater() : null;
        if (target == null) {
            target = RandomPositionGenerator.findRandomTarget(this.mob, 5, 4);
        }
        if (target != null) {
            this.mob.getNavigator().tryMoveToXYZ(target.x, target.y, target.z, this.speed);
        }
    }

    private Vec3d findWater() {
        BlockPos center = this.mob.getPosition();
        BlockPos best = null;
        for (BlockPos pos : BlockPos.getAllInBoxMutable(center.add(-5, -1, -5), center.add(5, 1, 5))) {
            if (C.isWaterAt(this.mob.world, pos) && (best == null || pos.distanceSq(center) < best.distanceSq(center))) {
                best = pos.toImmutable();
            }
        }
        return best == null ? null : C.atBottomCenterOf(best);
    }
}
