package fr.frostbreker.onetwentyone.common.worldgen;

import fr.frostbreker.onetwentyone.common.gen.BlockPredicate;
import fr.frostbreker.onetwentyone.common.gen.GenFeatures;
import fr.frostbreker.onetwentyone.garden.worldgen.PaleGardenBiome;
import fr.frostbreker.onetwentyone.worldgen.TrialChambers;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.DimensionType;
import net.minecraft.world.World;
import net.minecraft.world.WorldType;
import net.minecraft.world.chunk.IChunkProvider;
import net.minecraft.world.gen.IChunkGenerator;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.IWorldGenerator;
import net.minecraftforge.fml.common.registry.GameRegistry;

import javax.annotation.Nullable;
import java.util.Random;

/** Starts the steps of the mod for every chunk of the overworld. */
public final class ModWorldGen implements IWorldGenerator {
    private static @Nullable World lastWorld;
    private static @Nullable ChunkPos lastChunk;

    private ModWorldGen() {
    }

    public static void setup() {
        BiomeChanges.load();
        PaleGardenBiome.addToOverworld();
        GameRegistry.registerWorldGenerator(new ModWorldGen(), 0);
        MinecraftForge.TERRAIN_GEN_BUS.register(BiomeChanges.class);
        MinecraftForge.EVENT_BUS.register(BiomeChanges.class);
    }

    static boolean isOverworld(World level) {
        return !level.isRemote && level.provider.getDimensionType() == DimensionType.OVERWORLD && level.getWorldType() != WorldType.FLAT;
    }

    /** False when the last call was about the same chunk. */
    static boolean isFirst(World level, ChunkPos chunk) {
        if (level == lastWorld && chunk.equals(lastChunk)) {
            return false;
        }
        lastWorld = level;
        lastChunk = chunk;
        return true;
    }

    @Override
    public void generate(Random random, int chunkX, int chunkZ, World level, IChunkGenerator generator, IChunkProvider provider) {
        if (!isOverworld(level)) {
            return;
        }
        lastWorld = null;
        TrialChambers.generate(level, chunkX, chunkZ);
        // The middle of the four chunks that exist: a feature can reach 8 blocks further.
        BlockPos start = new BlockPos(chunkX * 16 + 8, 0, chunkZ * 16 + 8);
        PaleGardenBiome.plants(level, random, start);
        BiomeChanges.plants(level, random, start);
    }

    /** Places the features at the 16x16 columns from the start. */
    public static void run(World level, Random random, BlockPos start, BlockPredicate biome, String... features) {
        for (String feature : features) {
            GenFeatures.placeSafely("onetwentyone:" + feature, level, random, start, biome);
        }
    }
}
