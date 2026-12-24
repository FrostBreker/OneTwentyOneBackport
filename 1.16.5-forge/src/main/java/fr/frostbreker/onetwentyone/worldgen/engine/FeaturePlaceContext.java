package fr.frostbreker.onetwentyone.worldgen.engine;

import net.minecraft.util.math.BlockPos;
import net.minecraft.world.ISeedReader;

import java.util.Random;

/** What a feature gets: the world, the random, the origin and its config, and the area where the mod's biome is. */
public final class FeaturePlaceContext<C> {
    private final ISeedReader level;
    private final Random random;
    private final BlockPos origin;
    private final C config;
    private final BlockPredicate biome;

    public FeaturePlaceContext(ISeedReader level, Random random, BlockPos origin, C config, BlockPredicate biome) {
        this.level = level;
        this.random = random;
        this.origin = origin;
        this.config = config;
        this.biome = biome;
    }

    public ISeedReader level() {
        return this.level;
    }

    public Random random() {
        return this.random;
    }

    public BlockPos origin() {
        return this.origin;
    }

    public C config() {
        return this.config;
    }

    public BlockPredicate biome() {
        return this.biome;
    }
}
