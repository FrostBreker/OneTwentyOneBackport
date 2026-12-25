package fr.frostbreker.onetwentyone.common.gen;

import com.google.gson.JsonObject;
import fr.frostbreker.onetwentyone.common.compat.C;
import net.minecraft.block.state.IBlockState;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

import javax.annotation.Nullable;
import java.util.LinkedHashSet;
import java.util.Random;
import java.util.Set;

/** A round patch of other ground with plants on it. Only the floor and one block of depth are used here. */
final class VegetationPatchFeature extends GenFeature<VegetationPatchFeature.Config> {
    VegetationPatchFeature() {
        super(Config::new);
    }

    static final class Config {
        private final BlockSet replaceable;
        private final StateProvider ground;
        private final PlacedFeature plants;
        private final IntProvider radius;
        private final int height;
        private final float plantChance;
        private final float edgeChance;

        private Config(JsonObject json) {
            this.replaceable = BlockSet.parse(json.get("replaceable"));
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
        World level = context.level();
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
                BlockPos ground = findGround(level, context.origin().add(x, 0, z), config.height);
                if (ground != null && this.cover(level, random, ground, config)) {
                    patch.add(ground);
                }
            }
        }
        for (BlockPos ground : patch) {
            if (random.nextFloat() < config.plantChance) {
                config.plants.place(level, random, ground.up(), context.biome());
            }
        }
        return !patch.isEmpty();
    }

    /** The floor under a free place, a few blocks up or down. */
    private static @Nullable BlockPos findGround(World level, BlockPos start, int height) {
        BlockPos.MutableBlockPos pos = C.mutable(start);
        for (int i = 0; i < height && level.isAirBlock(pos); i++) {
            pos.move(EnumFacing.DOWN);
        }
        for (int i = 0; i < height && !level.isAirBlock(pos); i++) {
            pos.move(EnumFacing.UP);
        }
        BlockPos ground = pos.down();
        return level.isAirBlock(pos) && C.isFaceSturdy(level.getBlockState(ground), level, ground, EnumFacing.UP) ? ground : null;
    }

    private boolean cover(World level, Random random, BlockPos pos, Config config) {
        IBlockState ground = config.ground.getState(random, pos);
        IBlockState old = level.getBlockState(pos);
        if (old.getBlock() != ground.getBlock()) {
            if (!config.replaceable.contains(old)) {
                return false;
            }
            this.setBlock(level, pos, ground);
        }
        return true;
    }
}
