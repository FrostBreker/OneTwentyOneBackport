package fr.frostbreker.onetwentyone.common.gen;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import fr.frostbreker.onetwentyone.OneTwentyOneMod;
import fr.frostbreker.onetwentyone.common.compat.C;
import fr.frostbreker.onetwentyone.common.compat.Flat;
import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.common.registry.ForgeRegistries;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Reads the world generation files of the later versions (data/onetwentyone/worldgen), which this version cannot load itself:
 * block states, block tags and JSON resources of the mod jar.
 */
public final class Gen {
    private static final Map<String, Set<Block>> TAGS = new ConcurrentHashMap<>();
    private static JsonObject tagFile;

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

    public static JsonArray array(String path) {
        try (InputStream in = Gen.class.getResourceAsStream(path)) {
            if (in == null) {
                throw new IllegalStateException("Missing resource " + path);
            }
            return new JsonParser().parse(new InputStreamReader(in, StandardCharsets.UTF_8)).getAsJsonArray();
        } catch (IOException e) {
            throw new IllegalStateException("Cannot read " + path, e);
        }
    }

    /** The files use the names of the later versions. Air stands for a block that nothing here can replace. */
    public static Block block(String name) {
        Block block = Flat.block(name);
        return block == null ? Blocks.AIR : block;
    }

    /** {"Name": ..., "Properties": {...}}; unknown properties are left out. */
    public static IBlockState state(JsonElement json) {
        JsonObject object = json.getAsJsonObject();
        Map<String, String> properties = new HashMap<>();
        if (object.has("Properties")) {
            object.getAsJsonObject("Properties").entrySet().forEach(entry -> properties.put(entry.getKey(), entry.getValue().getAsString()));
        }
        IBlockState state = Flat.state(object.get("Name").getAsString(), properties);
        return state == null ? Blocks.AIR.getDefaultState() : state;
    }

    /** The blocks of a tag of the later versions, resolved by tools/downport.py (data/onetwentyone/gen_tags.json). */
    public static Set<Block> tag(String name) {
        return TAGS.computeIfAbsent(name, key -> {
            synchronized (Gen.class) {
                if (tagFile == null) {
                    tagFile = json("/data/onetwentyone/gen_tags.json");
                }
            }
            if (!tagFile.has(key)) {
                OneTwentyOneMod.LOGGER.error("Unknown block tag {}", key);
                return new HashSet<>();
            }
            Set<Block> blocks = new HashSet<>();
            for (JsonElement element : tagFile.getAsJsonArray(key)) {
                String id = element.getAsString();
                Block block = id.startsWith("minecraft:") ? Flat.block(id) : ForgeRegistries.BLOCKS.getValue(new ResourceLocation(id));
                if (block != null && (block != Blocks.AIR || id.equals("minecraft:air"))) {
                    blocks.add(block);
                }
            }
            return blocks;
        });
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
    public static boolean isTreeReplaceable(IBlockState state) {
        return C.isAir(state) || state.getMaterial() == net.minecraft.block.material.Material.LEAVES || state.getMaterial() == net.minecraft.block.material.Material.VINE
                || state.getMaterial() == net.minecraft.block.material.Material.PLANTS
                || C.is(state, net.minecraft.init.Blocks.WATER);
    }
}
