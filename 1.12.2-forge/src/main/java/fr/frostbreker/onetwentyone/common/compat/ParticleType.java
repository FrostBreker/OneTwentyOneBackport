package fr.frostbreker.onetwentyone.common.compat;

import net.minecraft.util.EnumParticleTypes;

import java.util.ArrayList;
import java.util.List;

/** A particle of the game or of the mod, with its numeric parameters. */
public final class ParticleType {
    private static final List<ParticleType> OWN = new ArrayList<>();
    /** Null for the particles of the mod. */
    public final EnumParticleTypes vanilla;
    /** Index among the particles of the mod. */
    public final int index;
    public final String name;
    public final float[] args;

    private ParticleType(EnumParticleTypes vanilla, int index, String name, float[] args) {
        this.vanilla = vanilla;
        this.index = index;
        this.name = name;
        this.args = args;
    }

    /** Declares a particle of the mod. */
    public static ParticleType create(String name) {
        ParticleType type = new ParticleType(null, OWN.size(), name, new float[0]);
        OWN.add(type);
        return type;
    }

    public static ParticleType of(EnumParticleTypes vanilla, int... args) {
        float[] values = new float[args.length];
        for (int i = 0; i < args.length; i++) {
            values[i] = args[i];
        }
        return new ParticleType(vanilla, -1, vanilla.getParticleName(), values);
    }

    public static ParticleType byIndex(int index) {
        return OWN.get(index);
    }

    public static List<ParticleType> all() {
        return OWN;
    }

    /** The same particle with parameters (water blocks, impulse...). */
    public ParticleType with(float... values) {
        return new ParticleType(this.vanilla, this.index, this.name, values);
    }

    public ParticleType get() {
        return this;
    }

    public int[] intArgs() {
        int[] values = new int[this.args.length];
        for (int i = 0; i < values.length; i++) {
            values[i] = (int) this.args[i];
        }
        return values;
    }
}
