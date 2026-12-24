package fr.frostbreker.onetwentyone.garden.worldgen;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import fr.frostbreker.onetwentyone.compat.TreeContext;
import fr.frostbreker.onetwentyone.garden.HangingMossBlock;
import fr.frostbreker.onetwentyone.garden.PaleGarden;
import fr.frostbreker.onetwentyone.worldgen.engine.GenFeatures;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MutableBoundingBox;
import net.minecraft.util.math.vector.Vector3i;
import net.minecraft.world.ISeedReader;
import net.minecraft.world.gen.treedecorator.TreeDecorator;
import net.minecraft.world.gen.treedecorator.TreeDecoratorType;

import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Random;
import java.util.Set;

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
    public void place(ISeedReader level, Random random, List<BlockPos> logs, List<BlockPos> leaves, Set<BlockPos> changed, MutableBoundingBox box) {
        this.place(new TreeContext(level, (pos, state) -> this.setBlock(level, pos, state, changed, box), random, logs, leaves));
    }

    private void place(TreeContext context) {
        if (context.logs().isEmpty()) {
            return;
        }
        Random random = context.random();
        if (random.nextFloat() < this.ground) {
            BlockPos foot = Collections.min(context.logs(), Comparator.comparingInt(Vector3i::getY));
            GenFeatures.placeHere("pale_moss_patch", context.level(), random, foot.above());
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
