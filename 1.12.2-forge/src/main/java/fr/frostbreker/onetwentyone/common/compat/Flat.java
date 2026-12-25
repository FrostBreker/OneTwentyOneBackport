package fr.frostbreker.onetwentyone.common.compat;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import fr.frostbreker.onetwentyone.common.gen.Gen;
import net.minecraft.block.Block;
import net.minecraft.block.BlockLeaves;
import net.minecraft.block.properties.IProperty;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.common.registry.ForgeRegistries;

import javax.annotation.Nullable;
import java.util.HashMap;
import java.util.Map;

/** Blocks and items by their 1.13+ name (the data files of the mod use them). */
public final class Flat {
    private static final JsonObject TABLE = Gen.json("/data/onetwentyone/flattening.json");
    private static final JsonObject BLOCKS = TABLE.getAsJsonObject("blocks");
    private static final JsonObject ITEMS = TABLE.getAsJsonObject("items");
    /** Later blocks with a near equivalent: the name of a block that the table knows. */
    private static final Map<String, String> REPLACEMENTS = new HashMap<>();

    static {
        String[] pairs = {"barrel", "chest", "campfire", "cobblestone_slab", "lantern", "torch", "seagrass", "water", "sweet_berry_bush", "fern",
                "lily_of_the_valley", "oxeye_daisy", "cornflower", "blue_orchid", "stripped_spruce_log", "spruce_log", "deepslate", "stone",
                "tuff", "andesite", "calcite", "diorite", "copper_ore", "iron_ore", "cave_air", "air", "jigsaw", "air", "blue_ice", "packed_ice",
                "bamboo", "air", "copper_block", "onetwentyone:waxed_chiseled_copper",
                "oxidized_copper", "onetwentyone:waxed_oxidized_chiseled_copper", "cut_copper", "onetwentyone:waxed_chiseled_copper", "oxidized_cut_copper",
                "onetwentyone:waxed_oxidized_chiseled_copper", "cut_copper_stairs", "onetwentyone:tuff_brick_stairs", "oxidized_cut_copper_stairs",
                "onetwentyone:tuff_brick_stairs", "cut_copper_slab", "onetwentyone:tuff_brick_slab", "oxidized_cut_copper_slab", "onetwentyone:tuff_brick_slab",
                "cobbled_deepslate", "cobblestone", "powder_snow", "snow_block", "moss_block", "green_wool", "moss_carpet", "green_carpet", "mud", "dirt",
                "mangrove_log", "oak_log", "mangrove_wood", "oak_wood", "mangrove_roots", "oak_wood", "muddy_mangrove_roots", "podzol", "mangrove_leaves",
                "oak_leaves", "tall_seagrass", "water", "kelp", "water", "kelp_plant", "water", "mossy_cobblestone_slab", "cobblestone_slab"};
        for (int i = 0; i < pairs.length; i += 2) {
            REPLACEMENTS.put("minecraft:" + pairs[i], pairs[i + 1].indexOf(':') < 0 ? "minecraft:" + pairs[i + 1] : pairs[i + 1]);
        }
    }

    private Flat() {
    }

    /** The block, or null without an equivalent in 1.12.2. */
    public static @Nullable Block block(String name) {
        IBlockState state = state(name, new HashMap<>());
        return state == null ? null : state.getBlock();
    }

    public static @Nullable IBlockState state(String name, Map<String, String> properties) {
        ResourceLocation id = new ResourceLocation(name);
        if (!id.getNamespace().equals("minecraft")) {
            Block block = ForgeRegistries.BLOCKS.containsKey(id) ? ForgeRegistries.BLOCKS.getValue(id) : null;
            if (block == null) {
                String replacement = REPLACEMENTS.get("minecraft:" + id.getPath());
                return replacement == null || id.getNamespace().equals("onetwentyone") ? null : state(replacement, properties);
            }
            return with(block.getDefaultState(), properties);
        }
        JsonElement entries = BLOCKS.get(name);
        if (entries == null) {
            Block other = sibling(id.getPath());
            if (other != null) {
                return with(other.getDefaultState(), properties);
            }
            String replacement = REPLACEMENTS.get(name.replace(":waxed_", ":"));
            return replacement == null ? null : state(replacement, properties);
        }
        JsonArray best = null;
        int bestScore = -1;
        for (JsonElement element : entries.getAsJsonArray()) {
            JsonArray entry = element.getAsJsonArray();
            int score = 0;
            for (Map.Entry<String, JsonElement> property : entry.get(0).getAsJsonObject().entrySet()) {
                if (property.getValue().getAsString().equals(properties.get(property.getKey()))) {
                    score++;
                }
            }
            if (score > bestScore) {
                bestScore = score;
                best = entry;
            }
        }
        Block block = Block.getBlockFromName(best.get(1).getAsString());
        return block == null || block == Blocks.AIR && !name.equals("minecraft:air") && !name.endsWith("_air")
                ? null : with(block.getStateFromMeta(best.get(2).getAsInt()), properties);
    }

    /** The other backports have most of the blocks that came later. */
    private static @Nullable Block sibling(String path) {
        for (String mod : new String[]{"cavesandcliffs", "wildupdate", "netherite", "onetwenty"}) {
            ResourceLocation id = new ResourceLocation(mod, path);
            if (ForgeRegistries.BLOCKS.containsKey(id)) {
                return ForgeRegistries.BLOCKS.getValue(id);
            }
        }
        return null;
    }

    private static IBlockState with(IBlockState state, Map<String, String> properties) {
        for (Map.Entry<String, String> entry : properties.entrySet()) {
            IProperty<?> property = state.getBlock().getBlockState().getProperty(entry.getKey());
            if (property != null) {
                state = with(state, property, entry.getValue());
            }
        }
        if ("true".equals(properties.get("persistent")) && state.getPropertyKeys().contains(BlockLeaves.DECAYABLE)) {
            state = state.withProperty(BlockLeaves.DECAYABLE, false);
        }
        return state;
    }

    private static <T extends Comparable<T>> IBlockState with(IBlockState state, IProperty<T> property, String value) {
        com.google.common.base.Optional<T> parsed = property.parseValue(value);
        return parsed.isPresent() ? state.withProperty(property, parsed.get()) : state;
    }

    /** Many items of the later versions come from another backport here. */
    @Nullable
    private static Item sibling(ResourceLocation id) {
        for (String mod : new String[]{"cavesandcliffs", "wildupdate", "netherite", "onetwenty"}) {
            ResourceLocation other = new ResourceLocation(mod, id.getPath());
            if (id.getNamespace().equals("minecraft") && ForgeRegistries.ITEMS.containsKey(other)) {
                return ForgeRegistries.ITEMS.getValue(other);
            }
        }
        return null;
    }

    /** One item of that name, or the empty stack without an equivalent in 1.12.2. */
    public static ItemStack item(String name) {
        JsonElement old = ITEMS.get(name);
        ResourceLocation id = new ResourceLocation(old == null ? name : old.getAsJsonArray().get(0).getAsString());
        Item item = ForgeRegistries.ITEMS.containsKey(id) ? ForgeRegistries.ITEMS.getValue(id) : sibling(id);
        return item == null ? ItemStack.EMPTY : new ItemStack(item, 1, old == null ? 0 : old.getAsJsonArray().get(1).getAsInt());
    }
}
