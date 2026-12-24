package fr.frostbreker.onetwentyone.worldgen.biome;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.MobSpawnSettings;

/** One more mob in some biomes. */
public record AddSpawns(HolderSet<Biome> biomes, MobSpawnSettings.SpawnerData spawner) implements BiomeChange {
    public static final Codec<AddSpawns> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Biome.LIST_CODEC.fieldOf("biomes").forGetter(AddSpawns::biomes),
            MobSpawnSettings.SpawnerData.CODEC.fieldOf("spawners").forGetter(AddSpawns::spawner)).apply(instance, AddSpawns::new));

    @Override
    public void modify(Holder<Biome> biome, BiomeBuilder builder) {
        if (this.biomes.contains(biome)) {
            builder.getSpawners(this.spawner.type.getCategory()).add(this.spawner);
        }
    }
}
