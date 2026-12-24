package fr.frostbreker.onetwentyone.worldgen.engine;

import com.google.gson.JsonObject;
import net.minecraft.block.BlockState;
import net.minecraft.util.Direction;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.ISeedReader;

import java.util.LinkedHashSet;
import java.util.Random;
import java.util.Set;

/** A round patch of other ground with plants on it. Only the floor and one block of depth are used here. */
final class VegetationPatchFeature extends GenFeature<VegetationPatchFeature.Config> {
    VegetationPatchFeature() {
        super(Config::new);
    }

    static final class Config {
        private final String replaceable;
        private final StateProvider ground;
        private final PlacedFeature plants;
        private final IntProvider radius;
        private final int height;
        private final float plantChance;
        private final float edgeChance;

        private Config(JsonObject json) {
            this.replaceable = json.get("replaceable").getAsString().substring(1);
            this.ground = StateProvider.parse(json.get("ground_state"));
            this.plants = PlacedFeature.parse(json.get("vegetation_feature"));
            this.radius = IntProvider.parse(json.get("xz_radius"));
            this.height = json.get("vertical_range").getAsInt();
            this.plantChance = json.get("vegetation_chance").getAsFloat();
            this.edgeChance = json.get("extra_edge_column_chance").getAsFloat();
        }
    }

    @Override
    public boolean place(FeaturePlaceContext<Config> context) {
        Config config = context.config();
        ISeedReader level = context.level();
        Random random = context.random();
        int wide = config.radius.sample(random) + 1;
        int deep = config.radius.sample(random) + 1;
        Set<BlockPos> patch = new LinkedHashSet<>();
        for (int x = -wide; x <= wide; x++) {
            for (int z = -deep; z <= deep; z++) {
                boolean edgeX = Math.abs(x) == wide;
                boolean edgeZ = Math.abs(z) == deep;
                if (edgeX && edgeZ || (edgeX || edgeZ) && random.nextFloat() > config.edgeChance) {
                    continue;
                }
                BlockPos ground = findGround(level, context.origin().offset(x, 0, z), config.height);
                if (ground != null && cover(level, random, ground, config)) {
                    patch.add(ground);
                }
            }
        }
        for (BlockPos ground : patch) {
            if (random.nextFloat() < config.plantChance) {
                config.plants.place(level, random, ground.above(), context.biome());
            }
        }
        return !patch.isEmpty();
    }

    /** The floor under a free place, a few blocks up or down. */
    private static BlockPos findGround(ISeedReader level, BlockPos start, int height) {
        BlockPos.Mutable pos = start.mutable();
        for (int i = 0; i < height && level.isEmptyBlock(pos); i++) {
            pos.move(Direction.DOWN);
        }
        for (int i = 0; i < height && !level.isEmptyBlock(pos); i++) {
            pos.move(Direction.UP);
        }
        BlockPos ground = pos.below();
        return level.isEmptyBlock(pos) && level.getBlockState(ground).isFaceSturdy(level, ground, Direction.UP) ? ground : null;
    }

    private static boolean cover(ISeedReader level, Random random, BlockPos pos, Config config) {
        BlockState ground = config.ground.getState(random, pos);
        BlockState old = level.getBlockState(pos);
        if (!old.is(ground.getBlock())) {
            if (!Gen.tag(config.replaceable).contains(old.getBlock())) {
                return false;
            }
            level.setBlock(pos, ground, 2);
        }
        return true;
    }
}
