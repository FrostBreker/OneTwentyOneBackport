package fr.frostbreker.onetwentyone.garden.worldgen;

import com.mojang.serialization.Codec;
import fr.frostbreker.onetwentyone.garden.CreakingHeartBlock;
import fr.frostbreker.onetwentyone.garden.CreakingHeartState;
import fr.frostbreker.onetwentyone.garden.PaleGarden;
import net.minecraft.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.levelgen.feature.treedecorators.TreeDecorator;
import net.minecraft.world.level.levelgen.feature.treedecorators.TreeDecoratorType;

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
    public void place(Context context) {
        if (context.logs().isEmpty() || context.random().nextFloat() >= this.probability) {
            return;
        }
        for (BlockPos log : Util.shuffledCopy(context.logs(), context.random())) {
            if (isCovered(context, log)) {
                context.setBlock(log, PaleGarden.CREAKING_HEART.get().defaultBlockState().setValue(CreakingHeartBlock.STATE, CreakingHeartState.DORMANT)
                        .setValue(CreakingHeartBlock.NATURAL, true));
                return;
            }
        }
    }

    private static boolean isCovered(Context context, BlockPos log) {
        for (Direction direction : Direction.values()) {
            if (!context.level().isStateAtPosition(log.relative(direction), state -> state.is(BlockTags.LOGS))) {
                return false;
            }
        }
        return true;
    }
}
