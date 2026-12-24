package fr.frostbreker.onetwentyone.spring.worldgen;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import fr.frostbreker.onetwentyone.compat.TreeContext;
import fr.frostbreker.onetwentyone.spring.SpringToLife;
import net.minecraft.util.Direction;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MutableBoundingBox;
import net.minecraft.world.ISeedReader;
import net.minecraft.world.gen.blockstateprovider.BlockStateProvider;
import net.minecraft.world.gen.treedecorator.TreeDecorator;
import net.minecraft.world.gen.treedecorator.TreeDecoratorType;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import java.util.Set;

/** Blocks on the sides of some logs: mushrooms on a fallen trunk. */
public class AttachedToLogsDecorator extends TreeDecorator {
    private static final Codec<Direction> DIRECTION = Codec.STRING.xmap(Direction::byName, Direction::getName);
    public static final Codec<AttachedToLogsDecorator> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.floatRange(0.0F, 1.0F).fieldOf("probability").forGetter(decorator -> decorator.probability),
            BlockStateProvider.CODEC.fieldOf("block_provider").forGetter(decorator -> decorator.block),
            DIRECTION.listOf().fieldOf("directions").forGetter(decorator -> decorator.directions))
            .apply(instance, AttachedToLogsDecorator::new));
    private final float probability;
    private final BlockStateProvider block;
    private final List<Direction> directions;

    public AttachedToLogsDecorator(float probability, BlockStateProvider block, List<Direction> directions) {
        this.probability = probability;
        this.block = block;
        this.directions = directions;
    }

    @Override
    protected TreeDecoratorType<?> type() {
        return SpringToLife.ATTACHED_TO_LOGS.get();
    }

    @Override
    public void place(ISeedReader level, Random random, List<BlockPos> logs, List<BlockPos> leaves, Set<BlockPos> changed, MutableBoundingBox box) {
        this.place(new TreeContext(level, (pos, state) -> this.setBlock(level, pos, state, changed, box), random, logs, leaves));
    }

    private void place(TreeContext context) {
        Random random = context.random();
        for (BlockPos log : shuffled(context.logs(), random)) {
            BlockPos side = log.relative(this.directions.get(random.nextInt(this.directions.size())));
            if (random.nextFloat() <= this.probability && context.isAir(side)) {
                context.setBlock(side, this.block.getState(random, side));
            }
        }
    }

    private static List<BlockPos> shuffled(List<BlockPos> list, Random random) {
        List<BlockPos> copy = new ArrayList<>(list);
        Collections.shuffle(copy, random);
        return copy;
    }
}
