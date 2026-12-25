package fr.frostbreker.onetwentyone.common.compat;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.math.Vec3d;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

import java.util.Map;
import java.util.WeakHashMap;

/** The real movement of players on the server, which does not know their motion. */
public final class KnownMovement {
    private static final Map<EntityPlayer, Vec3d[]> SERVER = new WeakHashMap<>();

    private KnownMovement() {
    }

    public static Vec3d of(EntityPlayer player) {
        if (player.world.isRemote) {
            return C.getDeltaMovement(player);
        }
        Vec3d[] data = SERVER.get(player);
        return data == null ? Vec3d.ZERO : data[1];
    }

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase == TickEvent.Phase.START && !event.player.world.isRemote) {
            Vec3d now = C.position(event.player);
            Vec3d[] data = SERVER.get(event.player);
            Vec3d moved = data == null ? Vec3d.ZERO : now.subtract(data[0]);
            SERVER.put(event.player, new Vec3d[]{now, moved.lengthSquared() > 100.0D ? Vec3d.ZERO : moved});
        }
    }
}
