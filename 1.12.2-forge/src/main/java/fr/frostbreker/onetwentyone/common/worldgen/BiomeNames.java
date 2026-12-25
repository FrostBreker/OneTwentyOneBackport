package fr.frostbreker.onetwentyone.common.worldgen;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;
import fr.frostbreker.onetwentyone.common.compat.J8;
import net.minecraft.init.Biomes;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.biome.Biome;
import net.minecraftforge.fml.common.registry.ForgeRegistries;

import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * The files of the mod name the biomes as the later versions do. Here one of their biomes is often several, because hills and mutated biomes are
 * biomes of their own, and some exist only with another backport.
 */
public final class BiomeNames {
    private static final String[] MODS = {"cavesandcliffs", "wildupdate", "onetwenty"};
    private static final Map<String, List<Biome>> BIOMES = new HashMap<>();

    static {
        put("plains", Biomes.PLAINS);
        put("sunflower_plains", Biomes.MUTATED_PLAINS);
        put("snowy_plains", Biomes.ICE_PLAINS, Biomes.ICE_MOUNTAINS);
        put("ice_spikes", Biomes.MUTATED_ICE_FLATS);
        put("desert", Biomes.DESERT, Biomes.DESERT_HILLS, Biomes.MUTATED_DESERT);
        put("swamp", Biomes.SWAMPLAND, Biomes.MUTATED_SWAMPLAND);
        put("forest", Biomes.FOREST, Biomes.FOREST_HILLS);
        put("flower_forest", Biomes.MUTATED_FOREST);
        put("birch_forest", Biomes.BIRCH_FOREST, Biomes.BIRCH_FOREST_HILLS);
        put("old_growth_birch_forest", Biomes.MUTATED_BIRCH_FOREST, Biomes.MUTATED_BIRCH_FOREST_HILLS);
        put("dark_forest", Biomes.ROOFED_FOREST, Biomes.MUTATED_ROOFED_FOREST);
        put("old_growth_pine_taiga", Biomes.REDWOOD_TAIGA, Biomes.REDWOOD_TAIGA_HILLS);
        put("old_growth_spruce_taiga", Biomes.MUTATED_REDWOOD_TAIGA, Biomes.MUTATED_REDWOOD_TAIGA_HILLS);
        put("taiga", Biomes.TAIGA, Biomes.TAIGA_HILLS, Biomes.MUTATED_TAIGA);
        put("snowy_taiga", Biomes.COLD_TAIGA, Biomes.COLD_TAIGA_HILLS, Biomes.MUTATED_TAIGA_COLD);
        put("windswept_hills", Biomes.EXTREME_HILLS, Biomes.EXTREME_HILLS_EDGE);
        put("windswept_gravelly_hills", Biomes.MUTATED_EXTREME_HILLS, Biomes.MUTATED_EXTREME_HILLS_WITH_TREES);
        put("windswept_forest", Biomes.EXTREME_HILLS_WITH_TREES);
        put("savanna", Biomes.SAVANNA);
        put("savanna_plateau", Biomes.SAVANNA_PLATEAU);
        put("windswept_savanna", Biomes.MUTATED_SAVANNA, Biomes.MUTATED_SAVANNA_ROCK);
        put("jungle", Biomes.JUNGLE, Biomes.JUNGLE_HILLS, Biomes.MUTATED_JUNGLE);
        put("sparse_jungle", Biomes.JUNGLE_EDGE, Biomes.MUTATED_JUNGLE_EDGE);
        put("badlands", Biomes.MESA, Biomes.MESA_CLEAR_ROCK, Biomes.MUTATED_MESA_CLEAR_ROCK);
        put("eroded_badlands", Biomes.MUTATED_MESA);
        put("wooded_badlands", Biomes.MESA_ROCK, Biomes.MUTATED_MESA_ROCK);
        put("river", Biomes.RIVER);
        put("frozen_river", Biomes.FROZEN_RIVER);
        put("beach", Biomes.BEACH);
        put("snowy_beach", Biomes.COLD_BEACH);
        put("stony_shore", Biomes.STONE_BEACH);
        put("ocean", Biomes.OCEAN);
        put("deep_ocean", Biomes.DEEP_OCEAN);
        put("frozen_ocean", Biomes.FROZEN_OCEAN);
        put("mushroom_fields", Biomes.MUSHROOM_ISLAND, Biomes.MUSHROOM_ISLAND_SHORE);
    }

    private BiomeNames() {
    }

    private static void put(String name, Biome... biomes) {
        BIOMES.put(name, Arrays.asList(biomes));
    }

    /** The biomes of this game behind a name, a group or a list of them. Unknown ones are left out. */
    public static Set<Biome> resolve(JsonElement json) {
        Set<Biome> found = new HashSet<>();
        if (json.isJsonArray()) {
            json.getAsJsonArray().forEach(name -> found.addAll(resolve(name)));
            return found;
        }
        if (json.getAsString().startsWith("#")) {
            fr.frostbreker.onetwentyone.worldgen.BiomeNames.group(json.getAsString()).forEach(name -> found.addAll(resolve(new JsonPrimitive("minecraft:" + name))));
            return found;
        }
        ResourceLocation name = new ResourceLocation(json.getAsString());
        if (name.getNamespace().equals("minecraft")) {
            found.addAll(BIOMES.getOrDefault(name.getPath(), J8.listOf()));
            for (String mod : MODS) {
                add(new ResourceLocation(mod, name.getPath()), found);
            }
        } else {
            add(name, found);
        }
        return found;
    }

    private static void add(ResourceLocation id, Set<Biome> found) {
        if (ForgeRegistries.BIOMES.containsKey(id)) {
            found.add(ForgeRegistries.BIOMES.getValue(id));
        }
    }
}
