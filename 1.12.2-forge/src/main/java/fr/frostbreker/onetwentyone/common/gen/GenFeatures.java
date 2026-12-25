package fr.frostbreker.onetwentyone.common.gen;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import fr.frostbreker.onetwentyone.OneTwentyOneMod;
import fr.frostbreker.onetwentyone.common.compat.C;
import fr.frostbreker.onetwentyone.common.worldgen.FallenTreeFeature;
import fr.frostbreker.onetwentyone.common.worldgen.TemplateFeature;
import fr.frostbreker.onetwentyone.garden.EyeblossomBlock;
import fr.frostbreker.onetwentyone.garden.MossyCarpetBlock;
import net.minecraft.block.Block;
import net.minecraft.block.BlockDoublePlant;
import net.minecraft.block.state.IBlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.concurrent.ConcurrentHashMap;

/** The feature types and the features of data/onetwentyone/worldgen, read from the mod jar when they are first used. */
public final class GenFeatures {
    private static final String ROOT = "/data/onetwentyone/gen/";
    private static final Map<String, GenFeature<?>> TYPES = new HashMap<>();
    private static final Map<String, PlacedFeature> PLACED = new ConcurrentHashMap<>();
    private static final Map<String, GenFeature.Configured> CONFIGURED = new ConcurrentHashMap<>();

    static {
        TYPES.put("ore", new OreGenFeature());
        TYPES.put("tree", new TreeFeature());
        TYPES.put("vegetation_patch", new VegetationPatchFeature());
        TYPES.put("onetwentyone:fallen_tree", new FallenTreeFeature());
        TYPES.put("onetwentyone:template", new TemplateFeature());
    }

    private GenFeatures() {
    }

    public static PlacedFeature placed(String id) {
        PlacedFeature feature = PLACED.get(id);
        if (feature == null) {
            feature = PlacedFeature.parse(Gen.json(ROOT + "placed_feature/" + path(id) + ".json"));
            PLACED.put(id, feature);
        }
        return feature;
    }

    private static String path(String id) {
        if (!id.startsWith("onetwentyone:")) {
            throw new IllegalStateException("Not a feature of the mod: " + id);
        }
        return id.substring(id.indexOf(':') + 1);
    }

    /** A configured feature id or an inline {type, config}. */
    public static GenFeature.Configured configured(JsonElement json) {
        if (!json.isJsonPrimitive()) {
            return configure(json.getAsJsonObject());
        }
        String id = json.getAsString();
        if (id.startsWith("minecraft:")) {
            return VanillaFeatures.configured(id);
        }
        GenFeature.Configured feature = CONFIGURED.get(id);
        if (feature == null) {
            feature = configure(Gen.json(ROOT + "configured_feature/" + path(id) + ".json"));
            CONFIGURED.put(id, feature);
        }
        return feature;
    }

    /** A feature of the later versions, or null when it is a vanilla one that this version places itself. */
    private static PlacedFeature optional(JsonElement json) {
        if (json.isJsonPrimitive() && !json.getAsString().startsWith("onetwentyone:")) {
            return VanillaFeatures.placed(json.getAsString());
        }
        return PlacedFeature.parse(json);
    }

    private static GenFeature.Configured configure(JsonObject o) {
        String type = Gen.type(o, "type");
        JsonObject config = o.getAsJsonObject("config");
        GenFeature<?> feature = TYPES.get(type);
        if (feature != null) {
            return feature.configure(config);
        }
        switch (type) {
            case "simple_block": {
                StateProvider provider = StateProvider.parse(config.get("to_place"));
                return (level, random, pos, biome) -> simpleBlock(level, pos, provider.getState(random, pos));
            }
            case "onetwentyone:sequence": {
                List<PlacedFeature> list = list(config.getAsJsonArray("features"));
                return (level, random, pos, biome) -> {
                    for (PlacedFeature f : list) {
                        if (!f.place(level, random, pos, biome)) {
                            return false;
                        }
                    }
                    return true;
                };
            }
            case "simple_random_selector": {
                List<PlacedFeature> list = list(config.getAsJsonArray("features"));
                return (level, random, pos, biome) -> list.get(random.nextInt(list.size())).place(level, random, pos, biome);
            }
            case "random_selector": {
                JsonArray array = config.getAsJsonArray("features");
                List<PlacedFeature> list = new ArrayList<>();
                float[] chances = new float[array.size()];
                for (int i = 0; i < chances.length; i++) {
                    JsonObject entry = array.get(i).getAsJsonObject();
                    list.add(optional(entry.get("feature")));
                    chances[i] = entry.get("chance").getAsFloat();
                }
                PlacedFeature fallback = optional(config.get("default"));
                return (level, random, pos, biome) -> {
                    for (int i = 0; i < chances.length; i++) {
                        if (random.nextFloat() < chances[i]) {
                            return list.get(i).place(level, random, pos, biome);
                        }
                    }
                    return fallback.place(level, random, pos, biome);
                };
            }
            case "onetwentyone:plant": {
                StateProvider provider = StateProvider.parse(config.get("to_place"));
                return (level, random, pos, biome) -> plant(level, random, pos, provider.getState(random, pos));
            }
            case "block_column":
                return column(config);
            case "flower":
            case "random_patch": {
                int tries = config.get("tries").getAsInt();
                int xz = config.get("xz_spread").getAsInt() + 1;
                int y = config.get("y_spread").getAsInt() + 1;
                PlacedFeature inner = PlacedFeature.parse(config.get("feature"));
                return (level, random, pos, biome) -> {
                    boolean placed = false;
                    for (int i = 0; i < tries; i++) {
                        placed |= inner.place(level, random, pos.add(random.nextInt(xz) - random.nextInt(xz),
                                random.nextInt(y) - random.nextInt(y), random.nextInt(xz) - random.nextInt(xz)), biome);
                    }
                    return placed;
                };
            }
            default:
                throw new IllegalStateException("Unknown feature type " + type);
        }
    }

    /** Layers of blocks on top of each other, as far as there is room. */
    private static GenFeature.Configured column(JsonObject config) {
        BlockPredicate allowed = BlockPredicate.parse(config.get("allowed_placement"));
        List<IntProvider> heights = new ArrayList<>();
        List<StateProvider> states = new ArrayList<>();
        for (JsonElement element : config.getAsJsonArray("layers")) {
            heights.add(IntProvider.parse(element.getAsJsonObject().get("height")));
            states.add(StateProvider.parse(element.getAsJsonObject().get("provider")));
        }
        return (level, random, pos, biome) -> {
            BlockPos next = pos;
            for (int layer = 0; layer < states.size(); layer++) {
                for (int i = heights.get(layer).sample(random); i > 0; i--) {
                    if (!allowed.test(level, next)) {
                        return true;
                    }
                    level.setBlockState(next, states.get(layer).getState(random, next), 2 | 16);
                    next = next.up();
                }
            }
            return true;
        };
    }

    private static boolean plant(World level, Random random, BlockPos pos, IBlockState state) {
        Block block = state.getBlock();
        if (!C.canSurvive(state, level, pos)) {
            return false;
        }
        if (block instanceof MossyCarpetBlock) {
            MossyCarpetBlock.placeAt(level, pos, random, 2 | 16);
        } else if (block instanceof BlockDoublePlant tall) {
            if (!level.isAirBlock(pos.up())) {
                return false;
            }
            tall.placeAt(level, pos, state.getValue(BlockDoublePlant.VARIANT), 2 | 16);
        } else {
            level.setBlockState(pos, state, 2 | 16);
            if (block instanceof EyeblossomBlock) {
                level.scheduleUpdate(pos, block, 1);
            }
        }
        return true;
    }

    private static List<PlacedFeature> list(JsonArray array) {
        List<PlacedFeature> list = new ArrayList<>();
        for (JsonElement e : array) {
            list.add(PlacedFeature.parse(e));
        }
        return list;
    }

    private static boolean simpleBlock(World level, BlockPos pos, IBlockState state) {
        if (!C.canSurvive(state, level, pos)) {
            return false;
        }
        level.setBlockState(pos, state, 2 | 16);
        return true;
    }

    /** Places a feature of a biome file; an error in one feature does not stop the world generation. */
    public static void placeSafely(String id, World level, Random random, BlockPos pos, BlockPredicate biome) {
        try {
            placed(id).place(level, random, pos, biome);
        } catch (RuntimeException e) {
            OneTwentyOneMod.LOGGER.error("Feature {} failed at {}", id, pos, e);
        }
    }

    /** Places a feature of the mod right here. */
    public static boolean placeHere(String name, World level, Random random, BlockPos pos) {
        return growTree("onetwentyone:" + name, level, random, pos);
    }

    /** A tree grown from a sapling. */
    public static boolean growTree(String id, World level, Random random, BlockPos pos) {
        return configured(new com.google.gson.JsonPrimitive(id)).place(level, random, pos, (l, p) -> true);
    }
}
