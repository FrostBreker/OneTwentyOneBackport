package fr.frostbreker.onetwentyone.worldgen;

/** Tells whether this thread is building the vanilla registries, where the biomes of the mod do not exist. */
public final class BuiltInRegistriesGuard {
    private static final ThreadLocal<Boolean> ACTIVE = ThreadLocal.withInitial(() -> Boolean.FALSE);

    private BuiltInRegistriesGuard() {
    }

    public static boolean isActive() {
        return ACTIVE.get();
    }

    public static void set(boolean active) {
        ACTIVE.set(active);
    }
}
