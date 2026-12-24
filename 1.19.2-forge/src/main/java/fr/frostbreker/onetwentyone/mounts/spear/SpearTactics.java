package fr.frostbreker.onetwentyone.mounts.spear;

import fr.frostbreker.onetwentyone.mounts.CamelHusk;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.util.LandRandomPos;
import net.minecraft.world.entity.animal.horse.ZombieHorse;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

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
    private Vec3 away;
    private boolean done;

    public boolean isDone() {
        return this.done;
    }

    public void tick(PathfinderMob mob, LivingEntity target) {
        double distance = Math.sqrt(mob.distanceToSqr(target));
        double speed = mob.getRootVehicle() instanceof ZombieHorse ? 1.4D : mob.getRootVehicle() instanceof CamelHusk ? 4.0D : 1.0D;
        int more = mob.isPassenger() ? 2 : 0;
        if (this.engaged < 0) {
            if (distance > APPROACH) {
                mob.getNavigation().moveTo(target, speed);
                return;
            }
            this.engaged = mob.getMainHandItem().getItem() instanceof SpearItem spear ? spear.getCharge().duration() : 1;
            mob.startUsingItem(InteractionHand.MAIN_HAND);
        }
        if (this.engaged > 0 && --this.engaged == 0) {
            mob.stopUsingItem();
            this.away = LandRandomPos.getPosAway(mob, (int) Math.max(1.0D, 11 + more - distance), 7, target.position());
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
                this.away = LandRandomPos.getPosAway(mob, (int) Math.max(1.0D, 7 + more - distance), 7, target.position());
            }
        }
    }
}
