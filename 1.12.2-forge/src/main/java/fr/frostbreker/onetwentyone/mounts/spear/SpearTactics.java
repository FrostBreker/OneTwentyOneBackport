package fr.frostbreker.onetwentyone.mounts.spear;

import fr.frostbreker.onetwentyone.mounts.CamelHusk;
import fr.frostbreker.onetwentyone.mounts.ZombieHorse;
import net.minecraft.entity.EntityCreature;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.ai.RandomPositionGenerator;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.Vec3d;

import javax.annotation.Nullable;

/** One round of a fight with a spear: come near, charge back and forth, then step back to rest. */
public class SpearTactics {
    private static final double APPROACH = 10.0D;
    private static final double IN_RANGE = 2.0D;
    private static final int MAX_REST = 100;

    /** Ticks left to the charge, or -1 before it. */
    private int engaged = -1;
    /** Ticks since the retreat began, or -1 before it. */
    private int resting = -1;
    @Nullable
    private Vec3d away;
    private boolean done;

    public boolean isDone() {
        return this.done;
    }

    public void tick(EntityCreature mob, EntityLivingBase target) {
        double distance = Math.sqrt(mob.getDistanceSq(target));
        double speed = mob.getLowestRidingEntity() instanceof ZombieHorse ? 1.4D : mob.getLowestRidingEntity() instanceof CamelHusk ? 4.0D : 1.0D;
        int more = mob.isRiding() ? 2 : 0;
        if (this.engaged < 0) {
            if (distance > APPROACH) {
                mob.getNavigator().tryMoveToEntityLiving(target, speed);
                return;
            }
            this.engaged = mob.getHeldItemMainhand().getItem() instanceof SpearItem spear ? spear.getCharge().duration() : 1;
            mob.setActiveHand(EnumHand.MAIN_HAND);
        }
        if (this.engaged > 0 && --this.engaged == 0) {
            mob.resetActiveHand();
            this.away = RandomPositionGenerator.findRandomTargetBlockAwayFrom(mob, (int) Math.max(1.0D, 11 + more - distance), 7, target.getPositionVector());
            this.resting = 1;
        }
        if (this.resting > 0 && ++this.resting > MAX_REST) {
            this.done = true;
            return;
        }
        if (this.away != null) {
            mob.getNavigator().tryMoveToXYZ(this.away.x, this.away.y, this.away.z, speed);
            if (mob.getNavigator().noPath()) {
                this.done = this.resting > 0;
                this.away = null;
            }
        } else {
            mob.getNavigator().tryMoveToEntityLiving(target, speed);
            if (distance < IN_RANGE || mob.getNavigator().noPath()) {
                this.away = RandomPositionGenerator.findRandomTargetBlockAwayFrom(mob, (int) Math.max(1.0D, 7 + more - distance), 7, target.getPositionVector());
            }
        }
    }
}
