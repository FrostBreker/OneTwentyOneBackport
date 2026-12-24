package fr.frostbreker.onetwentyone.mounts.spear;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

/** The way an entity really made in its last tick. The motion of a player is not known on the server. */
public interface MovingEntity {
    Vec3 onetwentyone$getSpeed();

    /** In blocks per tick. */
    static Vec3 speed(Entity entity) {
        return ((MovingEntity) entity).onetwentyone$getSpeed();
    }

    /** In blocks per second. A monster that rides goes as fast as what it rides. */
    static Vec3 motion(Entity entity) {
        return speed(entity instanceof Player || !entity.isPassenger() ? entity : entity.getRootVehicle()).scale(20.0D);
    }
}
