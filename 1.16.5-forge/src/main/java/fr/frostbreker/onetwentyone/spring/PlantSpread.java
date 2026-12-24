package fr.frostbreker.onetwentyone.spring;

import fr.frostbreker.onetwentyone.util.Later;
import net.minecraft.block.BlockState;
import net.minecraft.util.Direction;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockReader;
import net.minecraft.world.IWorldReader;

import java.util.Optional;
import java.util.Random;

/** Plants that bone meal copies to a free block beside them. */
public final class PlantSpread {
    private PlantSpread() {
    }

    public static boolean canSpread(IBlockReader view, BlockPos pos, BlockState plant) {
        return view instanceof IWorldReader level && firstFree(Direction.Plane.HORIZONTAL, level, pos, plant).isPresent();
    }

    public static Optional<BlockPos> findPlace(IWorldReader level, BlockPos pos, BlockState plant, Random random) {
        return firstFree(Later.shuffled(Direction.Plane.HORIZONTAL.stream().toArray(Direction[]::new), random), level, pos, plant);
    }

    private static Optional<BlockPos> firstFree(Iterable<Direction> directions, IWorldReader level, BlockPos pos, BlockState plant) {
        for (Direction direction : directions) {
            BlockPos side = pos.relative(direction);
            if (level.isEmptyBlock(side) && plant.canSurvive(level, side)) {
                return Optional.of(side);
            }
        }
        return Optional.empty();
    }
}
