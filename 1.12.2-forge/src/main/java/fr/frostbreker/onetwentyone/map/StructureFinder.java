package fr.frostbreker.onetwentyone.map;

import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.DimensionType;
import net.minecraft.world.WorldServer;
import net.minecraft.world.WorldType;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.gen.structure.MapGenVillage;

import javax.annotation.Nullable;
import java.util.Random;
import java.util.Set;

/** Looks for a structure in some biomes only: here all the villages are one structure, and so are the temples. */
final class StructureFinder {
    enum Kind {
        VILLAGE("Village", 10387312), TEMPLE("Temple", 14357617);

        private final String id;
        private final int salt;

        Kind(String id, int salt) {
            this.id = id;
            this.salt = salt;
        }
    }

    private static final int SPACING = 32;
    private static final int SEPARATION = 8;
    private static final int SEARCH_RADIUS = 100;

    private StructureFinder() {
    }

    /** Each square of 32 chunks has one place for a structure, and the biome there decides on it. */
    @Nullable
    static BlockPos findNew(WorldServer level, Kind kind, Set<ResourceLocation> biomes, BlockPos from) {
        if (!level.getWorldInfo().isMapFeaturesEnabled() || level.provider.getDimensionType() != DimensionType.OVERWORLD || level.getWorldType() == WorldType.FLAT) {
            return null;
        }
        int centerX = Math.floorDiv(from.getX() >> 4, SPACING);
        int centerZ = Math.floorDiv(from.getZ() >> 4, SPACING);
        for (int ring = 0; ring <= SEARCH_RADIUS; ring++) {
            for (int x = -ring; x <= ring; x++) {
                boolean side = Math.abs(x) == ring;
                for (int z = -ring; z <= ring; z += side || ring == 0 ? 1 : 2 * ring) {
                    ChunkPos chunk = place(level, kind, centerX + x, centerZ + z);
                    if (isIn(level, kind, biomes, chunk) && !level.isChunkGeneratedAt(chunk.x, chunk.z)) {
                        return new BlockPos((chunk.x << 4) + 8, 64, (chunk.z << 4) + 8);
                    }
                }
            }
        }
        return null;
    }

    private static ChunkPos place(WorldServer level, Kind kind, int squareX, int squareZ) {
        Random random = level.setRandomSeed(squareX, squareZ, kind.salt);
        int x = squareX * SPACING + random.nextInt(SPACING - SEPARATION);
        return new ChunkPos(x, squareZ * SPACING + random.nextInt(SPACING - SEPARATION));
    }

    private static boolean isIn(WorldServer level, Kind kind, Set<ResourceLocation> biomes, ChunkPos chunk) {
        Biome biome = level.getBiomeProvider().getBiome(new BlockPos((chunk.x << 4) + 8, 0, (chunk.z << 4) + 8));
        return biomes.contains(biome.getRegistryName()) && (kind != Kind.VILLAGE || MapGenVillage.VILLAGE_SPAWN_BIOMES.contains(biome));
    }
}
