package fr.frostbreker.onetwentyone.worldgen.engine;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.state.Property;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ITag;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.registries.ForgeRegistries;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**
 * Reads the world generation files of the later versions (data/twentysix/worldgen), which this version cannot load itself:
 * block states and JSON resources of the mod jar, and block tags.
 */
public final class Gen {
    private Gen() {
    }

    public static JsonObject json(String path) {
        try (InputStream in = Gen.class.getResourceAsStream(path)) {
            if (in == null) {
                throw new IllegalStateException("Missing resource " + path);
            }
            return new JsonParser().parse(new InputStreamReader(in, StandardCharsets.UTF_8)).getAsJsonObject();
        } catch (IOException e) {
            throw new IllegalStateException("Cannot read " + path, e);
        }
    }

    public static Block block(String name) {
        Block block = ForgeRegistries.BLOCKS.getValue(new ResourceLocation(name));
        if (block == null || block == Blocks.AIR && !name.equals("minecraft:air")) {
            block = NewerBlocks.stateOf(name).getBlock();
        }
        return block == null ? Blocks.AIR : block;
    }

    /** {"Name": ..., "Properties": {...}}; unknown properties are left out. */
    public static BlockState state(JsonElement json) {
        JsonObject object = json.getAsJsonObject();
        BlockState state = block(object.get("Name").getAsString()).defaultBlockState();
        if (object.has("Properties")) {
            for (Map.Entry<String, JsonElement> entry : object.getAsJsonObject("Properties").entrySet()) {
                Property<?> property = state.getBlock().getStateDefinition().getProperty(entry.getKey());
                if (property != null) {
                    state = with(state, property, entry.getValue().getAsString());
                }
            }
        }
        return state;
    }

    private static <T extends Comparable<T>> BlockState with(BlockState state, Property<T> property, String value) {
        return property.getValue(value).map(v -> state.setValue(property, v)).orElse(state);
    }

    /** The blocks of a tag, from the data packs. */
    public static Set<Block> tag(String name) {
        ITag<Block> tag = BlockTags.getAllTags().getTag(new ResourceLocation(name));
        return tag == null ? new HashSet<>() : new HashSet<>(tag.getValues());
    }

    public static int getInt(JsonObject o, String key, int fallback) {
        return o.has(key) ? o.get(key).getAsInt() : fallback;
    }

    public static float getFloat(JsonObject o, String key, float fallback) {
        return o.has(key) ? o.get(key).getAsFloat() : fallback;
    }

    /** The type of a JSON object without the minecraft namespace. */
    public static String type(JsonObject o, String key) {
        String type = o.get(key).getAsString();
        return type.startsWith("minecraft:") ? type.substring(10) : type;
    }

    /** What a tree may grow through: air, leaves, plants and water. */
    public static boolean isTreeReplaceable(BlockState state) {
        return state.isAir() || state.is(net.minecraft.tags.BlockTags.LEAVES) || state.getMaterial() == net.minecraft.block.material.Material.REPLACEABLE_PLANT
                || state.is(net.minecraft.block.Blocks.WATER);
    }
}
