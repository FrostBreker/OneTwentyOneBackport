package fr.frostbreker.onetwentyone.spring.worldgen;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import fr.frostbreker.onetwentyone.spring.SpringToLife;
import net.minecraft.core.BlockPos;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider;
import net.minecraft.world.level.levelgen.feature.treedecorators.TreeDecorator;
import net.minecraft.world.level.levelgen.feature.treedecorators.TreeDecoratorType;
import net.minecraft.world.level.levelgen.structure.BoundingBox;

import java.util.ArrayList;
import java.util.List;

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
    public void place(Context context) {
        List<BlockPos> foot = foot(context);
        if (foot.isEmpty()) {
            return;
        }
        int bottom = foot.get(0).getY();
        BoundingBox box = BoundingBox.encapsulatingPositions(foot.stream().filter(pos -> pos.getY() == bottom).toList()).orElseThrow();
        RandomSource random = context.random();
        for (int i = 0; i < this.tries; i++) {
            BlockPos ground = new BlockPos(random.nextIntBetweenInclusive(box.minX() - this.radius, box.maxX() + this.radius),
                    random.nextIntBetweenInclusive(bottom - this.height, bottom + this.height),
                    random.nextIntBetweenInclusive(box.minZ() - this.radius, box.maxZ() + this.radius));
            BlockPos above = ground.above();
            if (context.level().isStateAtPosition(above, state -> state.isAir() || state.is(Blocks.VINE))
                    && context.level().isStateAtPosition(ground, state -> state.isSolidRender(EmptyBlockGetter.INSTANCE, BlockPos.ZERO))
                    && isUnderOpenSky(context, above)) {
                context.setBlock(above, this.block.getState(random, above));
            }
        }
    }

    /** Leaves do not count as a roof. */
    private static boolean isUnderOpenSky(Context context, BlockPos pos) {
        return !(context.level() instanceof LevelReader level) || level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, pos.getX(), pos.getZ()) <= pos.getY();
    }

    private static List<BlockPos> foot(Context context) {
        if (context.roots().isEmpty()) {
            return context.logs();
        }
        List<BlockPos> foot = new ArrayList<>(context.roots());
        if (!context.logs().isEmpty() && context.roots().get(0).getY() == context.logs().get(0).getY()) {
            foot.addAll(context.logs());
        }
        return foot;
    }
}
