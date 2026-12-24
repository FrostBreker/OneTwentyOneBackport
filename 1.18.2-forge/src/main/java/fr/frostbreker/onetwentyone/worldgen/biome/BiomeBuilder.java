package fr.frostbreker.onetwentyone.worldgen.biome;

import fr.frostbreker.onetwentyone.mixin.BiomeAccessor;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeGenerationSettings;
import net.minecraft.world.level.biome.MobSpawnSettings;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

/** The features and mobs of a biome, open for changes. */
public final class BiomeBuilder {
    /** Biomes live on when a world closes, so the next world starts again from what they were. */
    private static final Map<Biome, Original> ORIGINALS = new WeakHashMap<>();

    private record Original(BiomeGenerationSettings generation, MobSpawnSettings mobs) {
    }

    private final Biome biome;
    private final Original original;
    private final List<List<Holder<PlacedFeature>>> features = new ArrayList<>();
    private final Map<MobCategory, List<MobSpawnSettings.SpawnerData>> spawners = new EnumMap<>(MobCategory.class);
    private float animals;

    BiomeBuilder(Biome biome) {
        this.biome = biome;
        this.original = ORIGINALS.computeIfAbsent(biome, key -> new Original(key.getGenerationSettings(), key.getMobSettings()));
        for (HolderSet<PlacedFeature> step : this.original.generation().features()) {
            this.features.add(new ArrayList<>(step.stream().toList()));
        }
        MobSpawnSettings mobs = this.original.mobs();
        for (MobCategory category : MobCategory.values()) {
            this.spawners.put(category, new ArrayList<>(mobs.getMobs(category).unwrap()));
        }
        this.animals = mobs.getCreatureProbability();
    }

    public List<Holder<PlacedFeature>> getFeatures(GenerationStep.Decoration step) {
        while (this.features.size() <= step.ordinal()) {
            this.features.add(new ArrayList<>());
        }
        return this.features.get(step.ordinal());
    }

    public List<MobSpawnSettings.SpawnerData> getSpawners(MobCategory category) {
        return this.spawners.get(category);
    }

    public void setCreatureProbability(float probability) {
        this.animals = probability;
    }

    void apply() {
        BiomeGenerationSettings old = this.original.generation();
        BiomeGenerationSettings.Builder generation = new BiomeGenerationSettings.Builder();
        for (GenerationStep.Carving carving : GenerationStep.Carving.values()) {
            old.getCarvers(carving).forEach(carver -> generation.addCarver(carving, carver));
        }
        for (int step = 0; step < this.features.size(); step++) {
            for (Holder<PlacedFeature> feature : this.features.get(step)) {
                generation.addFeature(step, feature);
            }
        }
        MobSpawnSettings.Builder mobs = new MobSpawnSettings.Builder().creatureGenerationProbability(this.animals);
        this.spawners.forEach((category, list) -> list.forEach(spawner -> mobs.addSpawn(category, spawner)));
        for (EntityType<?> type : this.original.mobs().getEntityTypes()) {
            MobSpawnSettings.MobSpawnCost cost = this.original.mobs().getMobSpawnCost(type);
            mobs.addMobCharge(type, cost.getCharge(), cost.getEnergyBudget());
        }
        ((BiomeAccessor) (Object) this.biome).setGenerationSettings(generation.build());
        ((BiomeAccessor) (Object) this.biome).setMobSettings(mobs.build());
    }
}
