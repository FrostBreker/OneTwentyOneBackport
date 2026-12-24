package fr.frostbreker.onetwentyone.worldgen.engine;

import com.google.common.collect.ImmutableMap;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.nbt.ListNBT;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.common.util.Constants;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.Map;

/** Blocks that came after this version: another backport has them, else the closest block stands in. */
public final class NewerBlocks {
    private static final String[] MODS = {"cavesandcliffs", "wildupdate", "onetwenty"};
    private static final Map<String, String> CLOSEST = ImmutableMap.<String, String>builder()
            .put("copper_block", "onetwentyone:waxed_chiseled_copper")
            .put("oxidized_copper", "onetwentyone:waxed_oxidized_chiseled_copper")
            .put("cut_copper", "onetwentyone:waxed_chiseled_copper")
            .put("oxidized_cut_copper", "onetwentyone:waxed_oxidized_chiseled_copper")
            .put("cut_copper_stairs", "onetwentyone:tuff_brick_stairs")
            .put("oxidized_cut_copper_stairs", "onetwentyone:tuff_brick_stairs")
            .put("cut_copper_slab", "onetwentyone:tuff_brick_slab")
            .put("oxidized_cut_copper_slab", "onetwentyone:tuff_brick_slab")
            .put("tuff", "minecraft:andesite")
            .put("cobbled_deepslate", "minecraft:cobblestone")
            .put("deepslate_diamond_ore", "minecraft:diamond_ore")
            .put("powder_snow", "minecraft:snow_block")
            .put("moss_block", "minecraft:green_wool")
            .put("moss_carpet", "minecraft:green_carpet")
            .put("mud", "minecraft:dirt")
            .put("mangrove_log", "minecraft:oak_log")
            .put("mangrove_wood", "minecraft:oak_wood")
            .put("mangrove_roots", "minecraft:oak_wood")
            .put("muddy_mangrove_roots", "minecraft:podzol")
            .put("mangrove_leaves", "minecraft:oak_leaves").build();

    private NewerBlocks() {
    }

    /** The name under which a block is in this game. Air if nothing comes close: candles, dripstone. */
    public static String nameOf(String name) {
        ResourceLocation id = new ResourceLocation(name);
        if (ForgeRegistries.BLOCKS.containsKey(id)) {
            return name;
        }
        for (String mod : MODS) {
            ResourceLocation other = new ResourceLocation(mod, id.getPath());
            if (ForgeRegistries.BLOCKS.containsKey(other)) {
                return other.toString();
            }
        }
        String path = id.getPath().startsWith("waxed_") ? id.getPath().substring(6) : id.getPath();
        return CLOSEST.getOrDefault(path, "minecraft:air");
    }

    static BlockState stateOf(String name) {
        Block block = ForgeRegistries.BLOCKS.getValue(new ResourceLocation(nameOf(name)));
        return (block == null ? Blocks.AIR : block).defaultBlockState();
    }

    /** Names the blocks of a saved structure as they are called here. */
    public static void translate(CompoundNBT structure) {
        translate(structure.getList("palette", Constants.NBT.TAG_COMPOUND));
        ListNBT blocks = structure.getList("blocks", Constants.NBT.TAG_COMPOUND);
        for (int i = 0; i < blocks.size(); i++) {
            CompoundNBT data = blocks.getCompound(i).getCompound("nbt");
            if (data.contains("final_state", Constants.NBT.TAG_STRING)) {
                String state = data.getString("final_state");
                int end = state.indexOf('[');
                String name = end < 0 ? state : state.substring(0, end);
                String known = nameOf(name);
                // Another block may not have the same properties.
                data.putString("final_state", known.equals(name) ? state : known.substring(known.indexOf(':')).equals(name.substring(name.indexOf(':'))) && end >= 0
                        ? known + state.substring(end) : known);
            }
        }
    }

    private static void translate(ListNBT palette) {
        for (int i = 0; i < palette.size(); i++) {
            CompoundNBT state = palette.getCompound(i);
            state.putString("Name", nameOf(state.getString("Name")));
        }
    }
}
