package fr.frostbreker.onetwentyone.water;

import fr.frostbreker.frostbackport.api.BackportCapabilities;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.animal.Dolphin;
import net.minecraft.world.entity.animal.Squid;
import net.minecraft.world.entity.animal.WaterAnimal;

/** The young squids and dolphins and the sizes of salmon of 1.21.2. */
public final class WaterLife {
    public static final String FEATURE = "onetwentyone:young_water_animals";
    public static final int YOUNGEST = -24000;
    private static final String[] SIZE_NAMES = {"small", "medium", "large"};
    private static final float[] SIZES = {0.5F, 1.0F, 1.5F};
    public static final int MEDIUM = 1;

    private WaterLife() {
    }

    public static void register() {
        BackportCapabilities.registerFeature(FEATURE);
    }

    public static boolean isEnabled() {
        return BackportCapabilities.isFeatureEnabled(FEATURE);
    }

    public static boolean canBeYoung(WaterAnimal animal) {
        return animal instanceof Dolphin || animal instanceof Squid;
    }

    public static float youngScale(WaterAnimal animal) {
        return animal instanceof Dolphin ? 0.65F : 0.5F;
    }

    public static float salmonScale(int size) {
        return SIZES[size];
    }

    public static String salmonName(int size) {
        return SIZE_NAMES[size];
    }

    public static int salmonSize(String name) {
        return name.equals(SIZE_NAMES[0]) ? 0 : name.equals(SIZE_NAMES[2]) ? 2 : MEDIUM;
    }

    public static int randomSalmonSize(RandomSource random) {
        int roll = random.nextInt(95);
        return roll < 30 ? 0 : roll < 80 ? MEDIUM : 2;
    }

    /** What the mod knows of a salmon. */
    public interface Sized {
        int onetwentyone$getSize();
    }

    /** What the mod knows of a squid or a dolphin. */
    public interface Young {
        void onetwentyone$grow(int ticks);

        int onetwentyone$getAge();
    }
}
