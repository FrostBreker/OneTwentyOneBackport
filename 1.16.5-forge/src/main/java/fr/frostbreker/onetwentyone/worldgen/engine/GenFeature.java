package fr.frostbreker.onetwentyone.worldgen.engine;

import com.google.gson.JsonObject;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.ISeedReader;

import java.util.Random;
import java.util.function.Function;

/** A feature type with its config parser. */
public abstract class GenFeature<C> {
    private final Function<JsonObject, C> parser;

    protected GenFeature(Function<JsonObject, C> parser) {
        this.parser = parser;
    }

    public abstract boolean place(FeaturePlaceContext<C> context);

    protected void setBlock(ISeedReader level, BlockPos pos, net.minecraft.block.BlockState state) {
        level.setBlock(pos, state, 2);
    }

    /** The feature with a config: configured_feature. */
    public interface Configured {
        boolean place(ISeedReader level, Random random, BlockPos pos, BlockPredicate biome);
    }

    public Configured configure(JsonObject json) {
        C config = this.parser.apply(json);
        return (level, random, pos, biome) -> this.place(new FeaturePlaceContext<>(level, random, pos, config, biome));
    }
}
