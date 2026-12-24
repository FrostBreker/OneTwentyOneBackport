package fr.frostbreker.onetwentyone.spring;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.state.BlockState;

import java.util.Optional;

/** Plants that bone meal copies to a free block beside them. */
public final class PlantSpread {
    private PlantSpread() {
    }

    public static boolean canSpread(BlockGetter view, BlockPos pos, BlockState plant) {
        return view instanceof LevelReader level && firstFree(Direction.Plane.HORIZONTAL, level, pos, plant).isPresent();
    }

    public static Optional<BlockPos> findPlace(LevelReader level, BlockPos pos, BlockState plant, RandomSource random) {
        return firstFree(Direction.Plane.HORIZONTAL.shuffledCopy(random), level, pos, plant);
    }

    private static Optional<BlockPos> firstFree(Iterable<Direction> directions, LevelReader level, BlockPos pos, BlockState plant) {
        for (Direction direction : directions) {
            BlockPos side = pos.relative(direction);
            if (level.isEmptyBlock(side) && plant.canSurvive(level, side)) {
                return Optional.of(side);
            }
        }
        return Optional.empty();
    }
}
