package fr.frostbreker.onetwentyone.garden.worldgen;

import com.mojang.serialization.Codec;
import fr.frostbreker.onetwentyone.compat.TreeContext;
import fr.frostbreker.onetwentyone.garden.CreakingHeartBlock;
import fr.frostbreker.onetwentyone.garden.CreakingHeartState;
import fr.frostbreker.onetwentyone.garden.PaleGarden;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Direction;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MutableBoundingBox;
import net.minecraft.world.ISeedReader;
import net.minecraft.world.gen.treedecorator.TreeDecorator;
import net.minecraft.world.gen.treedecorator.TreeDecoratorType;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import java.util.Set;

/** Hides a heart in a tree, where logs cover all its sides. */
public class CreakingHeartDecorator extends TreeDecorator {
    public static final Codec<CreakingHeartDecorator> CODEC = Codec.floatRange(0.0F, 1.0F).fieldOf("probability")
            .xmap(CreakingHeartDecorator::new, decorator -> decorator.probability).codec();
    private final float probability;

    public CreakingHeartDecorator(float probability) {
        this.probability = probability;
    }

    @Override
    protected TreeDecoratorType<?> type() {
        return PaleGarden.CREAKING_HEART_DECORATOR.get();
    }

    @Override
    public void place(ISeedReader level, Random random, List<BlockPos> logs, List<BlockPos> leaves, Set<BlockPos> changed, MutableBoundingBox box) {
        this.place(new TreeContext(level, (pos, state) -> this.setBlock(level, pos, state, changed, box), random, logs, leaves));
    }

    private void place(TreeContext context) {
        if (context.logs().isEmpty() || context.random().nextFloat() >= this.probability) {
            return;
        }
        for (BlockPos log : shuffled(context.logs(), context.random())) {
            if (isCovered(context, log)) {
                context.setBlock(log, PaleGarden.CREAKING_HEART.get().defaultBlockState().setValue(CreakingHeartBlock.STATE, CreakingHeartState.DORMANT)
                        .setValue(CreakingHeartBlock.NATURAL, true));
                return;
            }
        }
    }

    private static boolean isCovered(TreeContext context, BlockPos log) {
        for (Direction direction : Direction.values()) {
            if (!context.level().isStateAtPosition(log.relative(direction), state -> state.is(BlockTags.LOGS))) {
                return false;
            }
        }
        return true;
    }

    private static List<BlockPos> shuffled(List<BlockPos> list, Random random) {
        List<BlockPos> copy = new ArrayList<>(list);
        Collections.shuffle(copy, random);
        return copy;
    }
}
