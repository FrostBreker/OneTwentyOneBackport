package fr.frostbreker.onetwentyone.garden.worldgen;

import fr.frostbreker.onetwentyone.OneTwentyOneMod;
import fr.frostbreker.onetwentyone.garden.PaleGarden;
import fr.frostbreker.onetwentyone.worldgen.EngineFeature;
import net.minecraft.entity.EntityClassification;
import net.minecraft.entity.EntityType;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.biome.BiomeAmbience;
import net.minecraft.world.biome.BiomeGenerationSettings;
import net.minecraft.world.biome.DefaultBiomeFeatures;
import net.minecraft.world.biome.MobSpawnInfo;
import net.minecraft.world.biome.MoodSoundAmbience;
import net.minecraft.world.gen.GenerationStage;
import net.minecraft.world.gen.feature.structure.StructureFeatures;
import net.minecraft.world.gen.surfacebuilders.ConfiguredSurfaceBuilders;
import net.minecraftforge.common.BiomeDictionary;
import net.minecraftforge.common.BiomeManager;

/** The pale garden: a dark forest without colour nor animals. */
public final class PaleGardenBiome {
    private PaleGardenBiome() {
    }

    public static Biome create() {
        MobSpawnInfo.Builder spawns = new MobSpawnInfo.Builder();
        spawns.addSpawn(EntityClassification.AMBIENT, new MobSpawnInfo.Spawners(EntityType.BAT, 10, 8, 8));
        DefaultBiomeFeatures.monsters(spawns, 95, 5, 100);
        BiomeGenerationSettings.Builder generation = new BiomeGenerationSettings.Builder().surfaceBuilder(ConfiguredSurfaceBuilders.GRASS);
        generation.addStructureStart(StructureFeatures.WOODLAND_MANSION);
        DefaultBiomeFeatures.addDefaultOverworldLandStructures(generation);
        generation.addStructureStart(StructureFeatures.RUINED_PORTAL_STANDARD);
        DefaultBiomeFeatures.addDefaultCarvers(generation);
        DefaultBiomeFeatures.addDefaultMonsterRoom(generation);
        DefaultBiomeFeatures.addDefaultUndergroundVariety(generation);
        DefaultBiomeFeatures.addDefaultOres(generation);
        DefaultBiomeFeatures.addDefaultSoftDisks(generation);
        for (String name : PaleGarden.FEATURES_OF_BIOME) {
            generation.addFeature(GenerationStage.Decoration.VEGETAL_DECORATION.ordinal(), () -> EngineFeature.of(OneTwentyOneMod.id(name)));
        }
        DefaultBiomeFeatures.addForestGrass(generation);
        DefaultBiomeFeatures.addDefaultExtraVegetation(generation);
        DefaultBiomeFeatures.addDefaultSprings(generation);
        DefaultBiomeFeatures.addSurfaceFreezing(generation);
        return new Biome.Builder().precipitation(Biome.RainType.RAIN).biomeCategory(Biome.Category.FOREST).depth(0.4F).scale(0.2F)
                .temperature(0.7F).downfall(0.8F)
                .specialEffects(new BiomeAmbience.Builder().waterColor(7768221).waterFogColor(5597568).fogColor(8484720).skyColor(12171705)
                        .grassColorOverride(7832178).foliageColorOverride(8883574)
                        .ambientMoodSound(MoodSoundAmbience.LEGACY_CAVE_SETTINGS).build())
                .mobSpawnSettings(spawns.build()).generationSettings(generation.build()).build();
    }

    /** Beside the dark forest, but much less common. */
    public static void addToOverworld() {
        BiomeDictionary.addTypes(PaleGarden.BIOME, BiomeDictionary.Type.FOREST, BiomeDictionary.Type.SPOOKY, BiomeDictionary.Type.OVERWORLD);
        if (PaleGarden.isEnabled()) {
            BiomeManager.addBiome(BiomeManager.BiomeType.WARM, new BiomeManager.BiomeEntry(PaleGarden.BIOME, 3));
        }
    }
}
