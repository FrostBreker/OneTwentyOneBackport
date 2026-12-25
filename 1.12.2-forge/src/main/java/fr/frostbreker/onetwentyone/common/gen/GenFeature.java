package fr.frostbreker.onetwentyone.common.gen;

import com.google.gson.JsonObject;
import fr.frostbreker.onetwentyone.common.compat.C;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

import java.util.Random;
import java.util.function.Function;

/** A feature type with its config parser. */
public abstract class GenFeature<C> {
    private final Function<JsonObject, C> parser;

    protected GenFeature(Function<JsonObject, C> parser) {
        this.parser = parser;
    }

    public abstract boolean place(FeaturePlaceContext<C> context);

    protected void setBlock(World level, BlockPos pos, net.minecraft.block.state.IBlockState state) {
        level.setBlockState(pos, state, 2 | 16);
    }

    /** The feature with a config: configured_feature. */
    public interface Configured {
        boolean place(World level, Random random, BlockPos pos, BlockPredicate biome);
    }

    public Configured configure(JsonObject json) {
        C config = this.parser.apply(json);
        return (level, random, pos, biome) -> this.place(new FeaturePlaceContext<>(level, random, pos, config, biome));
    }
}
