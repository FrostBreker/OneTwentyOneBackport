package fr.frostbreker.onetwentyone.garden.worldgen;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import fr.frostbreker.onetwentyone.compat.TreeContext;
import fr.frostbreker.onetwentyone.garden.HangingMossBlock;
import fr.frostbreker.onetwentyone.garden.PaleGarden;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.core.Vec3i;
import net.minecraft.world.level.LevelSimulatedReader;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.treedecorators.TreeDecorator;
import net.minecraft.world.level.levelgen.feature.treedecorators.TreeDecoratorType;

import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Random;
import java.util.function.BiConsumer;

/** Pale moss around the foot of a tree, and strings of moss under its logs and leaves. */
public class PaleMossDecorator extends TreeDecorator {
    public static final Codec<PaleMossDecorator> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.floatRange(0.0F, 1.0F).fieldOf("leaves_probability").forGetter(decorator -> decorator.leaves),
            Codec.floatRange(0.0F, 1.0F).fieldOf("trunk_probability").forGetter(decorator -> decorator.trunk),
            Codec.floatRange(0.0F, 1.0F).fieldOf("ground_probability").forGetter(decorator -> decorator.ground)).apply(instance, PaleMossDecorator::new));
    private final float leaves;
    private final float trunk;
    private final float ground;

    public PaleMossDecorator(float leaves, float trunk, float ground) {
        this.leaves = leaves;
        this.trunk = trunk;
        this.ground = ground;
    }

    @Override
    protected TreeDecoratorType<?> type() {
        return PaleGarden.PALE_MOSS_DECORATOR.get();
    }

    @Override
    public void place(LevelSimulatedReader level, BiConsumer<BlockPos, BlockState> setter, Random random, List<BlockPos> logs, List<BlockPos> leaves) {
        this.place(new TreeContext(level, setter, random, logs, leaves));
    }

    private void place(TreeContext context) {
        if (context.logs().isEmpty()) {
            return;
        }
        Random random = context.random();
        if (random.nextFloat() < this.ground && context.level() instanceof WorldGenLevel level) {
            BlockPos foot = Collections.min(context.logs(), Comparator.comparingInt(Vec3i::getY));
            level.registryAccess().registryOrThrow(Registry.CONFIGURED_FEATURE_REGISTRY).getOrThrow(PaleGarden.PALE_MOSS_PATCH)
                    .place(level, level.getLevel().getChunkSource().getGenerator(), random, foot.above());
        }
        hang(context, context.logs(), this.trunk);
        hang(context, context.leaves(), this.leaves);
    }

    private static void hang(TreeContext context, List<BlockPos> blocks, float probability) {
        for (BlockPos block : blocks) {
            if (context.random().nextFloat() < probability && context.isAir(block.below())) {
                BlockPos pos = block.below();
                while (context.isAir(pos.below()) && context.random().nextFloat() >= 0.5F) {
                    context.setBlock(pos, PaleGarden.PALE_HANGING_MOSS.get().defaultBlockState().setValue(HangingMossBlock.TIP, false));
                    pos = pos.below();
                }
                context.setBlock(pos, PaleGarden.PALE_HANGING_MOSS.get().defaultBlockState());
            }
        }
    }
}
