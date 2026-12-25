package fr.frostbreker.onetwentyone.worldgen;

import fr.frostbreker.frostbackport.api.BackportCapabilities;
import fr.frostbreker.onetwentyone.util.Later;
import net.minecraft.block.BlockFalling;
import net.minecraft.util.Rotation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.DimensionType;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraft.world.chunk.ChunkPrimer;
import net.minecraft.world.gen.ChunkGeneratorOverworld;
import net.minecraft.world.gen.structure.StructureBoundingBox;

import javax.annotation.Nullable;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * The Trial Chambers of 1.21: rooms whose mob spawners are drawn once for the whole structure (one melee mob, one small mob and one archer).
 * The world ends at 0 here, so they lie just above the bedrock, deep enough to stay under the ground or the sea.
 */
public final class TrialChambers {
    private static final int SPACING = 34;
    private static final int SEPARATION = 12;
    private static final int SALT = 94251327;
    private static final int SIZE = 20;
    private static final int MAX_DISTANCE = 116;
    private static final int LOWEST = 6;
    private static final int HIGHEST_START = 30;
    private static final int COVER = 4;
    private static final int SAMPLES = 40;
    /** The number of chunks between the start and the farthest room. */
    private static final int REACH = 9;
    private static final int SEARCH_RADIUS = 100;
    private static TrialPools pools;
    private static World knownWorld;
    private static final Map<ChunkPos, List<TrialRoom>> LAYOUTS = cache(16);
    private static final Map<ChunkPos, Integer> GROUND = cache(1024);

    private TrialChambers() {
    }

    private static <T> Map<ChunkPos, T> cache(int size) {
        return new LinkedHashMap<ChunkPos, T>(16, 0.75F, true) {
            @Override
            protected boolean removeEldestEntry(Map.Entry<ChunkPos, T> eldest) {
                return this.size() > size;
            }
        };
    }

    private static boolean isPossible(World level) {
        return !level.isRemote && level.provider.getDimensionType() == DimensionType.OVERWORLD && level.getWorldInfo().isMapFeaturesEnabled()
                && level instanceof WorldServer server && server.getChunkProvider().chunkGenerator instanceof ChunkGeneratorOverworld
                && BackportCapabilities.isFeatureEnabled("onetwentyone:trial_chambers");
    }

    /** The only chunk of a square of 34 chunks where the chambers can start. */
    private static ChunkPos candidate(World level, int squareX, int squareZ) {
        Random random = new Random(squareX * 341873128712L + squareZ * 132897987541L + level.getSeed() + SALT);
        int range = SPACING - SEPARATION;
        int x = squareX * SPACING + random.nextInt(range);
        return new ChunkPos(x, squareZ * SPACING + random.nextInt(range));
    }

    private static Set<ChunkPos> around(World level, int chunkX, int chunkZ) {
        Set<ChunkPos> found = new LinkedHashSet<>();
        for (int dx = -REACH; dx <= REACH; dx += REACH) {
            for (int dz = -REACH; dz <= REACH; dz += REACH) {
                ChunkPos chunk = candidate(level, Math.floorDiv(chunkX + dx, SPACING), Math.floorDiv(chunkZ + dz, SPACING));
                if (Math.abs(chunk.x - chunkX) <= REACH && Math.abs(chunk.z - chunkZ) <= REACH) {
                    found.add(chunk);
                }
            }
        }
        return found;
    }

    /** The rooms of the chambers that start in this chunk, none where the ground is too low. */
    static synchronized List<TrialRoom> layout(World level, ChunkPos chunk) {
        if (knownWorld != level) {
            LAYOUTS.clear();
            GROUND.clear();
            knownWorld = level;
        }
        List<TrialRoom> known = LAYOUTS.get(chunk);
        if (known == null) {
            if (pools == null) {
                pools = new TrialPools();
            }
            known = plan(level, chunk, new Random(chunk.x * 341873128712L ^ chunk.z * 132897987541L ^ level.getSeed()));
            LAYOUTS.put(chunk, known);
        }
        return known;
    }

    private static List<TrialRoom> plan(World level, ChunkPos chunk, Random random) {
        TrialRoom start = TrialRoom.of(pools.start(random), new BlockPos(chunk.getXStart(), HIGHEST_START, chunk.getZStart()), Rotation.values()[random.nextInt(4)]);
        int x = (start.box().minX + start.box().maxX) / 2;
        int z = (start.box().minZ + start.box().maxZ) / 2;
        // The ground is 64 blocks deep here: the rooms may not grow out of it. Under a sea the first room lies lower.
        int roof = lowestGround(level, x, z) - COVER;
        start = start.lift(-Math.max(0, start.box().maxY + 1 - roof));
        if (start.box().minY < LOWEST) {
            return Collections.emptyList();
        }
        List<TrialRoom> rooms = new ChamberAssembler(pools, random, SIZE).assemble(start,
                new StructureBoundingBox(x - MAX_DISTANCE, LOWEST, z - MAX_DISTANCE, x + MAX_DISTANCE, roof, z + MAX_DISTANCE));
        int bottom = rooms.stream().mapToInt(room -> room.box().minY).min().orElse(LOWEST);
        int top = rooms.stream().mapToInt(room -> room.box().maxY).max().orElse(LOWEST);
        int ground = roof + COVER;
        for (TrialRoom room : rooms) {
            if (room.box().maxY > top - 12) {
                ground = Math.min(ground, ground(level, (room.box().minX + room.box().maxX) / 2, (room.box().minZ + room.box().maxZ) / 2));
            }
        }
        int lowest = LOWEST - bottom;
        int highest = ground - COVER - top;
        if (highest < lowest) {
            return Collections.emptyList();
        }
        int rise = lowest + random.nextInt(Math.min(highest - lowest, 12) + 1);
        return rooms.stream().map(room -> room.lift(rise)).collect(Collectors.toList());
    }

    private static int lowestGround(World level, int x, int z) {
        int ground = 255;
        for (int dx = -SAMPLES; dx <= SAMPLES; dx += SAMPLES) {
            for (int dz = -SAMPLES; dz <= SAMPLES; dz += SAMPLES) {
                ground = Math.min(ground, ground(level, x + dx, z + dz));
            }
        }
        return ground;
    }

    /** The height of the ground in the middle of a chunk before anything else is made, water left out. */
    private static int ground(World level, int x, int z) {
        return GROUND.computeIfAbsent(new ChunkPos(x >> 4, z >> 4), chunk -> {
            ChunkPrimer blocks = new ChunkPrimer();
            ((ChunkGeneratorOverworld) ((WorldServer) level).getChunkProvider().chunkGenerator).setBlocksInChunk(chunk.x, chunk.z, blocks);
            int height = 255;
            while (height > 0 && !blocks.getBlockState(8, height, 8).getMaterial().blocksMovement()) {
                height--;
            }
            return height + 1;
        });
    }

    /** Builds the parts of the chambers that lie in the area that this chunk populates. */
    public static void generate(World level, int chunkX, int chunkZ) {
        if (!isPossible(level)) {
            return;
        }
        int x = chunkX * 16 + 8;
        int z = chunkZ * 16 + 8;
        StructureBoundingBox area = new StructureBoundingBox(x, 0, z, x + 15, 255, z + 15);
        boolean instantly = BlockFalling.fallInstantly;
        BlockFalling.fallInstantly = true;
        around(level, chunkX, chunkZ).forEach(chunk -> layout(level, chunk).forEach(room -> room.place(level, area)));
        BlockFalling.fallInstantly = instantly;
    }

    private static boolean touches(World level, int chunkX, int chunkZ, StructureBoundingBox area) {
        return isPossible(level) && around(level, chunkX, chunkZ).stream().anyMatch(chunk -> layout(level, chunk).stream().anyMatch(room -> room.box().intersectsWith(area)));
    }

    /** Lakes and dungeons of a chunk reach into the chunks around, and they would cut into the rooms. */
    public static boolean isNear(World level, int chunkX, int chunkZ) {
        return touches(level, chunkX, chunkZ, new StructureBoundingBox(chunkX * 16 - 8, 0, chunkZ * 16 - 8, chunkX * 16 + 40, 255, chunkZ * 16 + 40));
    }

    public static boolean isInside(World level, BlockPos pos) {
        return touches(level, pos.getX() >> 4, pos.getZ() >> 4, new StructureBoundingBox(pos, pos));
    }

    /** @param isNew only a place where nobody has been */
    @Nullable
    public static BlockPos nearest(World level, BlockPos from, boolean isNew) {
        if (!isPossible(level)) {
            return null;
        }
        int centerX = Math.floorDiv(from.getX() >> 4, SPACING);
        int centerZ = Math.floorDiv(from.getZ() >> 4, SPACING);
        for (int ring = 0; ring <= SEARCH_RADIUS; ring++) {
            BlockPos best = null;
            for (int x = -ring; x <= ring; x++) {
                boolean side = Math.abs(x) == ring;
                for (int z = -ring; z <= ring; z += side || ring == 0 ? 1 : 2 * ring) {
                    ChunkPos chunk = candidate(level, centerX + x, centerZ + z);
                    BlockPos place = new BlockPos(chunk.getXStart() + 8, 64, chunk.getZStart() + 8);
                    if ((best == null || flat(place, from) < flat(best, from)) && !(isNew && level.isChunkGeneratedAt(chunk.x, chunk.z)) && !layout(level, chunk).isEmpty()) {
                        best = place;
                    }
                }
            }
            if (best != null) {
                return best;
            }
        }
        return null;
    }

    private static double flat(BlockPos a, BlockPos b) {
        return Later.square(a.getX() - b.getX()) + Later.square(a.getZ() - b.getZ());
    }
}
