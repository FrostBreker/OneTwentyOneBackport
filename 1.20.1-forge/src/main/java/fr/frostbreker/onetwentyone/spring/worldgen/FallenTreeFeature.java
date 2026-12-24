package fr.frostbreker.onetwentyone.spring.worldgen;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.TreeFeature;
import net.minecraft.world.level.levelgen.feature.treedecorators.TreeDecorator;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** A stump, and the trunk on the ground near it when there is room. */
public class FallenTreeFeature extends Feature<FallenTreeConfiguration> {
    private static final int MAX_FALL = 6;
    private static final int MAX_GAP = 2;

    public FallenTreeFeature(Codec<FallenTreeConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<FallenTreeConfiguration> context) {
        FallenTreeConfiguration config = context.config();
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        BlockPos stump = context.origin();
        this.placeLog(level, stump, config.trunk().getState(random, stump));
        decorate(level, random, Set.of(stump), config.stumpDecorators());

        Direction direction = Direction.Plane.HORIZONTAL.getRandomDirection(random);
        int length = config.length().sample(random) - 2;
        BlockPos start = findGround(level, stump.relative(direction, 2 + random.nextInt(2)));
        if (hasRoom(level, start, direction, length)) {
            Set<BlockPos> logs = new HashSet<>();
            for (int i = 0; i < length; i++) {
                BlockPos pos = start.relative(direction, i);
                BlockState log = config.trunk().getState(random, pos);
                this.placeLog(level, pos, log.hasProperty(RotatedPillarBlock.AXIS) ? log.setValue(RotatedPillarBlock.AXIS, direction.getAxis()) : log);
                logs.add(pos);
            }
            decorate(level, random, logs, config.logDecorators());
        }
        return true;
    }

    private static BlockPos findGround(WorldGenLevel level, BlockPos pos) {
        BlockPos.MutableBlockPos ground = pos.above().mutable();
        for (int i = 0; i < MAX_FALL; i++) {
            if (TreeFeature.validTreePos(level, ground) && isOverSolidGround(level, ground)) {
                break;
            }
            ground.move(Direction.DOWN);
        }
        return ground.immutable();
    }

    private static boolean hasRoom(WorldGenLevel level, BlockPos start, Direction direction, int length) {
        int gap = 0;
        for (int i = 0; i < length; i++) {
            BlockPos pos = start.relative(direction, i);
            if (!TreeFeature.validTreePos(level, pos)) {
                return false;
            }
            gap = isOverSolidGround(level, pos) ? 0 : gap + 1;
            if (gap > MAX_GAP) {
                return false;
            }
        }
        return true;
    }

    private static boolean isOverSolidGround(WorldGenLevel level, BlockPos pos) {
        return level.getBlockState(pos.below()).isFaceSturdy(level, pos.below(), Direction.UP);
    }

    private void placeLog(WorldGenLevel level, BlockPos pos, BlockState log) {
        level.setBlock(pos, log, 3);
        this.markAboveForPostProcessing(level, pos);
    }

    private static void decorate(WorldGenLevel level, RandomSource random, Set<BlockPos> logs, List<TreeDecorator> decorators) {
        if (!decorators.isEmpty()) {
            TreeDecorator.Context context = new TreeDecorator.Context(level, (pos, state) -> level.setBlock(pos, state, 19), random, logs, Set.of(), Set.of());
            decorators.forEach(decorator -> decorator.place(context));
        }
    }
}
