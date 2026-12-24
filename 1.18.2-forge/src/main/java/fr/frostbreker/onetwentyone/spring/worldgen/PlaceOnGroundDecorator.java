package fr.frostbreker.onetwentyone.spring.worldgen;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import fr.frostbreker.onetwentyone.compat.TreeContext;
import fr.frostbreker.onetwentyone.spring.SpringToLife;
import net.minecraft.core.BlockPos;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.util.Mth;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.LevelSimulatedReader;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider;
import net.minecraft.world.level.levelgen.feature.treedecorators.TreeDecorator;
import net.minecraft.world.level.levelgen.feature.treedecorators.TreeDecoratorType;
import net.minecraft.world.level.levelgen.structure.BoundingBox;

import java.util.List;
import java.util.Random;
import java.util.function.BiConsumer;

/** Blocks on the ground around the foot of a tree: leaf litter. */
public class PlaceOnGroundDecorator extends TreeDecorator {
    public static final Codec<PlaceOnGroundDecorator> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            ExtraCodecs.POSITIVE_INT.optionalFieldOf("tries", 128).forGetter(decorator -> decorator.tries),
            ExtraCodecs.NON_NEGATIVE_INT.optionalFieldOf("radius", 2).forGetter(decorator -> decorator.radius),
            ExtraCodecs.NON_NEGATIVE_INT.optionalFieldOf("height", 1).forGetter(decorator -> decorator.height),
            BlockStateProvider.CODEC.fieldOf("block_state_provider").forGetter(decorator -> decorator.block)).apply(instance, PlaceOnGroundDecorator::new));
    private final int tries;
    private final int radius;
    private final int height;
    private final BlockStateProvider block;

    public PlaceOnGroundDecorator(int tries, int radius, int height, BlockStateProvider block) {
        this.tries = tries;
        this.radius = radius;
        this.height = height;
        this.block = block;
    }

    @Override
    protected TreeDecoratorType<?> type() {
        return SpringToLife.PLACE_ON_GROUND.get();
    }

    @Override
    public void place(LevelSimulatedReader level, BiConsumer<BlockPos, BlockState> setter, Random random, List<BlockPos> logs, List<BlockPos> leaves) {
        this.place(new TreeContext(level, setter, random, logs, leaves));
    }

    private void place(TreeContext context) {
        List<BlockPos> foot = context.logs();
        if (foot.isEmpty()) {
            return;
        }
        int bottom = foot.get(0).getY();
        BoundingBox box = BoundingBox.encapsulatingPositions(foot.stream().filter(pos -> pos.getY() == bottom).toList()).orElseThrow();
        Random random = context.random();
        for (int i = 0; i < this.tries; i++) {
            BlockPos ground = new BlockPos(Mth.randomBetweenInclusive(random, box.minX() - this.radius, box.maxX() + this.radius),
                    Mth.randomBetweenInclusive(random, bottom - this.height, bottom + this.height),
                    Mth.randomBetweenInclusive(random, box.minZ() - this.radius, box.maxZ() + this.radius));
            BlockPos above = ground.above();
            if (context.level().isStateAtPosition(above, state -> state.isAir() || state.is(Blocks.VINE))
                    && context.level().isStateAtPosition(ground, state -> state.isSolidRender(EmptyBlockGetter.INSTANCE, BlockPos.ZERO))
                    && isUnderOpenSky(context, above)) {
                context.setBlock(above, this.block.getState(random, above));
            }
        }
    }

    /** Leaves do not count as a roof. */
    private static boolean isUnderOpenSky(TreeContext context, BlockPos pos) {
        return !(context.level() instanceof LevelReader level) || level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, pos.getX(), pos.getZ()) <= pos.getY();
    }

}
