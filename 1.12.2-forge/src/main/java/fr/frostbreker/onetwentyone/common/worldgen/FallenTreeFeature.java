package fr.frostbreker.onetwentyone.common.worldgen;

import com.github.bsideup.jabel.Desugar;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import fr.frostbreker.onetwentyone.common.compat.C;
import fr.frostbreker.onetwentyone.common.compat.J8;
import fr.frostbreker.onetwentyone.common.gen.FeaturePlaceContext;
import fr.frostbreker.onetwentyone.common.gen.Gen;
import fr.frostbreker.onetwentyone.common.gen.GenFeature;
import fr.frostbreker.onetwentyone.common.gen.IntProvider;
import fr.frostbreker.onetwentyone.common.gen.StateProvider;
import fr.frostbreker.onetwentyone.common.gen.TreeDecorators;
import net.minecraft.block.BlockLog;
import net.minecraft.block.BlockRotatedPillar;
import net.minecraft.block.state.IBlockState;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;
import java.util.function.Function;

/**
 * 1.21.5 fallen_tree feature (Wilderness Bound 04 §4, 26.4.1 FallenTreeFeature): a one-block stump and, a little
 * further, a log lying on the ground.
 */
public class FallenTreeFeature extends GenFeature<FallenTreeFeature.Config> {
    private static final int MAX_GROUND_GAP = 2;

    @Desugar
    public record Config(StateProvider trunkProvider, IntProvider logLength, JsonArray stumpDecorators, JsonArray logDecorators) {
        static Config parse(JsonObject o) {
            return new Config(StateProvider.parse(o.get("trunk_provider")), IntProvider.parse(o.get("log_length")),
                    o.getAsJsonArray("stump_decorators"), o.getAsJsonArray("log_decorators"));
        }
    }

    public FallenTreeFeature() {
        super(Config::parse);
    }

    @Override
    public boolean place(FeaturePlaceContext<Config> context) {
        Config config = context.config();
        World level = context.level();
        Random random = context.random();
        BlockPos origin = context.origin();
        BlockPos stump = this.placeLogBlock(level, random, config, C.mutable(origin), Function.identity());
        decorateLogs(level, random, Collections.singleton(stump), config.stumpDecorators());
        EnumFacing direction = EnumFacing.Plane.HORIZONTAL.random(random);
        int logLength = config.logLength().sample(random) - 2;
        BlockPos.MutableBlockPos start = C.mutable(origin.offset(direction, 2 + random.nextInt(2)));
        start.move(EnumFacing.UP, 1);
        for (int i = 0; i < 6 && !this.mayPlaceOn(level, start); ++i) {
            start.move(EnumFacing.DOWN);
        }
        if (this.canPlaceEntireLog(level, logLength, start, direction)) {
            Set<BlockPos> logs = new HashSet<>();
            for (int i = 0; i < logLength; ++i) {
                logs.add(this.placeLogBlock(level, random, config, start, sideways(direction)));
                start.move(direction);
            }
            decorateLogs(level, random, logs, config.logDecorators());
        }
        return true;
    }

    private boolean canPlaceEntireLog(World level, int logLength, BlockPos.MutableBlockPos start, EnumFacing direction) {
        int gap = 0;
        for (int i = 0; i < logLength; ++i) {
            if (!Gen.isTreeReplaceable(level.getBlockState(start))) {
                return false;
            }
            if (!this.isOverSolidGround(level, start)) {
                if (++gap > MAX_GROUND_GAP) {
                    return false;
                }
            } else {
                gap = 0;
            }
            start.move(direction);
        }
        start.move(direction.getOpposite(), logLength);
        return true;
    }

    private boolean mayPlaceOn(World level, BlockPos pos) {
        return Gen.isTreeReplaceable(level.getBlockState(pos)) && this.isOverSolidGround(level, pos);
    }

    private boolean isOverSolidGround(World level, BlockPos pos) {
        return C.isFaceSturdy(level.getBlockState(pos.down()), level, pos, EnumFacing.UP);
    }

    private BlockPos placeLogBlock(World level, Random random, Config config, BlockPos.MutableBlockPos pos,
                                   Function<IBlockState, IBlockState> modifier) {
        level.setBlockState(pos, modifier.apply(config.trunkProvider().getState(random, pos)), 3);
        return pos.toImmutable();
    }

    private static void decorateLogs(World level, Random random, Set<BlockPos> logs, JsonArray decorators) {
        List<BlockPos> sorted = new ArrayList<>(logs);
        sorted.sort(Comparator.<BlockPos>comparingInt(BlockPos::getY).thenComparing(Comparator.naturalOrder()));
        TreeDecorators.place(decorators, level, random, sorted, J8.listOf());
    }

    /** The logs of the game have an axis property of their own. */
    private static Function<IBlockState, IBlockState> sideways(EnumFacing direction) {
        return state -> state.getPropertyKeys().contains(BlockLog.LOG_AXIS)
                ? state.withProperty(BlockLog.LOG_AXIS, BlockLog.EnumAxis.fromFacingAxis(direction.getAxis()))
                : state.getPropertyKeys().contains(BlockRotatedPillar.AXIS) ? state.withProperty(BlockRotatedPillar.AXIS, direction.getAxis()) : state;
    }
}
