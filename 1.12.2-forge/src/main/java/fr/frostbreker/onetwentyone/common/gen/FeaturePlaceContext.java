package fr.frostbreker.onetwentyone.common.gen;

import fr.frostbreker.onetwentyone.common.compat.C;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

import java.util.Random;

/** What a feature gets: the world, the random, the origin and its config, and the area where the mod's biome is. */
public final class FeaturePlaceContext<C> {
    private final World level;
    private final Random random;
    private final BlockPos origin;
    private final C config;
    private final BlockPredicate biome;

    public FeaturePlaceContext(World level, Random random, BlockPos origin, C config, BlockPredicate biome) {
        this.level = level;
        this.random = random;
        this.origin = origin;
        this.config = config;
        this.biome = biome;
    }

    public World level() {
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
