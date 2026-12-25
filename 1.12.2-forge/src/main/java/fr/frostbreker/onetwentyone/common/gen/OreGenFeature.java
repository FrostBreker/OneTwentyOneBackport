package fr.frostbreker.onetwentyone.common.gen;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.Set;

/** Ore blobs with the rules of the later versions: several targets, tag, height and combined tests, chance to be hidden from air. */
public final class OreGenFeature extends GenFeature<OreGenFeature.Config> {
    public OreGenFeature() {
        super(Config::parse);
    }

    private interface Rule {
        boolean test(IBlockState state, BlockPos pos);

        static Rule parse(JsonObject o) {
            String type = Gen.type(o, "predicate_type");
            switch (type) {
                case "tag_match": {
                    Set<Block> blocks = Gen.tag(o.get("tag").getAsString());
                    return (state, pos) -> blocks.contains(state.getBlock());
                }
                case "onetwentyone:height_match": {
                    int min = o.get("min_inclusive").getAsInt();
                    int max = o.get("max_inclusive").getAsInt();
                    return (state, pos) -> pos.getY() >= min && pos.getY() <= max;
                }
                case "onetwentyone:any_of":
                case "onetwentyone:all_of": {
                    JsonArray array = o.getAsJsonArray("rules");
                    Rule[] rules = new Rule[array.size()];
                    for (int i = 0; i < rules.length; i++) {
                        rules[i] = parse(array.get(i).getAsJsonObject());
                    }
                    boolean any = type.endsWith("any_of");
                    return (state, pos) -> {
                        for (Rule rule : rules) {
                            if (rule.test(state, pos) == any) {
                                return any;
                            }
                        }
                        return !any;
                    };
                }
                default:
                    throw new IllegalStateException("Unknown rule test " + type);
            }
        }
    }

    private static final class Target {
        private final Rule rule;
        private final IBlockState state;

        private Target(Rule rule, IBlockState state) {
            this.rule = rule;
            this.state = state;
        }
    }

    public static final class Config {
        private final int size;
        private final float discardOnAir;
        private final List<Target> targets = new ArrayList<>();

        private Config(int size, float discardOnAir) {
            this.size = size;
            this.discardOnAir = discardOnAir;
        }

        private static Config parse(JsonObject o) {
            Config config = new Config(o.get("size").getAsInt(), o.get("discard_chance_on_air_exposure").getAsFloat());
            for (JsonElement e : o.getAsJsonArray("targets")) {
                JsonObject target = e.getAsJsonObject();
                config.targets.add(new Target(Rule.parse(target.getAsJsonObject("target")), Gen.state(target.get("state"))));
            }
            return config;
        }
    }

    /** A chain of spheres along a line, thick in the middle. */
    @Override
    public boolean place(FeaturePlaceContext<Config> context) {
        Random random = context.random();
        Config config = context.config();
        BlockPos origin = context.origin();
        double angle = random.nextFloat() * Math.PI;
        double reach = config.size / 8.0D;
        double dx = Math.sin(angle) * reach;
        double dz = Math.cos(angle) * reach;
        double y0 = origin.getY() + random.nextInt(3) - 2;
        double y1 = origin.getY() + random.nextInt(3) - 2;
        int placed = 0;
        Set<Long> seen = new java.util.HashSet<>();
        for (int i = 0; i < config.size; i++) {
            double t = (double) i / config.size;
            double x = origin.getX() + dx - 2.0D * dx * t;
            double y = y0 + (y1 - y0) * t;
            double z = origin.getZ() + dz - 2.0D * dz * t;
            double radius = ((MathHelper.sin((float) (Math.PI * t)) + 1.0D) * random.nextDouble() * config.size / 16.0D + 1.0D) / 2.0D;
            placed += this.sphere(context.level(), random, config, x, y, z, radius, seen);
        }
        return placed > 0;
    }

    private int sphere(World level, Random random, Config config, double x, double y, double z, double radius, Set<Long> seen) {
        int placed = 0;
        for (int bx = MathHelper.floor(x - radius); bx <= MathHelper.floor(x + radius); bx++) {
            for (int by = Math.max(1, MathHelper.floor(y - radius)); by <= MathHelper.floor(y + radius); by++) {
                for (int bz = MathHelper.floor(z - radius); bz <= MathHelper.floor(z + radius); bz++) {
                    double ex = (bx + 0.5D - x) / radius;
                    double ey = (by + 0.5D - y) / radius;
                    double ez = (bz + 0.5D - z) / radius;
                    if (ex * ex + ey * ey + ez * ez >= 1.0D) {
                        continue;
                    }
                    BlockPos pos = new BlockPos(bx, by, bz);
                    if (seen.add(pos.toLong()) && level.isBlockLoaded(pos) && this.replace(level, random, config, pos)) {
                        placed++;
                    }
                }
            }
        }
        return placed;
    }

    private boolean replace(World level, Random random, Config config, BlockPos pos) {
        IBlockState state = level.getBlockState(pos);
        for (Target target : config.targets) {
            if (target.rule.test(state, pos)) {
                if (config.discardOnAir > 0.0F && random.nextFloat() < config.discardOnAir && nextToAir(level, pos)) {
                    return false;
                }
                level.setBlockState(pos, target.state, 2 | 16);
                return true;
            }
        }
        return false;
    }

    private static boolean nextToAir(World level, BlockPos pos) {
        for (EnumFacing direction : EnumFacing.values()) {
            if (level.isBlockLoaded(pos.offset(direction)) && level.isAirBlock(pos.offset(direction))) {
                return true;
            }
        }
        return false;
    }
}
