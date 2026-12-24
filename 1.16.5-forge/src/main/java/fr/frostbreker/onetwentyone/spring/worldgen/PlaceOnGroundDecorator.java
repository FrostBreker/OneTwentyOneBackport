package fr.frostbreker.onetwentyone.spring.worldgen;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import fr.frostbreker.onetwentyone.compat.TreeContext;
import fr.frostbreker.onetwentyone.spring.SpringToLife;
import net.minecraft.block.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.MutableBoundingBox;
import net.minecraft.world.EmptyBlockReader;
import net.minecraft.world.ISeedReader;
import net.minecraft.world.gen.Heightmap;
import net.minecraft.world.gen.blockstateprovider.BlockStateProvider;
import net.minecraft.world.gen.treedecorator.TreeDecorator;
import net.minecraft.world.gen.treedecorator.TreeDecoratorType;

import java.util.List;
import java.util.Random;
import java.util.Set;

/** Blocks on the ground around the foot of a tree: leaf litter. */
public class PlaceOnGroundDecorator extends TreeDecorator {
    public static final Codec<PlaceOnGroundDecorator> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.intRange(1, Integer.MAX_VALUE).optionalFieldOf("tries", 128).forGetter(decorator -> decorator.tries),
            Codec.intRange(0, Integer.MAX_VALUE).optionalFieldOf("radius", 2).forGetter(decorator -> decorator.radius),
            Codec.intRange(0, Integer.MAX_VALUE).optionalFieldOf("height", 1).forGetter(decorator -> decorator.height),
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
    public void place(ISeedReader level, Random random, List<BlockPos> logs, List<BlockPos> leaves, Set<BlockPos> changed, MutableBoundingBox box) {
        this.place(new TreeContext(level, (pos, state) -> this.setBlock(level, pos, state, changed, box), random, logs, leaves));
    }

    private void place(TreeContext context) {
        List<BlockPos> foot = context.logs();
        if (foot.isEmpty()) {
            return;
        }
        int bottom = foot.get(0).getY();
        MutableBoundingBox box = new MutableBoundingBox(foot.get(0), foot.get(0));
        foot.stream().filter(pos -> pos.getY() == bottom).forEach(pos -> box.expand(new MutableBoundingBox(pos, pos)));
        Random random = context.random();
        for (int i = 0; i < this.tries; i++) {
            BlockPos ground = new BlockPos(MathHelper.nextInt(random, box.x0 - this.radius, box.x1 + this.radius),
                    MathHelper.nextInt(random, bottom - this.height, bottom + this.height),
                    MathHelper.nextInt(random, box.z0 - this.radius, box.z1 + this.radius));
            BlockPos above = ground.above();
            if (context.level().isStateAtPosition(above, state -> state.isAir() || state.is(Blocks.VINE))
                    && context.level().isStateAtPosition(ground, state -> state.isSolidRender(EmptyBlockReader.INSTANCE, BlockPos.ZERO))
                    && isUnderOpenSky(context, above)) {
                context.setBlock(above, this.block.getState(random, above));
            }
        }
    }

    /** Leaves do not count as a roof. */
    private static boolean isUnderOpenSky(TreeContext context, BlockPos pos) {
        return context.level().getHeight(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, pos.getX(), pos.getZ()) <= pos.getY();
    }

}
