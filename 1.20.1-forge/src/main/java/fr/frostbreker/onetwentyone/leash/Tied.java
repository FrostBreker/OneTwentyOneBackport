package fr.frostbreker.onetwentyone.leash;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;

import javax.annotation.Nullable;

/** Something a leash can hold: every mob and every boat. */
public interface Tied {
    @Nullable
    Entity onetwentyone$getHolder();

    void onetwentyone$tieTo(Entity holder);

    void onetwentyone$untie(boolean dropLead);

    boolean onetwentyone$canBeTied(Player player);

    /** How fast the leash turns this entity, in degrees per tick. */
    double onetwentyone$getSpin();

    void onetwentyone$setSpin(double spin);
}
