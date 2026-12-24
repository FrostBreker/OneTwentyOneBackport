package fr.frostbreker.onetwentyone.worldgen.engine;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import com.mojang.serialization.JsonOps;
import fr.frostbreker.onetwentyone.OneTwentyOneMod;
import fr.frostbreker.onetwentyone.garden.EyeblossomBlock;
import fr.frostbreker.onetwentyone.garden.MossyCarpetBlock;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.DoublePlantBlock;
import net.minecraft.block.RotatedPillarBlock;
import net.minecraft.state.properties.DoubleBlockHalf;
import net.minecraft.util.Direction;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MutableBoundingBox;
import net.minecraft.util.registry.WorldGenRegistries;
import net.minecraft.world.ISeedReader;
import net.minecraft.world.gen.feature.BaseTreeFeatureConfig;
import net.minecraft.world.gen.feature.ConfiguredFeature;
import net.minecraft.world.gen.feature.Feature;
import net.minecraft.world.gen.treedecorator.TreeDecorator;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/** The feature types and the features of data/onetwentyone/gen, read from the mod jar when they are first used. */
public final class GenFeatures {
    private static final String ROOT = "/data/onetwentyone/gen/";
    private static final Map<String, GenFeature<?>> TYPES = new HashMap<>();
    private static final Map<String, PlacedFeature> PLACED = new ConcurrentHashMap<>();
    private static final Map<String, GenFeature.Configured> CONFIGURED = new ConcurrentHashMap<>();

    static {
        TYPES.put("ore", new OreGenFeature());
        TYPES.put("onetwentyone:fallen_tree", new FallenTreeFeature());
        TYPES.put("vegetation_patch", new VegetationPatchFeature());
    }

    private GenFeatures() {
    }

    public static PlacedFeature placed(String id) {
        PlacedFeature feature = PLACED.get(id);
        if (feature == null) {
            feature = id.startsWith("minecraft:") ? PlacedFeature.of(vanilla(id)) : PlacedFeature.parse(Gen.json(ROOT + "placed_feature/" + path(id) + ".json"));
            PLACED.put(id, feature);
        }
        return feature;
    }

    private static String path(String id) {
        return new ResourceLocation(id).getPath();
    }

    /** A feature of this version, which finds its height itself. */
    private static GenFeature.Configured vanilla(String id) {
        String name = path(id);
        ConfiguredFeature<?, ?> feature = WorldGenRegistries.CONFIGURED_FEATURE.get(new ResourceLocation(name.endsWith("_checked") ? name.substring(0, name.length() - 8) : name));
        if (feature == null) {
            throw new IllegalStateException("Unknown feature " + id);
        }
        return (level, random, pos, biome) -> feature.place(level, level.getLevel().getChunkSource().getGenerator(), random, pos);
    }

    /** A configured feature id or an inline {type, config}. */
    public static GenFeature.Configured configured(JsonElement json) {
        if (!json.isJsonPrimitive()) {
            return configure(json.getAsJsonObject());
        }
        String id = json.getAsString();
        GenFeature.Configured feature = CONFIGURED.get(id);
        if (feature == null) {
            feature = id.startsWith("minecraft:") ? vanilla(id) : configure(Gen.json(ROOT + "configured_feature/" + path(id) + ".json"));
            CONFIGURED.put(id, feature);
        }
        return feature;
    }

    private static GenFeature.Configured configure(JsonObject o) {
        String type = Gen.type(o, "type");
        JsonObject config = o.getAsJsonObject("config");
        GenFeature<?> feature = TYPES.get(type);
        if (feature != null) {
            return feature.configure(config);
        }
        switch (type) {
            case "tree":
                return tree(config);
            case "simple_block":
            case "onetwentyone:plant": {
                StateProvider provider = StateProvider.parse(config.get("to_place"));
                return (level, random, pos, biome) -> plant(level, random, pos, provider.getState(random, pos));
            }
            case "block_column":
                return column(config);
            case "random_selector":
                return selector(config);
            case "flower":
            case "random_patch": {
                int tries = config.get("tries").getAsInt();
                int xz = config.get("xz_spread").getAsInt() + 1;
                int y = config.get("y_spread").getAsInt() + 1;
                PlacedFeature inner = PlacedFeature.parse(config.get("feature"));
                return (level, random, pos, biome) -> {
                    boolean placed = false;
                    for (int i = 0; i < tries; i++) {
                        placed |= inner.place(level, random, pos.offset(random.nextInt(xz) - random.nextInt(xz),
                                random.nextInt(y) - random.nextInt(y), random.nextInt(xz) - random.nextInt(xz)), biome);
                    }
                    return placed;
                };
            }
            default:
                throw new IllegalStateException("Unknown feature type " + type);
        }
    }

    /** The trees of this version, with the decorators of the later ones. */
    private static GenFeature.Configured tree(JsonObject json) {
        BaseTreeFeatureConfig config = BaseTreeFeatureConfig.CODEC.parse(JsonOps.INSTANCE, json).getOrThrow(false, OneTwentyOneMod.LOGGER::error);
        // The place is already known, as for a sapling.
        config.setFromSapling();
        ConfiguredFeature<?, ?> feature = Feature.TREE.configured(config);
        return (level, random, pos, biome) -> feature.place(level, level.getLevel().getChunkSource().getGenerator(), random, pos);
    }

    private static GenFeature.Configured selector(JsonObject config) {
        JsonArray array = config.getAsJsonArray("features");
        List<PlacedFeature> list = new ArrayList<>();
        float[] chances = new float[array.size()];
        for (int i = 0; i < chances.length; i++) {
            JsonObject entry = array.get(i).getAsJsonObject();
            list.add(PlacedFeature.parse(entry.get("feature")));
            chances[i] = entry.get("chance").getAsFloat();
        }
        PlacedFeature fallback = PlacedFeature.parse(config.get("default"));
        return (level, random, pos, biome) -> {
            for (int i = 0; i < chances.length; i++) {
                if (random.nextFloat() < chances[i]) {
                    return list.get(i).place(level, random, pos, biome);
                }
            }
            return fallback.place(level, random, pos, biome);
        };
    }

    /** Blocks on top of each other as long as there is room: a cactus with its flower. */
    private static GenFeature.Configured column(JsonObject config) {
        JsonArray layers = config.getAsJsonArray("layers");
        IntProvider[] heights = new IntProvider[layers.size()];
        StateProvider[] states = new StateProvider[heights.length];
        for (int i = 0; i < heights.length; i++) {
            heights[i] = IntProvider.parse(layers.get(i).getAsJsonObject().get("height"));
            states[i] = StateProvider.parse(layers.get(i).getAsJsonObject().get("provider"));
        }
        BlockPredicate free = BlockPredicate.parse(config.get("allowed_placement"));
        return (level, random, pos, biome) -> {
            int[] lengths = new int[heights.length];
            int total = 0;
            for (int i = 0; i < lengths.length; i++) {
                lengths[i] = heights[i].sample(random);
                total += lengths[i];
            }
            int room = 0;
            while (room < total && free.test(level, pos.above(room))) {
                room++;
            }
            int y = 0;
            for (int i = 0; i < lengths.length; i++) {
                for (int j = 0; j < lengths[i] && y < room; j++, y++) {
                    BlockPos at = pos.above(y);
                    level.setBlock(at, states[i].getState(random, at), 2);
                }
            }
            return y > 0;
        };
    }

    /** One plant with its special rules: moss carpets climb on the walls, eyeblossoms look at the time, tall plants have two halves. */
    private static boolean plant(ISeedReader level, Random random, BlockPos pos, BlockState state) {
        Block block = state.getBlock();
        if (!state.canSurvive(level, pos)) {
            return false;
        }
        if (block instanceof MossyCarpetBlock) {
            MossyCarpetBlock.placeAt(level, pos, random, 2);
        } else if (block instanceof DoublePlantBlock) {
            if (!level.isEmptyBlock(pos.above())) {
                return false;
            }
            level.setBlock(pos, state.setValue(DoublePlantBlock.HALF, DoubleBlockHalf.LOWER), 2);
            level.setBlock(pos.above(), state.setValue(DoublePlantBlock.HALF, DoubleBlockHalf.UPPER), 2);
        } else {
            level.setBlock(pos, state, 2);
            if (block instanceof EyeblossomBlock) {
                level.getBlockTicks().scheduleTick(pos, block, 1);
            }
        }
        return true;
    }

    /** Places a feature of a biome; an error in one feature does not stop the world generation. */
    public static boolean placeSafely(String id, ISeedReader level, Random random, BlockPos pos) {
        try {
            return placed(id).place(level, random, pos, BlockPredicate.ALWAYS);
        } catch (RuntimeException e) {
            OneTwentyOneMod.LOGGER.error("Feature {} failed at {}", id, pos, e);
            return false;
        }
    }

    /** Places a configured feature right here: a tree from a sapling, a patch from bone meal. */
    public static boolean placeHere(String name, ISeedReader level, Random random, BlockPos pos) {
        return configured(new JsonPrimitive(OneTwentyOneMod.MOD_ID + ":" + name)).place(level, random, pos, BlockPredicate.ALWAYS);
    }

    /** A stump, and the trunk on the ground near it when there is room. */
    private static final class FallenTreeFeature extends GenFeature<FallenTree> {
        private static final int MAX_FALL = 6;
        private static final int MAX_GAP = 2;

        private FallenTreeFeature() {
            super(FallenTree::new);
        }

        @Override
        public boolean place(FeaturePlaceContext<FallenTree> context) {
            FallenTree tree = context.config();
            ISeedReader level = context.level();
            Random random = context.random();
            BlockPos stump = context.origin();
            level.setBlock(stump, tree.trunk.getState(random, stump), 3);
            decorate(level, random, stump, 1, Direction.UP, tree.stumpDecorators);
            Direction direction = Direction.Plane.HORIZONTAL.getRandomDirection(random);
            int length = tree.length.sample(random) - 2;
            BlockPos start = findGround(level, stump.relative(direction, 2 + random.nextInt(2)));
            if (hasRoom(level, start, direction, length)) {
                for (int i = 0; i < length; i++) {
                    BlockPos pos = start.relative(direction, i);
                    BlockState log = tree.trunk.getState(random, pos);
                    level.setBlock(pos, log.hasProperty(RotatedPillarBlock.AXIS)
                            ? log.setValue(RotatedPillarBlock.AXIS, direction.getAxis()) : log, 3);
                }
                decorate(level, random, start, length, direction, tree.logDecorators);
            }
            return true;
        }

        private static BlockPos findGround(ISeedReader level, BlockPos pos) {
            BlockPos.Mutable ground = pos.above().mutable();
            for (int i = 0; i < MAX_FALL; i++) {
                if (Gen.isTreeReplaceable(level.getBlockState(ground)) && isOverSolidGround(level, ground)) {
                    break;
                }
                ground.move(Direction.DOWN);
            }
            return ground.immutable();
        }

        private static boolean hasRoom(ISeedReader level, BlockPos start, Direction direction, int length) {
            int gap = 0;
            for (int i = 0; i < length; i++) {
                BlockPos pos = start.relative(direction, i);
                if (!Gen.isTreeReplaceable(level.getBlockState(pos))) {
                    return false;
                }
                gap = isOverSolidGround(level, pos) ? 0 : gap + 1;
                if (gap > MAX_GAP) {
                    return false;
                }
            }
            return true;
        }

        private static boolean isOverSolidGround(ISeedReader level, BlockPos pos) {
            return level.getBlockState(pos.below()).isFaceSturdy(level, pos.below(), Direction.UP);
        }

        private static void decorate(ISeedReader level, Random random, BlockPos start, int length, Direction direction, List<TreeDecorator> decorators) {
            if (decorators.isEmpty()) {
                return;
            }
            List<BlockPos> logs = new ArrayList<>();
            for (int i = 0; i < length; i++) {
                logs.add(start.relative(direction, i));
            }
            Set<BlockPos> changed = new HashSet<>();
            MutableBoundingBox box = new MutableBoundingBox(start, start);
            decorators.forEach(decorator -> decorator.place(level, random, logs, new ArrayList<>(), changed, box));
        }
    }

    private static final class FallenTree {
        private final StateProvider trunk;
        private final IntProvider length;
        private final List<TreeDecorator> stumpDecorators;
        private final List<TreeDecorator> logDecorators;

        private FallenTree(JsonObject json) {
            this.trunk = StateProvider.parse(json.get("trunk_provider"));
            this.length = IntProvider.parse(json.get("log_length"));
            this.stumpDecorators = decorators(json, "stump_decorators");
            this.logDecorators = decorators(json, "log_decorators");
        }

        private static List<TreeDecorator> decorators(JsonObject json, String key) {
            return TreeDecorator.CODEC.listOf().parse(JsonOps.INSTANCE, json.get(key)).getOrThrow(false, OneTwentyOneMod.LOGGER::error);
        }
    }
}
