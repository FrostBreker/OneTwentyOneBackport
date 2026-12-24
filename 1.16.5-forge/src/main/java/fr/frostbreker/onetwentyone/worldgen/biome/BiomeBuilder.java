package fr.frostbreker.onetwentyone.worldgen.biome;

import fr.frostbreker.onetwentyone.mixin.BiomeAccessor;
import fr.frostbreker.onetwentyone.worldgen.BiomeNames;
import fr.frostbreker.onetwentyone.worldgen.EngineFeature;
import net.minecraft.entity.EntityClassification;
import net.minecraft.entity.EntityType;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.registry.Registry;
import net.minecraft.util.registry.WorldGenRegistries;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.biome.BiomeGenerationSettings;
import net.minecraft.world.biome.MobSpawnInfo;
import net.minecraft.world.gen.GenerationStage;
import net.minecraft.world.gen.feature.ConfiguredFeature;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.function.Supplier;

/** The features and mobs of a biome, open for changes. */
public final class BiomeBuilder {
    /** Biomes may live on when a world closes, so the next world starts again from what they were. */
    private static final Map<Biome, Original> ORIGINALS = new WeakHashMap<>();

    private static final class Original {
        private final BiomeGenerationSettings generation;
        private final MobSpawnInfo mobs;

        private Original(BiomeGenerationSettings generation, MobSpawnInfo mobs) {
            this.generation = generation;
            this.mobs = mobs;
        }
    }

    /** A feature with the name it has in the later versions. */
    public static final class Entry {
        public final ResourceLocation name;
        private final Supplier<ConfiguredFeature<?, ?>> feature;

        private Entry(ResourceLocation name, Supplier<ConfiguredFeature<?, ?>> feature) {
            this.name = name;
            this.feature = feature;
        }

        public static Entry of(ResourceLocation name) {
            return new Entry(name, () -> EngineFeature.of(name));
        }
    }

    private static final ResourceLocation UNNAMED = new ResourceLocation("onetwentyone", "unnamed");
    private final Biome biome;
    private final Original original;
    private final List<List<Entry>> features = new ArrayList<>();
    private final Map<EntityClassification, List<MobSpawnInfo.Spawners>> spawners = new EnumMap<>(EntityClassification.class);
    private float animals;

    BiomeBuilder(Biome biome, Registry<ConfiguredFeature<?, ?>> names) {
        this.biome = biome;
        this.original = ORIGINALS.computeIfAbsent(biome, key -> new Original(key.getGenerationSettings(), key.getMobSettings()));
        for (List<Supplier<ConfiguredFeature<?, ?>>> step : this.original.generation.features()) {
            List<Entry> entries = new ArrayList<>();
            for (Supplier<ConfiguredFeature<?, ?>> feature : step) {
                ResourceLocation name = names.getKey(feature.get());
                if (name == null) {
                    name = WorldGenRegistries.CONFIGURED_FEATURE.getKey(feature.get());
                }
                entries.add(new Entry(name == null ? UNNAMED : BiomeNames.feature(name), feature));
            }
            this.features.add(entries);
        }
        MobSpawnInfo mobs = this.original.mobs;
        for (EntityClassification category : EntityClassification.values()) {
            this.spawners.put(category, new ArrayList<>(mobs.getMobs(category)));
        }
        this.animals = mobs.getCreatureProbability();
    }

    public List<Entry> getFeatures(GenerationStage.Decoration step) {
        while (this.features.size() <= step.ordinal()) {
            this.features.add(new ArrayList<>());
        }
        return this.features.get(step.ordinal());
    }

    public List<MobSpawnInfo.Spawners> getSpawners(EntityClassification category) {
        return this.spawners.get(category);
    }

    public void setCreatureProbability(float probability) {
        this.animals = probability;
    }

    void apply() {
        BiomeGenerationSettings old = this.original.generation;
        BiomeGenerationSettings.Builder generation = new BiomeGenerationSettings.Builder().surfaceBuilder(old.getSurfaceBuilder());
        for (GenerationStage.Carving carving : GenerationStage.Carving.values()) {
            old.getCarvers(carving).forEach(carver -> generation.addCarver(carving, carver.get()));
        }
        old.structures().forEach(structure -> generation.addStructureStart(structure.get()));
        for (int step = 0; step < this.features.size(); step++) {
            for (Entry entry : this.features.get(step)) {
                generation.addFeature(step, entry.feature);
            }
        }
        MobSpawnInfo.Builder mobs = new MobSpawnInfo.Builder().creatureGenerationProbability(this.animals);
        this.spawners.forEach((category, list) -> list.forEach(spawner -> mobs.addSpawn(category, spawner)));
        for (EntityType<?> type : this.original.mobs.getEntityTypes()) {
            MobSpawnInfo.SpawnCosts cost = this.original.mobs.getMobSpawnCost(type);
            mobs.addMobCharge(type, cost.getCharge(), cost.getEnergyBudget());
        }
        if (this.original.mobs.playerSpawnFriendly()) {
            mobs.setPlayerCanSpawn();
        }
        ((BiomeAccessor) (Object) this.biome).setGenerationSettings(generation.build());
        ((BiomeAccessor) (Object) this.biome).setMobSettings(mobs.build());
    }
}
