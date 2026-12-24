package fr.frostbreker.onetwentyone.map;

import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SharedSeedRandom;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.SectionPos;
import net.minecraft.util.registry.Registry;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.chunk.ChunkStatus;
import net.minecraft.world.chunk.IChunk;
import net.minecraft.world.gen.feature.structure.Structure;
import net.minecraft.world.gen.feature.structure.StructureStart;
import net.minecraft.world.gen.settings.StructureSeparationSettings;
import net.minecraft.world.server.ServerWorld;

import javax.annotation.Nullable;
import java.util.Set;

/** Looks for a structure in some biomes only: here all the villages are one structure, whose look follows the biome. */
final class StructureFinder {
    private StructureFinder() {
    }

    @Nullable
    static BlockPos findNew(ServerWorld level, Structure<?> structure, Set<ResourceLocation> biomes, BlockPos from, int radius) {
        StructureSeparationSettings settings = level.getChunkSource().getGenerator().getSettings().getConfig(structure);
        if (settings == null || !level.structureFeatureManager().shouldGenerateFeatures()) {
            return null;
        }
        int centerX = from.getX() >> 4;
        int centerZ = from.getZ() >> 4;
        SharedSeedRandom random = new SharedSeedRandom();
        for (int ring = 0; ring <= radius; ring++) {
            for (int x = -ring; x <= ring; x++) {
                boolean side = Math.abs(x) == ring;
                for (int z = -ring; z <= ring; z += side || ring == 0 ? 1 : 2 * ring) {
                    ChunkPos chunk = structure.getPotentialFeatureChunk(settings, level.getSeed(), random,
                            centerX + settings.spacing() * x, centerZ + settings.spacing() * z);
                    BlockPos found = biomes.contains(biomeOf(level, chunk)) ? take(level, structure, chunk) : null;
                    if (found != null) {
                        return found;
                    }
                }
            }
        }
        return null;
    }

    private static ResourceLocation biomeOf(ServerWorld level, ChunkPos chunk) {
        Biome biome = level.getChunkSource().getGenerator().getBiomeSource().getNoiseBiome((chunk.x << 2) + 2, 0, (chunk.z << 2) + 2);
        return level.registryAccess().registryOrThrow(Registry.BIOME_REGISTRY).getKey(biome);
    }

    /** A structure is on one map only. */
    @Nullable
    private static BlockPos take(ServerWorld level, Structure<?> structure, ChunkPos pos) {
        IChunk chunk = level.getChunk(pos.x, pos.z, ChunkStatus.STRUCTURE_STARTS);
        StructureStart<?> start = level.structureFeatureManager().getStartForFeature(SectionPos.of(chunk.getPos(), 0), structure, chunk);
        if (start == null || !start.isValid() || !start.canBeReferenced()) {
            return null;
        }
        start.addReference();
        return start.getLocatePos();
    }
}
