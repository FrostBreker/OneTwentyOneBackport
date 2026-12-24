package fr.frostbreker.onetwentyone.leash;

import net.minecraft.world.entity.Entity;

/** A mob that walks behind the holder of its leash. */
public interface LeashWalker {
    void onetwentyone$followHolder(Entity holder);

    void onetwentyone$leashPulled();

    void onetwentyone$leashSnapped();
}
