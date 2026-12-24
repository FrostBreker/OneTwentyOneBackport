package fr.frostbreker.onetwentyone.spring.worldgen;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import fr.frostbreker.onetwentyone.compat.TreeContext;
import fr.frostbreker.onetwentyone.spring.SpringToLife;
import net.minecraft.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.level.LevelSimulatedReader;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider;
import net.minecraft.world.level.levelgen.feature.treedecorators.TreeDecorator;
import net.minecraft.world.level.levelgen.feature.treedecorators.TreeDecoratorType;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import java.util.function.BiConsumer;

/** Blocks on the sides of some logs: mushrooms on a fallen trunk. */
public class AttachedToLogsDecorator extends TreeDecorator {
    public static final Codec<AttachedToLogsDecorator> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.floatRange(0.0F, 1.0F).fieldOf("probability").forGetter(decorator -> decorator.probability),
            BlockStateProvider.CODEC.fieldOf("block_provider").forGetter(decorator -> decorator.block),
            ExtraCodecs.nonEmptyList(Direction.CODEC.listOf()).fieldOf("directions").forGetter(decorator -> decorator.directions))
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
    public void place(LevelSimulatedReader level, BiConsumer<BlockPos, BlockState> setter, Random random, List<BlockPos> logs, List<BlockPos> leaves) {
        this.place(new TreeContext(level, setter, random, logs, leaves));
    }

    private void place(TreeContext context) {
        Random random = context.random();
        for (BlockPos log : shuffled(context.logs(), random)) {
            BlockPos side = log.relative(Util.getRandom(this.directions, random));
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
