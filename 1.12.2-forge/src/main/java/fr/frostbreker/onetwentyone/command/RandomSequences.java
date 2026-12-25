package fr.frostbreker.onetwentyone.command;

import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.storage.MapStorage;
import net.minecraft.world.storage.WorldSavedData;

import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

/** The series of numbers of /random: each has a name and gives the same numbers again in a world of the same seed. */
public final class RandomSequences extends WorldSavedData {
    private static final String NAME = "onetwentyone_random_sequences";
    private static final long STEP = 0x9E3779B97F4A7C15L;

    private final Map<ResourceLocation, Long> states = new TreeMap<>();
    private long worldSeed;
    /** How the new series start. */
    private int salt;
    private boolean withWorld = true;
    private boolean withName = true;

    public static RandomSequences of(MinecraftServer server) {
        MapStorage storage = server.getWorld(0).getMapStorage();
        RandomSequences sequences = (RandomSequences) storage.getOrLoadData(RandomSequences.class, NAME);
        if (sequences == null) {
            sequences = new RandomSequences(NAME);
            storage.setData(NAME, sequences);
        }
        sequences.worldSeed = server.getWorld(0).getSeed();
        return sequences;
    }

    public RandomSequences(String name) {
        super(name);
    }

    @Override
    public void readFromNBT(NBTTagCompound tag) {
        this.salt = tag.getInteger("salt");
        this.withWorld = !tag.getBoolean("without_world_seed");
        this.withName = !tag.getBoolean("without_sequence_id");
        this.states.clear();
        NBTTagCompound list = tag.getCompoundTag("sequences");
        for (String key : list.getKeySet()) {
            this.states.put(new ResourceLocation(key), list.getLong(key));
        }
    }

    @Override
    public NBTTagCompound writeToNBT(NBTTagCompound tag) {
        tag.setInteger("salt", this.salt);
        tag.setBoolean("without_world_seed", !this.withWorld);
        tag.setBoolean("without_sequence_id", !this.withName);
        NBTTagCompound list = new NBTTagCompound();
        this.states.forEach((name, state) -> list.setLong(name.toString(), state));
        tag.setTag("sequences", list);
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
        this.markDirty();
        return (int) Long.remainderUnsigned(mix(state), bound);
    }

    void reset(ResourceLocation name) {
        this.reset(name, this.salt, this.withWorld, this.withName);
    }

    void reset(ResourceLocation name, int salt, boolean withWorld, boolean withName) {
        this.states.put(name, this.start(name, salt, withWorld, withName));
        this.markDirty();
    }

    /** Forgets all the series, and tells how many there were. */
    int resetAll(int salt, boolean withWorld, boolean withName) {
        int count = this.states.size();
        this.states.clear();
        this.salt = salt;
        this.withWorld = withWorld;
        this.withName = withName;
        this.markDirty();
        return count;
    }
}
