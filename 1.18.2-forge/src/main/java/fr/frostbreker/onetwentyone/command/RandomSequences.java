package fr.frostbreker.onetwentyone.command;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.saveddata.SavedData;

import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

/** The series of numbers of /random: each has a name and gives the same numbers again in a world of the same seed. */
public final class RandomSequences extends SavedData {
    private static final String NAME = "onetwentyone_random_sequences";
    private static final long STEP = 0x9E3779B97F4A7C15L;

    private final Map<ResourceLocation, Long> states = new TreeMap<>();
    private long worldSeed;
    /** How the new series start. */
    private int salt;
    private boolean withWorld = true;
    private boolean withName = true;

    public static RandomSequences of(MinecraftServer server) {
        RandomSequences sequences = server.overworld().getDataStorage().computeIfAbsent(RandomSequences::read, RandomSequences::new, NAME);
        sequences.worldSeed = server.overworld().getSeed();
        return sequences;
    }

    private static RandomSequences read(CompoundTag tag) {
        RandomSequences sequences = new RandomSequences();
        sequences.load(tag);
        return sequences;
    }

    private void load(CompoundTag tag) {
        this.salt = tag.getInt("salt");
        this.withWorld = !tag.getBoolean("without_world_seed");
        this.withName = !tag.getBoolean("without_sequence_id");
        this.states.clear();
        CompoundTag list = tag.getCompound("sequences");
        for (String key : list.getAllKeys()) {
            this.states.put(new ResourceLocation(key), list.getLong(key));
        }
    }

    @Override
    public CompoundTag save(CompoundTag tag) {
        tag.putInt("salt", this.salt);
        tag.putBoolean("without_world_seed", !this.withWorld);
        tag.putBoolean("without_sequence_id", !this.withName);
        CompoundTag list = new CompoundTag();
        this.states.forEach((name, state) -> list.putLong(name.toString(), state));
        tag.put("sequences", list);
        return tag;
    }

    public Set<ResourceLocation> names() {
        return this.states.keySet();
    }

    private static long mix(long z) {
        z = (z ^ z >>> 30) * 0xBF58476D1CE4E5B9L;
        z = (z ^ z >>> 27) * 0x94D049BB133111EBL;
        return z ^ z >>> 31;
    }

    private long start(ResourceLocation name, int salt, boolean withWorld, boolean withName) {
        long state = mix(salt + STEP);
        if (withWorld) {
            state = mix(state ^ this.worldSeed);
        }
        if (withName) {
            for (char c : name.toString().toCharArray()) {
                state = mix(state + c);
            }
        }
        return state;
    }

    /** The next number of the series, from 0 to the bound, which is left out. */
    int next(ResourceLocation name, int bound) {
        long state = this.states.computeIfAbsent(name, n -> this.start(n, this.salt, this.withWorld, this.withName)) + STEP;
        this.states.put(name, state);
        this.setDirty();
        return (int) Long.remainderUnsigned(mix(state), bound);
    }

    void reset(ResourceLocation name) {
        this.reset(name, this.salt, this.withWorld, this.withName);
    }

    void reset(ResourceLocation name, int salt, boolean withWorld, boolean withName) {
        this.states.put(name, this.start(name, salt, withWorld, withName));
        this.setDirty();
    }

    /** Forgets all the series, and tells how many there were. */
    int resetAll(int salt, boolean withWorld, boolean withName) {
        int count = this.states.size();
        this.states.clear();
        this.salt = salt;
        this.withWorld = withWorld;
        this.withName = withName;
        this.setDirty();
        return count;
    }
}
