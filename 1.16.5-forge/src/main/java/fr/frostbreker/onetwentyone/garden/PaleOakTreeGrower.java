package fr.frostbreker.onetwentyone.garden;

import fr.frostbreker.onetwentyone.worldgen.engine.GenFeatures;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.trees.BigTree;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.gen.ChunkGenerator;
import net.minecraft.world.gen.feature.BaseTreeFeatureConfig;
import net.minecraft.world.gen.feature.ConfiguredFeature;
import net.minecraft.world.server.ServerWorld;

import javax.annotation.Nullable;
import java.util.Random;

/** Four saplings make a pale oak, without heart nor moss. */
public class PaleOakTreeGrower extends BigTree {
    @Nullable
    @Override
    protected ConfiguredFeature<BaseTreeFeatureConfig, ?> getConfiguredFeature(Random random, boolean flowers) {
        return null;
    }

    @Nullable
    @Override
    protected ConfiguredFeature<BaseTreeFeatureConfig, ?> getConfiguredMegaFeature(Random random) {
        return null;
    }

    @Override
    public boolean placeMega(ServerWorld level, ChunkGenerator generator, BlockPos pos, BlockState sapling, Random random, int x, int z) {
        BlockPos corner = pos.offset(x, 0, z);
        BlockPos[] four = {corner, corner.east(), corner.south(), corner.east().south()};
        for (BlockPos one : four) {
            level.setBlock(one, Blocks.AIR.defaultBlockState(), 4);
        }
        if (GenFeatures.placeHere("pale_oak_bonemeal", level, random, corner)) {
            return true;
        }
        for (BlockPos one : four) {
            level.setBlock(one, sapling, 4);
        }
        return false;
    }
}
