package fr.frostbreker.onetwentyone.garden;

import net.minecraft.world.level.Level;

/** The hours when the creakings walk and the eyeblossoms open: from tick 12600 to tick 23400 of an Overworld day. */
public final class NightTime {
    private NightTime() {
    }

    public static boolean hasNights(Level level) {
        return level.dimensionType().natural() && !level.dimensionType().hasFixedTime();
    }

    public static boolean isNight(Level level) {
        long time = level.getDayTime() % 24000L;
        return hasNights(level) && time >= 12600L && time < 23401L;
    }
}
