package fr.frostbreker.onetwentyone.leash;

import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;

import javax.annotation.Nullable;

/** Something a leash can hold: every mob and every boat. */
public interface Tied {
    @Nullable
    Entity onetwentyone$getHolder();

    void onetwentyone$tieTo(Entity holder);

    void onetwentyone$untie(boolean dropLead);

    boolean onetwentyone$canBeTied(PlayerEntity player);

    /** How fast the leash turns this entity, in degrees per tick. */
    double onetwentyone$getSpin();

    void onetwentyone$setSpin(double spin);
}
