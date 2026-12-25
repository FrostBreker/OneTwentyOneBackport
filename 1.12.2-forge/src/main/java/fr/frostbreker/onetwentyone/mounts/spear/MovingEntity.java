package fr.frostbreker.onetwentyone.mounts.spear;

import fr.frostbreker.onetwentyone.common.compat.C;
import fr.frostbreker.onetwentyone.common.compat.KnownMovement;
import fr.frostbreker.onetwentyone.common.entity.Extras;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.math.Vec3d;

/** The way that living things really made in their last tick. */
public final class MovingEntity {
    private MovingEntity() {
    }

    /** Called at the beginning of each tick of an entity, before it moves. */
    public static void measure(EntityLivingBase entity) {
        if (entity instanceof EntityLiving && !entity.world.isRemote) {
            Extras extras = Extras.of(entity);
            Vec3d now = entity.getPositionVector();
            extras.speed = extras.lastPlace == null ? Vec3d.ZERO : now.subtract(extras.lastPlace);
            extras.lastPlace = now;
        }
    }

    /** In blocks per tick. */
    static Vec3d speed(Entity entity) {
        if (entity instanceof EntityPlayer player) {
            return KnownMovement.of(player);
        }
        return entity instanceof EntityLiving ? Extras.of(entity).speed : C.getDeltaMovement(entity);
    }

    /** In blocks per second. A monster that rides goes as fast as what it rides. */
    static Vec3d motion(Entity entity) {
        return speed(entity instanceof EntityPlayer || !entity.isRiding() ? entity : entity.getLowestRidingEntity()).scale(20.0D);
    }
}
