package fr.frostbreker.onetwentyone.pot;

import net.minecraft.world.item.ItemStack;

/** What a decorated pot of 1.20.3 has more than the older one: one stack inside, and a wobble when somebody uses it. */
public interface PotStorage {
    /** The wobble of a pot that took an item. */
    int TOOK = 0;
    /** The wobble of a pot that refused. */
    int REFUSED = 1;

    static int duration(int wobble) {
        return wobble == TOOK ? 7 : 10;
    }

    ItemStack onetwentyone$getStack();

    void onetwentyone$setStack(ItemStack stack);

    void onetwentyone$wobble(int style);

    /** The last wobble, or -1. */
    int onetwentyone$getWobble();

    long onetwentyone$getWobbleStart();
}
