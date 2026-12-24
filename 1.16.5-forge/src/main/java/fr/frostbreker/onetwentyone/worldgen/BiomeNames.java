package fr.frostbreker.onetwentyone.worldgen;

import com.google.common.collect.ImmutableMap;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import fr.frostbreker.onetwentyone.util.J8;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * The files of the mod name biomes and features as the later versions do. Here one of their biomes is often several,
 * because hills are biomes of their own, and some exist only with another backport.
 */
public final class BiomeNames {
    private static final String[] MODS = {"cavesandcliffs", "wildupdate", "onetwenty"};
    private static final Map<String, List<String>> BIOMES = ImmutableMap.<String, List<String>>builder()
            .put("snowy_plains", J8.listOf("snowy_tundra", "snowy_mountains"))
            .put("desert", J8.listOf("desert", "desert_hills", "desert_lakes"))
            .put("swamp", J8.listOf("swamp", "swamp_hills"))
            .put("forest", J8.listOf("forest", "wooded_hills"))
            .put("birch_forest", J8.listOf("birch_forest", "birch_forest_hills"))
            .put("dark_forest", J8.listOf("dark_forest", "dark_forest_hills"))
            .put("old_growth_birch_forest", J8.listOf("tall_birch_forest", "tall_birch_hills"))
            .put("old_growth_pine_taiga", J8.listOf("giant_tree_taiga", "giant_tree_taiga_hills"))
            .put("old_growth_spruce_taiga", J8.listOf("giant_spruce_taiga", "giant_spruce_taiga_hills"))
            .put("taiga", J8.listOf("taiga", "taiga_hills", "taiga_mountains"))
            .put("snowy_taiga", J8.listOf("snowy_taiga", "snowy_taiga_hills", "snowy_taiga_mountains"))
            .put("windswept_hills", J8.listOf("mountains", "mountain_edge"))
            .put("windswept_gravelly_hills", J8.listOf("gravelly_mountains", "modified_gravelly_mountains"))
            .put("windswept_forest", J8.listOf("wooded_mountains"))
            .put("windswept_savanna", J8.listOf("shattered_savanna", "shattered_savanna_plateau"))
            .put("jungle", J8.listOf("jungle", "jungle_hills", "modified_jungle"))
            .put("sparse_jungle", J8.listOf("jungle_edge", "modified_jungle_edge"))
            .put("bamboo_jungle", J8.listOf("bamboo_jungle", "bamboo_jungle_hills"))
            .put("badlands", J8.listOf("badlands", "badlands_plateau", "modified_badlands_plateau"))
            .put("wooded_badlands", J8.listOf("wooded_badlands_plateau", "modified_wooded_badlands_plateau"))
            .put("stony_shore", J8.listOf("stone_shore"))
            .put("warm_ocean", J8.listOf("warm_ocean", "deep_warm_ocean"))
            .put("mushroom_fields", J8.listOf("mushroom_fields", "mushroom_field_shore")).build();
    private static final Map<String, List<String>> GROUPS = ImmutableMap.<String, List<String>>builder()
            .put("#minecraft:is_badlands", J8.listOf("badlands", "eroded_badlands", "wooded_badlands"))
            .put("#minecraft:is_savanna", J8.listOf("savanna", "savanna_plateau", "windswept_savanna"))
            .put("#minecraft:is_jungle", J8.listOf("jungle", "sparse_jungle", "bamboo_jungle"))
            .put("#minecraft:is_nether", J8.listOf("nether_wastes", "soul_sand_valley", "crimson_forest", "warped_forest", "basalt_deltas"))
            .put("#minecraft:is_end", J8.listOf("the_end", "end_highlands", "end_midlands", "small_end_islands", "end_barrens")).build();
    private static final Map<String, String> FEATURES = ImmutableMap.<String, String>builder()
            .put("plain_vegetation", "trees_plains")
            .put("trees_giant", "trees_old_growth_pine_taiga")
            .put("trees_giant_spruce", "trees_old_growth_spruce_taiga")
            .put("oak_badlands", "trees_badlands")
            .put("spruce_snowy", "trees_snowy")
            .put("trees_jungle_edge", "trees_sparse_jungle")
            .put("taiga_vegetation", "trees_taiga")
            .put("trees_mountain_edge", "trees_windswept_forest")
            .put("trees_mountain", "trees_windswept_hills")
            .put("trees_shattered_savanna", "trees_windswept_savanna")
            .put("birch_other", "trees_birch_and_oak")
            .put("forest_flower_trees", "trees_flower_forest")
            .put("dark_forest_vegetation_brown", "dark_forest_vegetation")
            .put("dark_forest_vegetation_red", "dark_forest_vegetation")
            .put("flower_plain_decorated", "flower_plains")
            .put("patch_berry_sparse", "patch_berry_common")
            .put("patch_berry_decorated", "patch_berry_rare").build();

    private BiomeNames() {
    }

    /** The biomes of this game behind a name, a group or a list of them. Unknown ones are left out. */
    public static Set<ResourceLocation> resolve(JsonElement json) {
        Set<ResourceLocation> found = new HashSet<>();
        collect(json, found);
        return found;
    }

    private static void collect(JsonElement json, Set<ResourceLocation> found) {
        if (json instanceof JsonArray) {
            json.getAsJsonArray().forEach(value -> collect(value, found));
            return;
        }
        String name = json.isJsonObject() ? json.getAsJsonObject().get("id").getAsString() : json.getAsString();
        List<String> group = GROUPS.get(name);
        if (group != null) {
            group.forEach(biome -> add(new ResourceLocation(biome), found));
        } else if (name.startsWith("#")) {
            throw new IllegalStateException("Unknown group of biomes " + name);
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

    /** What the later versions call a feature of this one. */
    public static ResourceLocation feature(ResourceLocation id) {
        String name = id.getNamespace().equals("minecraft") ? FEATURES.get(id.getPath()) : null;
        return name == null ? id : new ResourceLocation(name);
    }
}
