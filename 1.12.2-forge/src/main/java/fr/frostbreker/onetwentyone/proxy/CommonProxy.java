package fr.frostbreker.onetwentyone.proxy;

import fr.frostbreker.onetwentyone.common.compat.ParticleType;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;

import javax.annotation.Nullable;

public class CommonProxy {
    public void preInit() {
    }

    public void init() {
    }

    public void spawnParticle(ParticleType type, double x, double y, double z, double dx, double dy, double dz) {
    }

    /** Runs on the client thread. */
    public void runOnClient(Runnable task) {
    }

    public void setEntityValue(int entity, String key, int value) {
    }

    /** Whether the entity is the player of this client. */
    public boolean isLocalPlayer(Entity entity) {
        return false;
    }

    /** The screen of a menu, on the client only. */
    @Nullable
    public Object screen(Object menu, EntityPlayer player) {
        return null;
    }
}
