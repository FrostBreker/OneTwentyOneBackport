package fr.frostbreker.onetwentyone.worldgen;

import com.google.common.collect.ImmutableMap;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import fr.frostbreker.onetwentyone.common.compat.J8;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.common.registry.ForgeRegistries;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * The files of the mod name biomes as the later versions do. Here one of their biomes is often several, because hills are
 * biomes of their own, and some exist only with another backport.
 */
public final class BiomeNames {
    private static final String[] MODS = {"cavesandcliffs", "wildupdate", "onetwenty", "netherite"};
    private static final Map<String, List<String>> BIOMES = ImmutableMap.<String, List<String>>builder()
            .put("sunflower_plains", J8.listOf("mutated_plains"))
            .put("snowy_plains", J8.listOf("ice_flats", "ice_mountains"))
            .put("ice_spikes", J8.listOf("mutated_ice_flats"))
            .put("desert", J8.listOf("desert", "desert_hills", "mutated_desert"))
            .put("swamp", J8.listOf("swampland", "mutated_swampland"))
            .put("forest", J8.listOf("forest", "forest_hills"))
            .put("flower_forest", J8.listOf("mutated_forest"))
            .put("birch_forest", J8.listOf("birch_forest", "birch_forest_hills"))
            .put("dark_forest", J8.listOf("roofed_forest", "mutated_roofed_forest"))
            .put("old_growth_birch_forest", J8.listOf("mutated_birch_forest", "mutated_birch_forest_hills"))
            .put("old_growth_pine_taiga", J8.listOf("redwood_taiga", "redwood_taiga_hills"))
            .put("old_growth_spruce_taiga", J8.listOf("mutated_redwood_taiga", "mutated_redwood_taiga_hills"))
            .put("taiga", J8.listOf("taiga", "taiga_hills", "mutated_taiga"))
            .put("snowy_taiga", J8.listOf("taiga_cold", "taiga_cold_hills", "mutated_taiga_cold"))
            .put("savanna", J8.listOf("savanna"))
            .put("savanna_plateau", J8.listOf("savanna_rock"))
            .put("windswept_hills", J8.listOf("extreme_hills", "smaller_extreme_hills"))
            .put("windswept_gravelly_hills", J8.listOf("mutated_extreme_hills", "mutated_extreme_hills_with_trees"))
            .put("windswept_forest", J8.listOf("extreme_hills_with_trees"))
            .put("windswept_savanna", J8.listOf("mutated_savanna", "mutated_savanna_rock"))
            .put("jungle", J8.listOf("jungle", "jungle_hills", "mutated_jungle"))
            .put("sparse_jungle", J8.listOf("jungle_edge", "mutated_jungle_edge"))
            .put("badlands", J8.listOf("mesa", "mesa_clear_rock", "mutated_mesa_clear_rock"))
            .put("eroded_badlands", J8.listOf("mutated_mesa"))
            .put("wooded_badlands", J8.listOf("mesa_rock", "mutated_mesa_rock"))
            .put("beach", J8.listOf("beaches"))
            .put("snowy_beach", J8.listOf("cold_beach"))
            .put("stony_shore", J8.listOf("stone_beach"))
            .put("mushroom_fields", J8.listOf("mushroom_island", "mushroom_island_shore"))
            .put("nether_wastes", J8.listOf("hell"))
            .put("the_end", J8.listOf("sky")).build();
    private static final Map<String, List<String>> GROUPS = ImmutableMap.<String, List<String>>builder()
            .put("#minecraft:is_badlands", J8.listOf("badlands", "eroded_badlands", "wooded_badlands"))
            .put("#minecraft:is_savanna", J8.listOf("savanna", "savanna_plateau", "windswept_savanna"))
            .put("#minecraft:is_jungle", J8.listOf("jungle", "sparse_jungle", "bamboo_jungle"))
            .put("#minecraft:is_nether", J8.listOf("nether_wastes", "soul_sand_valley", "crimson_forest", "warped_forest", "basalt_deltas"))
            .put("#minecraft:is_end", J8.listOf("the_end")).build();

    private BiomeNames() {
    }

    /** The biomes of this game behind a name, a group or a list of them. Unknown ones are left out. */
    public static Set<ResourceLocation> resolve(JsonElement json) {
        Set<ResourceLocation> found = new HashSet<>();
        collect(json, found);
        return found;
    }

    /** The later names of the biomes of a group such as "#minecraft:is_savanna". */
    public static List<String> group(String name) {
        List<String> group = GROUPS.get(name);
        if (group == null) {
            throw new IllegalStateException("Unknown group of biomes " + name);
        }
        return group;
    }

    private static void collect(JsonElement json, Set<ResourceLocation> found) {
        if (json instanceof JsonArray) {
            json.getAsJsonArray().forEach(value -> collect(value, found));
            return;
        }
        String name = json.isJsonObject() ? json.getAsJsonObject().get("id").getAsString() : json.getAsString();
        if (name.startsWith("#")) {
            group(name).forEach(biome -> add(new ResourceLocation(biome), found));
        } else {
            add(new ResourceLocation(name), found);
        }
    }

    private static void add(ResourceLocation name, Set<ResourceLocation> found) {
        for (String here : BIOMES.getOrDefault(name.getPath(), J8.listOf(name.getPath()))) {
            ResourceLocation id = new ResourceLocation(name.getNamespace(), here);
            if (ForgeRegistries.BIOMES.containsKey(id)) {
                found.add(id);
            }
        }
        for (String mod : MODS) {
            ResourceLocation id = new ResourceLocation(mod, name.getPath());
            if (ForgeRegistries.BIOMES.containsKey(id)) {
                found.add(id);
            }
        }
    }
}
