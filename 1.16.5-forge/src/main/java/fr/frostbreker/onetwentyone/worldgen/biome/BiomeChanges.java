package fr.frostbreker.onetwentyone.worldgen.biome;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import fr.frostbreker.frostbackport.api.BackportCapabilities;
import fr.frostbreker.onetwentyone.OneTwentyOneMod;
import fr.frostbreker.onetwentyone.worldgen.BiomeNames;
import net.minecraft.entity.EntityType;
import net.minecraft.resources.IResource;
import net.minecraft.resources.IResourceManager;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.JSONUtils;
import net.minecraft.util.RegistryKey;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.registry.Registry;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.biome.MobSpawnInfo;
import net.minecraft.world.gen.GenerationStage;
import net.minecraft.world.gen.feature.ConfiguredFeature;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.server.FMLServerAboutToStartEvent;
import net.minecraftforge.registries.ForgeRegistries;

import java.io.IOException;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/** Reads the files that change biomes, which Forge itself does in later versions, just before the world opens. */
@Mod.EventBusSubscriber(modid = OneTwentyOneMod.MOD_ID)
public final class BiomeChanges {
    private static final String FOLDER = "forge/biome_modifier";

    /** One change, read from a file. */
    private interface Change {
        void modify(ResourceLocation biome, BiomeBuilder builder);
    }

    private BiomeChanges() {
    }

    @SubscribeEvent(priority = EventPriority.LOW)
    public static void onServerAboutToStart(FMLServerAboutToStartEvent event) {
        MinecraftServer server = event.getServer();
        List<Change> changes = read(server.getDataPackRegistries().getResourceManager());
        Registry<ConfiguredFeature<?, ?>> features = server.registryAccess().registryOrThrow(Registry.CONFIGURED_FEATURE_REGISTRY);
        for (Map.Entry<RegistryKey<Biome>, Biome> biome : server.registryAccess().registryOrThrow(Registry.BIOME_REGISTRY).entrySet()) {
            BiomeBuilder builder = new BiomeBuilder(biome.getValue(), features);
            changes.forEach(change -> change.modify(biome.getKey().location(), builder));
            builder.apply();
        }
    }

    private static List<Change> read(IResourceManager resources) {
        List<Change> changes = new ArrayList<>();
        for (ResourceLocation file : resources.listResources(FOLDER, name -> name.endsWith(".json")).stream().distinct().sorted().collect(Collectors.toList())) {
            if (!file.getNamespace().equals(OneTwentyOneMod.MOD_ID)) {
                continue;
            }
            try (IResource resource = resources.getResource(file); Reader reader = new InputStreamReader(resource.getInputStream(), StandardCharsets.UTF_8)) {
                changes.add(parse(new JsonParser().parse(reader).getAsJsonObject()));
            } catch (IOException | RuntimeException exception) {
                OneTwentyOneMod.LOGGER.error("Could not read {}", file, exception);
            }
        }
        return changes;
    }

    private static Change parse(JsonObject json) {
        String type = JSONUtils.getAsString(json, "type");
        if (type.equals("onetwentyone:replace_features")) {
            return replace(json);
        }
        Set<ResourceLocation> biomes = json.get("biomes").toString().equals("\"#minecraft:is_overworld\"") ? null : BiomeNames.resolve(json.get("biomes"));
        Change change = change(type, json);
        return (biome, builder) -> {
            if (biomes == null ? isOverworld(biome) : biomes.contains(biome)) {
                change.modify(biome, builder);
            }
        };
    }

    private static boolean isOverworld(ResourceLocation id) {
        Biome biome = ForgeRegistries.BIOMES.getValue(id);
        Biome.Category category = biome == null ? Biome.Category.NONE : biome.getBiomeCategory();
        return category != Biome.Category.NONE && category != Biome.Category.NETHER && category != Biome.Category.THEEND;
    }

    private static Change change(String type, JsonObject json) {
        switch (type) {
            case "forge:add_features": {
                Set<ResourceLocation> features = names(json.get("features"));
                GenerationStage.Decoration step = step(json, "step");
                return (biome, builder) -> features.forEach(feature -> builder.getFeatures(step).add(BiomeBuilder.Entry.of(feature)));
            }
            case "forge:remove_features": {
                Set<ResourceLocation> features = names(json.get("features"));
                GenerationStage.Decoration step = step(json, "steps");
                return (biome, builder) -> builder.getFeatures(step).removeIf(entry -> features.contains(entry.name));
            }
            case "forge:add_spawns": {
                JsonObject spawner = json.getAsJsonObject("spawners");
                return spawn(spawner, "type", "minCount", "maxCount", false);
            }
            case "onetwentyone:set_spawn":
                return spawn(json, "entity", "min", "max", true);
            case "onetwentyone:insert_feature":
                return insert(json);
            default:
                throw new IllegalStateException("Unknown kind of biome change " + type);
        }
    }

    /** One more mob, or another weight for one that is there. A weight of 0 stops it. */
    private static Change spawn(JsonObject json, String key, String min, String max, boolean replace) {
        ResourceLocation id = new ResourceLocation(JSONUtils.getAsString(json, key));
        int weight = JSONUtils.getAsInt(json, "weight");
        float animals = JSONUtils.getAsFloat(json, "creature_spawn_probability", -1.0F);
        // The animal of another backport may not be there.
        if (!ForgeRegistries.ENTITIES.containsKey(id)) {
            return (biome, builder) -> {
            };
        }
        EntityType<?> type = ForgeRegistries.ENTITIES.getValue(id);
        MobSpawnInfo.Spawners spawner = new MobSpawnInfo.Spawners(type, weight, JSONUtils.getAsInt(json, min, 1), JSONUtils.getAsInt(json, max, 1));
        return (biome, builder) -> {
            List<MobSpawnInfo.Spawners> spawners = builder.getSpawners(type.getCategory());
            if (replace) {
                spawners.removeIf(other -> other.type == type);
            }
            if (weight > 0) {
                spawners.add(spawner);
            }
            if (animals >= 0.0F) {
                builder.setCreatureProbability(animals);
            }
        };
    }

    /** Adds a feature before the first of some others, or at the end. */
    private static Change insert(JsonObject json) {
        String enabledBy = JSONUtils.getAsString(json, "enabled_by");
        ResourceLocation feature = new ResourceLocation(JSONUtils.getAsString(json, "feature"));
        Set<ResourceLocation> before = names(json.get("before"));
        return (biome, builder) -> {
            if (BackportCapabilities.isFeatureEnabled(enabledBy)) {
                List<BiomeBuilder.Entry> features = builder.getFeatures(GenerationStage.Decoration.VEGETAL_DECORATION);
                int index = 0;
                while (index < features.size() && !before.contains(features.get(index).name)) {
                    index++;
                }
                features.add(index, BiomeBuilder.Entry.of(feature));
            }
        };
    }

    /** Puts features in the place of others in every biome that has them. */
    private static Change replace(JsonObject json) {
        String enabledBy = JSONUtils.getAsString(json, "enabled_by");
        JsonObject pairs = json.getAsJsonObject("features");
        return (biome, builder) -> {
            if (BackportCapabilities.isFeatureEnabled(enabledBy)) {
                builder.getFeatures(GenerationStage.Decoration.VEGETAL_DECORATION).replaceAll(entry -> {
                    JsonElement next = pairs.get(entry.name.toString());
                    return next == null ? entry : BiomeBuilder.Entry.of(new ResourceLocation(next.getAsString()));
                });
            }
        };
    }

    private static Set<ResourceLocation> names(JsonElement json) {
        Set<ResourceLocation> names = new HashSet<>();
        if (json instanceof JsonArray) {
            json.getAsJsonArray().forEach(name -> names.add(new ResourceLocation(name.getAsString())));
        } else {
            names.add(new ResourceLocation(json.getAsString()));
        }
        return names;
    }

    private static GenerationStage.Decoration step(JsonObject json, String key) {
        return GenerationStage.Decoration.valueOf(JSONUtils.getAsString(json, key).toUpperCase(Locale.ROOT));
    }
}
