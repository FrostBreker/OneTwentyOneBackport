package fr.frostbreker.onetwentyone.mounts.spear;

import fr.frostbreker.onetwentyone.mounts.CamelHusk;
import net.minecraft.entity.CreatureEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.RandomPositionGenerator;
import net.minecraft.entity.passive.horse.ZombieHorseEntity;
import net.minecraft.util.Hand;
import net.minecraft.util.math.vector.Vector3d;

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
    private Vector3d away;
    private boolean done;

    public boolean isDone() {
        return this.done;
    }

    public void tick(CreatureEntity mob, LivingEntity target) {
        double distance = Math.sqrt(mob.distanceToSqr(target));
        double speed = mob.getRootVehicle() instanceof ZombieHorseEntity ? 1.4D : mob.getRootVehicle() instanceof CamelHusk ? 4.0D : 1.0D;
        int more = mob.isPassenger() ? 2 : 0;
        if (this.engaged < 0) {
            if (distance > APPROACH) {
                mob.getNavigation().moveTo(target, speed);
                return;
            }
            this.engaged = mob.getMainHandItem().getItem() instanceof SpearItem spear ? spear.getCharge().duration() : 1;
            mob.startUsingItem(Hand.MAIN_HAND);
        }
        if (this.engaged > 0 && --this.engaged == 0) {
            mob.stopUsingItem();
            this.away = RandomPositionGenerator.getPosAvoid(mob, (int) Math.max(1.0D, 11 + more - distance), 7, target.position());
            this.resting = 1;
        }
        if (this.resting > 0 && ++this.resting > MAX_REST) {
            this.done = true;
            return;
        }
        if (this.away != null) {
            mob.getNavigation().moveTo(this.away.x, this.away.y, this.away.z, speed);
            if (mob.getNavigation().isDone()) {
                this.done = this.resting > 0;
                this.away = null;
            }
        } else {
            mob.getNavigation().moveTo(target, speed);
            if (distance < IN_RANGE || mob.getNavigation().isDone()) {
                this.away = RandomPositionGenerator.getPosAvoid(mob, (int) Math.max(1.0D, 7 + more - distance), 7, target.position());
            }
        }
    }
}
