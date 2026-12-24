package fr.frostbreker.onetwentyone.worldgen;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import fr.frostbreker.onetwentyone.worldgen.biome.BiomeBuilder;
import fr.frostbreker.onetwentyone.worldgen.biome.BiomeChange;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.MobSpawnSettings;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.Optional;

/** Sets how an animal or monster of the game spawns in some biomes, and maybe how likely new land has animals at all. A weight of 0 stops it. */
public record SpawnChange(HolderSet<Biome> biomes, ResourceLocation entity, int weight, int min, int max, Optional<Float> animals) implements BiomeChange {
    public static final Codec<SpawnChange> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Biome.LIST_CODEC.fieldOf("biomes").forGetter(SpawnChange::biomes),
            ResourceLocation.CODEC.fieldOf("entity").forGetter(SpawnChange::entity),
            Codec.INT.fieldOf("weight").forGetter(SpawnChange::weight),
            Codec.INT.optionalFieldOf("min", 1).forGetter(SpawnChange::min),
            Codec.INT.optionalFieldOf("max", 1).forGetter(SpawnChange::max),
            Codec.FLOAT.optionalFieldOf("creature_spawn_probability").forGetter(SpawnChange::animals)).apply(instance, SpawnChange::new));

    @Override
    public void modify(Holder<Biome> biome, BiomeBuilder builder) {
        // The animal of another backport may not be there.
        if (this.biomes.contains(biome) && ForgeRegistries.ENTITIES.containsKey(this.entity)) {
            EntityType<?> type = ForgeRegistries.ENTITIES.getValue(this.entity);
            builder.getSpawners(type.getCategory()).removeIf(spawner -> spawner.type == type);
            this.animals.ifPresent(builder::setCreatureProbability);
            if (this.weight > 0) {
                builder.getSpawners(type.getCategory()).add(new MobSpawnSettings.SpawnerData(type, this.weight, this.min, this.max));
            }
        }
    }
}
