package fr.frostbreker.onetwentyone.common.worldgen;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import fr.frostbreker.frostbackport.api.BackportCapabilities;
import fr.frostbreker.onetwentyone.common.gen.BlockPredicate;
import fr.frostbreker.onetwentyone.common.gen.Gen;
import fr.frostbreker.onetwentyone.common.gen.GenFeatures;
import fr.frostbreker.onetwentyone.mounts.nautilus.AbstractNautilus;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EnumCreatureType;
import net.minecraft.entity.monster.IMob;
import net.minecraft.entity.passive.EntityZombieHorse;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.biome.Biome;
import net.minecraftforge.event.terraingen.DecorateBiomeEvent;
import net.minecraftforge.event.terraingen.PopulateChunkEvent;
import net.minecraftforge.fml.common.eventhandler.Event;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.registry.ForgeRegistries;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.function.Consumer;

/** Reads what the mod changes in the biomes: mobs, plants and trees. */
public final class BiomeChanges {
    /** The plants and ores that the mod adds, with their biomes; null means everywhere. */
    private static final Map<String, Set<Biome>> FEATURES = new LinkedHashMap<>();
    /** Biomes with trees of the mod instead of those of the game. */
    private static final Map<Biome, String> TREES = new HashMap<>();
    private static final Map<Biome, String> CACTI = new HashMap<>();
    /** How many of the herds of a new chunk stay, where the later versions have fewer than this one. */
    private static final Map<Biome, Float> HERDS = new HashMap<>();
    private static final float USUAL_HERDS = 0.1F;

    private BiomeChanges() {
    }

    static void load() {
        for (JsonElement element : Gen.array("/data/onetwentyone/biome_changes.json")) {
            JsonObject json = element.getAsJsonObject();
            String type = json.get("type").getAsString();
            if (json.has("enabled_by") && !BackportCapabilities.isFeatureEnabled(json.get("enabled_by").getAsString())) {
                continue;
            }
            switch (type) {
                case "forge:add_features" -> FEATURES.put(json.get("features").getAsString(), null);
                case "onetwentyone:insert_feature" -> FEATURES.put(json.get("feature").getAsString(), BiomeNames.resolve(json.get("biomes")));
                case "onetwentyone:set_spawn" -> spawn(json);
                case "onetwentyone:replace_features" -> replaceTrees();
                default -> throw new IllegalStateException("Unknown kind of biome change " + type);
            }
        }
    }

    /** One more mob, or another weight for one that is there. A weight of 0 stops it. */
    private static void spawn(JsonObject json) {
        ResourceLocation id = new ResourceLocation(json.get("entity").getAsString());
        // The animal of another backport may not be there.
        if (!ForgeRegistries.ENTITIES.containsKey(id)) {
            return;
        }
        Class<? extends Entity> type = ForgeRegistries.ENTITIES.getValue(id).getEntityClass();
        int weight = json.get("weight").getAsInt();
        for (Biome biome : BiomeNames.resolve(json.get("biomes"))) {
            for (EnumCreatureType category : EnumCreatureType.values()) {
                biome.getSpawnableList(category).removeIf(entry -> entry.entityClass == type);
            }
            if (weight > 0) {
                biome.getSpawnableList(category(type)).add(new Biome.SpawnListEntry(type.asSubclass(EntityLiving.class), weight, json.get("min").getAsInt(), json.get("max").getAsInt()));
            }
            if (json.has("creature_spawn_probability")) {
                HERDS.put(biome, json.get("creature_spawn_probability").getAsFloat() / USUAL_HERDS);
            }
        }
    }

    private static EnumCreatureType category(Class<? extends Entity> type) {
        return IMob.class.isAssignableFrom(type) || EntityZombieHorse.class.isAssignableFrom(type) ? EnumCreatureType.MONSTER
                : AbstractNautilus.class.isAssignableFrom(type) ? EnumCreatureType.WATER_CREATURE : EnumCreatureType.CREATURE;
    }

    private static void replaceTrees() {
        trees("trees_plains", "plains", "sunflower_plains");
        trees("trees_birch_and_oak_leaf_litter", "forest");
        trees("trees_flower_forest", "flower_forest");
        trees("trees_birch", "birch_forest");
        trees("birch_tall", "old_growth_birch_forest");
        trees("dark_forest_vegetation", "dark_forest");
        trees("trees_windswept_hills", "windswept_hills", "windswept_gravelly_hills");
        trees("trees_windswept_forest", "windswept_forest");
        trees("trees_taiga", "taiga", "snowy_taiga");
        trees("trees_old_growth_pine_taiga", "old_growth_pine_taiga");
        trees("trees_old_growth_spruce_taiga", "old_growth_spruce_taiga");
        trees("trees_jungle", "jungle");
        trees("trees_sparse_jungle", "sparse_jungle");
        trees("trees_savanna", "savanna", "savanna_plateau");
        trees("trees_windswept_savanna", "windswept_savanna");
        trees("trees_badlands", "wooded_badlands");
        trees("trees_snowy", "snowy_plains", "ice_spikes");
        each(biome -> CACTI.put(biome, "patch_cactus_desert"), "desert");
        each(biome -> CACTI.put(biome, "patch_cactus_decorated"), "badlands", "eroded_badlands", "wooded_badlands");
    }

    private static void trees(String feature, String... biomes) {
        each(biome -> TREES.put(biome, feature), biomes);
    }

    private static void each(Consumer<Biome> action, String... biomes) {
        for (String name : biomes) {
            BiomeNames.resolve(new JsonPrimitive("minecraft:" + name)).forEach(action);
        }
    }

    static void plants(World level, Random random, BlockPos start) {
        FEATURES.forEach((feature, biomes) -> GenFeatures.placeSafely(feature, level, random, start,
                biomes == null ? BlockPredicate.ALWAYS : (world, pos) -> biomes.contains(world.getBiome(pos))));
    }

    // --- instead of what the game would place -------------------------------------------------------------------

    /** The dark forest asks once for each of its trees, the other biomes once for all of them. */
    @SubscribeEvent
    public static void onDecorate(DecorateBiomeEvent.Decorate event) {
        World level = event.getWorld();
        DecorateBiomeEvent.Decorate.EventType type = event.getType();
        boolean cactus = type == DecorateBiomeEvent.Decorate.EventType.CACTUS;
        if (!cactus && type != DecorateBiomeEvent.Decorate.EventType.TREE && type != DecorateBiomeEvent.Decorate.EventType.BIG_SHROOM
                || TREES.isEmpty() || !ModWorldGen.isOverworld(level)) {
            return;
        }
        BlockPos start = event.getChunkPos().getBlock(8, 0, 8);
        Biome biome = level.getBiome(start.add(8, 0, 8));
        String feature = (cactus ? CACTI : TREES).get(biome);
        boolean dark = "dark_forest_vegetation".equals(feature);
        if (feature == null || type == DecorateBiomeEvent.Decorate.EventType.BIG_SHROOM && !dark) {
            return;
        }
        event.setResult(Event.Result.DENY);
        if (!dark || ModWorldGen.isFirst(level, event.getChunkPos())) {
            GenFeatures.placeSafely("onetwentyone:" + feature, level, event.getRand(), start, BlockPredicate.ALWAYS);
        }
    }

    @SubscribeEvent
    public static void onAnimals(PopulateChunkEvent.Populate event) {
        if (event.getType() == PopulateChunkEvent.Populate.EventType.ANIMALS && !HERDS.isEmpty()) {
            Float share = HERDS.get(event.getWorld().getBiome(new BlockPos(event.getChunkX() * 16 + 16, 0, event.getChunkZ() * 16 + 16)));
            if (share != null && event.getRand().nextFloat() >= share) {
                event.setResult(Event.Result.DENY);
            }
        }
    }
}
