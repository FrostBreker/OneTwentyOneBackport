package fr.frostbreker.onetwentyone.spring;

import fr.frostbreker.onetwentyone.common.compat.C;
import net.minecraft.block.state.IBlockState;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.Random;

/** Plants that bone meal copies to a free block beside them. */
public final class PlantSpread {
    private PlantSpread() {
    }

    public static boolean canSpread(World level, BlockPos pos, IBlockState plant) {
        return firstFree(Arrays.asList(EnumFacing.HORIZONTALS), level, pos, plant).isPresent();
    }

    public static Optional<BlockPos> findPlace(World level, BlockPos pos, IBlockState plant, Random random) {
        List<EnumFacing> directions = new ArrayList<>(Arrays.asList(EnumFacing.HORIZONTALS));
        Collections.shuffle(directions, random);
        return firstFree(directions, level, pos, plant);
    }

    private static Optional<BlockPos> firstFree(List<EnumFacing> directions, World level, BlockPos pos, IBlockState plant) {
        for (EnumFacing direction : directions) {
            BlockPos side = pos.offset(direction);
            if (level.isAirBlock(side) && C.canSurvive(plant, level, side)) {
                return Optional.of(side);
            }
        }
        return Optional.empty();
    }
}
