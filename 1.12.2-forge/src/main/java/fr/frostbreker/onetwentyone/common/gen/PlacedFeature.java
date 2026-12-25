package fr.frostbreker.onetwentyone.common.gen;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import fr.frostbreker.frostbackport.api.BackportCapabilities;
import fr.frostbreker.onetwentyone.common.compat.C;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.gen.NoiseGeneratorPerlin;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.function.Consumer;

/** A configured feature with its placement modifiers. */
public final class PlacedFeature {
    /** The same numbers as the noise of the game, which is hidden in {@link Biome}. */
    private static final NoiseGeneratorPerlin GRASS_NOISE = new NoiseGeneratorPerlin(new Random(2345L), 1);

    /** World height of the later versions counted from the bottom, and what is above the top here. */
    private static final int WORLD_TOP = 255;

    private final GenFeature.Configured feature;
    private final List<Modifier> modifiers;

    private PlacedFeature(GenFeature.Configured feature, List<Modifier> modifiers) {
        this.feature = feature;
        this.modifiers = modifiers;
    }

    private interface Modifier {
        void forEach(World level, Random random, BlockPos pos, BlockPredicate biome, Consumer<BlockPos> next);
    }

    static PlacedFeature of(GenFeature.Configured feature) {
        return new PlacedFeature(feature, new ArrayList<>());
    }

    /** A feature id or an inline {feature, placement}. */
    public static PlacedFeature parse(JsonElement json) {
        if (json.isJsonPrimitive()) {
            return GenFeatures.placed(json.getAsString());
        }
        JsonObject o = json.getAsJsonObject();
        List<Modifier> modifiers = new ArrayList<>();
        for (JsonElement e : o.getAsJsonArray("placement")) {
            modifiers.add(modifier(e.getAsJsonObject()));
        }
        return new PlacedFeature(GenFeatures.configured(o.get("feature")), modifiers);
    }

    public boolean place(World level, Random random, BlockPos pos, BlockPredicate biome) {
        boolean[] placed = new boolean[1];
        this.run(0, level, random, pos, biome, placed);
        return placed[0];
    }

    private void run(int index, World level, Random random, BlockPos pos, BlockPredicate biome, boolean[] placed) {
        if (index == this.modifiers.size()) {
            placed[0] |= this.feature.place(level, random, pos, biome);
            return;
        }
        this.modifiers.get(index).forEach(level, random, pos, biome, p -> this.run(index + 1, level, random, p, biome, placed));
    }

    private static Modifier modifier(JsonObject o) {
        String type = Gen.type(o, "type");
        switch (type) {
            case "count": {
                IntProvider count = IntProvider.parse(o.get("count"));
                return (level, random, pos, biome, next) -> {
                    for (int i = count.sample(random); i > 0; i--) {
                        next.accept(pos);
                    }
                };
            }
            case "noise_threshold_count": {
                double limit = o.get("noise_level").getAsDouble();
                int below = o.get("below_noise").getAsInt();
                int above = o.get("above_noise").getAsInt();
                return (level, random, pos, biome, next) -> {
                    double noise = GRASS_NOISE.getValue(pos.getX() / 200.0D, pos.getZ() / 200.0D);
                    for (int i = noise < limit ? below : above; i > 0; i--) {
                        next.accept(pos);
                    }
                };
            }
            case "rarity_filter": {
                float chance = 1.0F / o.get("chance").getAsInt();
                return filter((level, random, pos, biome) -> random.nextFloat() < chance);
            }
            case "in_square":
                return (level, random, pos, biome, next) -> next.accept(pos.add(random.nextInt(16), 0, random.nextInt(16)));
            case "biome":
                return filter((level, random, pos, biome) -> biome.test(level, pos));
            case "onetwentyone:config_flag": {
                String flag = "onetwentyone:" + o.get("flag").getAsString();
                return filter((level, random, pos, biome) -> BackportCapabilities.isFeatureEnabled(flag));
            }
            case "block_predicate_filter": {
                BlockPredicate predicate = BlockPredicate.parse(o.get("predicate"));
                return filter((level, random, pos, biome) -> predicate.test(level, pos));
            }
            case "random_offset": {
                IntProvider xz = IntProvider.parse(o.get("xz_spread"));
                IntProvider y = IntProvider.parse(o.get("y_spread"));
                return (level, random, pos, biome, next) -> {
                    int dx = xz.sample(random);
                    int dy = y.sample(random);
                    BlockPos moved = pos.add(dx, dy, xz.sample(random));
                    if (level.isBlockLoaded(moved)) {
                        next.accept(moved);
                    }
                };
            }
            case "height_range":
                return heightRange(o.getAsJsonObject("height"));
            case "heightmap": {
                Heightmap map = heightmap(o.get("heightmap").getAsString());
                return (level, random, pos, biome, next) -> {
                    int y = C.getHeight(level, map, pos.getX(), pos.getZ());
                    if (y > 0) {
                        next.accept(new BlockPos(pos.getX(), y, pos.getZ()));
                    }
                };
            }
            case "surface_water_depth_filter": {
                int depth = o.get("max_water_depth").getAsInt();
                return filter((level, random, pos, biome) -> C.getHeight(level, Heightmap.WORLD_SURFACE, pos.getX(), pos.getZ())
                        - C.getHeight(level, Heightmap.OCEAN_FLOOR, pos.getX(), pos.getZ()) <= depth);
            }
            case "environment_scan": {
                EnumFacing direction = o.get("direction_of_search").getAsString().equals("up") ? EnumFacing.UP : EnumFacing.DOWN;
                int steps = o.get("max_steps").getAsInt();
                BlockPredicate target = BlockPredicate.parse(o.get("target_condition"));
                BlockPredicate allowed = o.has("allowed_search_condition") ? BlockPredicate.parse(o.get("allowed_search_condition")) : BlockPredicate.ALWAYS;
                return (level, random, pos, biome, next) -> {
                    BlockPos found = scan(level, pos, direction, steps, target, allowed);
                    if (found != null) {
                        next.accept(found);
                    }
                };
            }
            default:
                throw new IllegalStateException("Unknown placement modifier " + type);
        }
    }

    private static BlockPos scan(World level, BlockPos pos, EnumFacing direction, int steps, BlockPredicate target, BlockPredicate allowed) {
        if (!allowed.test(level, pos)) {
            return null;
        }
        BlockPos cursor = pos;
        for (int i = 0; i < steps; i++) {
            if (target.test(level, cursor)) {
                return cursor;
            }
            cursor = cursor.offset(direction);
            if (cursor.getY() < 0 || cursor.getY() > WORLD_TOP) {
                return null;
            }
            if (!allowed.test(level, cursor)) {
                break;
            }
        }
        return target.test(level, cursor) ? cursor : null;
    }

    private interface Filter {
        boolean test(World level, Random random, BlockPos pos, BlockPredicate biome);
    }

    private static Modifier filter(Filter filter) {
        return (level, random, pos, biome, next) -> {
            if (filter.test(level, random, pos, biome)) {
                next.accept(pos);
            }
        };
    }

    private static Heightmap heightmap(String name) {
        switch (name) {
            case "OCEAN_FLOOR":
                return Heightmap.OCEAN_FLOOR;
            case "MOTION_BLOCKING_NO_LEAVES":
                return Heightmap.MOTION_BLOCKING_NO_LEAVES;
            case "MOTION_BLOCKING":
                return Heightmap.MOTION_BLOCKING;
            default:
                return Heightmap.WORLD_SURFACE_WG;
        }
    }

    /** Heights below 0 do not exist here: a range that lies completely under 0 moves up by 64. */
    private static Modifier heightRange(JsonObject height) {
        int min = anchor(height.getAsJsonObject("min_inclusive"));
        int max = anchor(height.getAsJsonObject("max_inclusive"));
        int shift = max <= 0 ? 64 : 0;
        int low = min + shift;
        int high = max + shift;
        boolean trapezoid = Gen.type(height, "type").equals("trapezoid");
        return (level, random, pos, biome, next) -> {
            int y;
            if (trapezoid) {
                int range = high - low;
                int half = range / 2;
                y = low + IntProvider.between(random, 0, range - half) + IntProvider.between(random, 0, half);
            } else {
                y = IntProvider.between(random, low, high);
            }
            if (y >= 0 && y <= WORLD_TOP) {
                next.accept(new BlockPos(pos.getX(), y, pos.getZ()));
            }
        };
    }

    private static int anchor(JsonObject o) {
        if (o.has("absolute")) {
            return o.get("absolute").getAsInt();
        }
        return o.has("above_bottom") ? o.get("above_bottom").getAsInt() : WORLD_TOP - o.get("below_top").getAsInt();
    }
}
