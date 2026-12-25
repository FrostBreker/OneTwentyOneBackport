package fr.frostbreker.onetwentyone.compat.ai;

import fr.frostbreker.onetwentyone.common.compat.C;
import net.minecraft.entity.EntityCreature;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.entity.ai.RandomPositionGenerator;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;

import javax.annotation.Nullable;

/** Swims to a place of open water, as far as the water goes. */
public class RandomSwim extends EntityAIBase {
    private static final int[][] STEPS = {{1, 1}, {3, 3}, {5, 5}, {6, 5}, {7, 7}, {10, 7}};
    private static final int TRIES = 10;
    private final EntityCreature mob;
    private final double speed;
    private @Nullable Vec3d place;

    public RandomSwim(EntityCreature mob, double speed) {
        this.mob = mob;
        this.speed = speed;
        this.setMutexBits(1);
    }

    @Override
    public boolean shouldExecute() {
        this.place = this.mob.isInWater() && !this.mob.isBeingRidden() && this.mob.getNavigator().noPath() ? this.target() : null;
        return this.place != null;
    }

    @Override
    public boolean shouldContinueExecuting() {
        return !this.mob.getNavigator().noPath();
    }

    @Override
    public void startExecuting() {
        this.mob.getNavigator().tryMoveToXYZ(this.place.x, this.place.y, this.place.z, this.speed);
    }

    private @Nullable Vec3d target() {
        Vec3d reached = null;
        for (int[] step : STEPS) {
            Vec3d next = reached == null ? this.swimmable(step[0], step[1])
                    : this.mob.getPositionVector().add(C.multiply(reached.subtract(this.mob.getPositionVector()).normalize(), step[0], step[1], step[0]));
            if (next == null || !C.isWaterAt(this.mob.world, new BlockPos(next))) {
                return reached;
            }
            reached = next;
        }
        return reached;
    }

    private @Nullable Vec3d swimmable(int wide, int high) {
        Vec3d found = RandomPositionGenerator.findRandomTarget(this.mob, wide, high);
        for (int tries = 0; found != null && tries < TRIES && !C.isWaterAt(this.mob.world, new BlockPos(found)); tries++) {
            found = RandomPositionGenerator.findRandomTarget(this.mob, wide, high);
        }
        return found;
    }
}
