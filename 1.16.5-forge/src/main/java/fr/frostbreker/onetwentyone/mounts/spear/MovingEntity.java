package fr.frostbreker.onetwentyone.mounts.spear;

import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.vector.Vector3d;

/** The way an entity really made in its last tick. The motion of a player is not known on the server. */
public interface MovingEntity {
    Vector3d onetwentyone$getSpeed();

    /** In blocks per tick. */
    static Vector3d speed(Entity entity) {
        return ((MovingEntity) entity).onetwentyone$getSpeed();
    }

    /** In blocks per second. A monster that rides goes as fast as what it rides. */
    static Vector3d motion(Entity entity) {
        return speed(entity instanceof PlayerEntity || !entity.isPassenger() ? entity : entity.getRootVehicle()).scale(20.0D);
    }
}
