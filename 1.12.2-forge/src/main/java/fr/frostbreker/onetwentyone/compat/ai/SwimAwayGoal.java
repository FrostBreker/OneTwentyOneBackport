package fr.frostbreker.onetwentyone.compat.ai;

import net.minecraft.entity.EntityCreature;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.entity.ai.RandomPositionGenerator;
import net.minecraft.util.math.Vec3d;

/** Flees for some seconds after a blow. */
public class SwimAwayGoal extends EntityAIBase {
    private static final int TICKS = 100;
    private static final int SPREAD = 21;
    private final EntityCreature mob;
    private final double speed;
    private int left;

    public SwimAwayGoal(EntityCreature mob, double speed) {
        this.mob = mob;
        this.speed = speed;
        this.setMutexBits(1);
    }

    @Override
    public boolean shouldExecute() {
        return this.mob.hurtTime > 0;
    }

    @Override
    public boolean shouldContinueExecuting() {
        return this.left > 0;
    }

    @Override
    public void startExecuting() {
        this.left = TICKS + this.mob.getRNG().nextInt(SPREAD);
        this.mob.getNavigator().clearPath();
    }

    @Override
    public void updateTask() {
        this.left--;
        if (this.mob.getNavigator().noPath()) {
            Vec3d place = this.mob.isInWater() ? RandomPositionGenerator.findRandomTarget(this.mob, 5, 4) : RandomPositionGenerator.getLandPos(this.mob, 5, 4);
            if (place != null) {
                this.mob.getNavigator().tryMoveToXYZ(place.x, place.y, place.z, this.speed);
            }
        }
    }
}
