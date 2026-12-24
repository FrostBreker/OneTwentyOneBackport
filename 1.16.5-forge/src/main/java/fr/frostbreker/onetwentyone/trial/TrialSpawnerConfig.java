package fr.frostbreker.onetwentyone.trial;

import com.github.bsideup.jabel.Desugar;
import fr.frostbreker.onetwentyone.OneTwentyOneMod;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.nbt.ListNBT;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.common.util.Constants;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.function.Function;

/** The rules of a trial spawner, written in its NBT as in 1.21. What is not written has the value of the game. */
public final class TrialSpawnerConfig {
    private static final ResourceLocation KEY = OneTwentyOneMod.id("spawners/trial_chamber/key");
    private static final ResourceLocation CONSUMABLES = OneTwentyOneMod.id("spawners/trial_chamber/consumables");
    private static final ResourceLocation OMINOUS_ITEMS = OneTwentyOneMod.id("spawners/trial_chamber/items_to_drop_when_ominous");

    public final int spawnRange;
    public final int ticksBetweenSpawn;
    public final ResourceLocation itemsToDropWhenOminous;
    private final float totalMobs;
    private final float simultaneousMobs;
    private final float totalMobsPerPlayer;
    private final float simultaneousMobsPerPlayer;
    private final List<Weighted<CompoundNBT>> spawnPotentials;
    private final List<Weighted<ResourceLocation>> rewards;

    public TrialSpawnerConfig(CompoundNBT tag) {
        this.spawnRange = tag.contains("spawn_range", Constants.NBT.TAG_ANY_NUMERIC) ? tag.getInt("spawn_range") : 4;
        this.ticksBetweenSpawn = tag.contains("ticks_between_spawn", Constants.NBT.TAG_ANY_NUMERIC) ? tag.getInt("ticks_between_spawn") : 40;
        this.totalMobs = number(tag, "total_mobs", 6.0F);
        this.simultaneousMobs = number(tag, "simultaneous_mobs", 2.0F);
        this.totalMobsPerPlayer = number(tag, "total_mobs_added_per_player", 2.0F);
        this.simultaneousMobsPerPlayer = number(tag, "simultaneous_mobs_added_per_player", 1.0F);
        this.spawnPotentials = weighted(tag, "spawn_potentials", entry -> entry.getCompound("data"));
        List<Weighted<ResourceLocation>> tables = weighted(tag, "loot_tables_to_eject", entry -> new ResourceLocation(entry.getString("data")));
        if (tables.isEmpty()) {
            tables.add(new Weighted<>(CONSUMABLES, 1));
            tables.add(new Weighted<>(KEY, 1));
        }
        this.rewards = tables;
        this.itemsToDropWhenOminous = tag.contains("items_to_drop_when_ominous", Constants.NBT.TAG_STRING)
                ? new ResourceLocation(tag.getString("items_to_drop_when_ominous")) : OMINOUS_ITEMS;
    }

    private static float number(CompoundNBT tag, String key, float usual) {
        return tag.contains(key, Constants.NBT.TAG_ANY_NUMERIC) ? tag.getFloat(key) : usual;
    }

    private static <T> List<Weighted<T>> weighted(CompoundNBT tag, String key, Function<CompoundNBT, T> reader) {
        List<Weighted<T>> list = new ArrayList<>();
        ListNBT entries = tag.getList(key, Constants.NBT.TAG_COMPOUND);
        for (int i = 0; i < entries.size(); i++) {
            CompoundNBT entry = entries.getCompound(i);
            list.add(new Weighted<>(reader.apply(entry), Math.max(1, entry.getInt("weight"))));
        }
        return list;
    }

    @Nullable
    private static <T> T pick(List<Weighted<T>> list, Random random) {
        int total = list.stream().mapToInt(Weighted::weight).sum();
        int left = total == 0 ? 0 : random.nextInt(total);
        for (Weighted<T> entry : list) {
            left -= entry.weight;
            if (left < 0) {
                return entry.value;
            }
        }
        return null;
    }

    public int totalMobs(int morePlayers) {
        return (int) Math.floor(this.totalMobs + this.totalMobsPerPlayer * morePlayers);
    }

    public int simultaneousMobs(int morePlayers) {
        return (int) Math.floor(this.simultaneousMobs + this.simultaneousMobsPerPlayer * morePlayers);
    }

    public boolean hasMobs() {
        return !this.spawnPotentials.isEmpty();
    }

    /** One of the mobs with its equipment and rules, or null when the spawner has none. */
    @Nullable
    public CompoundNBT pickMob(Random random) {
        return pick(this.spawnPotentials, random);
    }

    @Nullable
    public ResourceLocation pickReward(Random random) {
        return pick(this.rewards, random);
    }

    @Desugar
    private record Weighted<T>(T value, int weight) {
    }

    /** Tells the clients and the disk that a block entity changed. */
    public static void changed(TileEntity entity) {
        entity.setChanged();
        if (entity.getLevel() != null) {
            entity.getLevel().sendBlockUpdated(entity.getBlockPos(), entity.getBlockState(), entity.getBlockState(), 3);
        }
    }
}
