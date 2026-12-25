package fr.frostbreker.onetwentyone.leash;

import fr.frostbreker.onetwentyone.common.entity.Extras;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.item.EntityBoat;
import net.minecraft.entity.player.EntityPlayer;

import javax.annotation.Nullable;

/** Something a leash can hold: every mob and every boat. */
public abstract class Tied {
    final Entity entity;

    Tied(Entity entity) {
        this.entity = entity;
    }

    /** The leash side of an entity, or null when no leash can hold it. */
    public static @Nullable Tied of(@Nullable Entity entity) {
        return entity instanceof EntityLiving mob ? new TiedMob(mob) : entity instanceof EntityBoat boat ? new TiedBoat(boat) : null;
    }

    public final Entity entity() {
        return this.entity;
    }

    public abstract @Nullable Entity getHolder();

    public abstract void tieTo(Entity holder);

    public abstract void untie(boolean dropLead);

    public abstract boolean canBeTied(EntityPlayer player);

    /** How fast the leash turns this entity, in degrees per tick. */
    final double getSpin() {
        return Extras.of(this.entity).leashSpin;
    }

    final void setSpin(double spin) {
        Extras.of(this.entity).leashSpin = spin;
    }
}
