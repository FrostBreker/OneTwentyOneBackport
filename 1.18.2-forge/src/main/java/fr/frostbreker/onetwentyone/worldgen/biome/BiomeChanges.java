package fr.frostbreker.onetwentyone.worldgen.biome;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.serialization.Codec;
import com.mojang.serialization.JsonOps;
import fr.frostbreker.onetwentyone.OneTwentyOneMod;
import fr.frostbreker.onetwentyone.spring.worldgen.InsertFeature;
import fr.frostbreker.onetwentyone.spring.worldgen.ReplaceFeatures;
import fr.frostbreker.onetwentyone.worldgen.SpawnChange;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.resources.RegistryOps;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.level.biome.Biome;
import net.minecraftforge.event.server.ServerAboutToStartEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.io.IOException;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/** Reads the files that change biomes, which Forge itself does in later versions, just before the world opens. */
@Mod.EventBusSubscriber(modid = OneTwentyOneMod.MOD_ID)
public final class BiomeChanges {
    private static final String FOLDER = "forge/biome_modifier";
    private static final Map<String, Codec<? extends BiomeChange>> KINDS = Map.of(
            "forge:add_features", FeatureChange.codec(true),
            "forge:remove_features", FeatureChange.codec(false),
            "forge:add_spawns", AddSpawns.CODEC,
            "onetwentyone:set_spawn", SpawnChange.CODEC,
            "onetwentyone:insert_feature", InsertFeature.CODEC,
            "onetwentyone:replace_features", ReplaceFeatures.CODEC);

    private BiomeChanges() {
    }

    @SubscribeEvent(priority = EventPriority.LOW)
    public static void onServerAboutToStart(ServerAboutToStartEvent event) {
        MinecraftServer server = event.getServer();
        Registry<Biome> biomes = server.registryAccess().registryOrThrow(Registry.BIOME_REGISTRY);
        List<BiomeChange> changes = read(server.getResourceManager(), biomes, RegistryOps.create(JsonOps.INSTANCE, server.registryAccess()));
        for (Holder<Biome> biome : biomes.holders().toList()) {
            BiomeBuilder builder = new BiomeBuilder(biome.value());
            changes.forEach(change -> change.modify(biome, builder));
            builder.apply();
        }
    }

    private static List<BiomeChange> read(ResourceManager resources, Registry<Biome> biomes, RegistryOps<JsonElement> ops) {
        List<BiomeChange> changes = new ArrayList<>();
        for (ResourceLocation file : resources.listResources(FOLDER, name -> name.endsWith(".json")).stream().sorted().toList()) {
            if (!file.getNamespace().equals(OneTwentyOneMod.MOD_ID)) {
                continue;
            }
            try (Resource resource = resources.getResource(file); Reader reader = new InputStreamReader(resource.getInputStream(), StandardCharsets.UTF_8)) {
                JsonObject json = JsonParser.parseReader(reader).getAsJsonObject();
                if (json.get("biomes") instanceof JsonArray names) {
                    json.add("biomes", keepKnown(names, biomes));
                }
                Codec<? extends BiomeChange> codec = KINDS.get(GsonHelper.getAsString(json, "type"));
                if (codec == null) {
                    OneTwentyOneMod.LOGGER.error("Unknown kind of biome change in {}", file);
                    continue;
                }
                codec.parse(ops, json).resultOrPartial(error -> OneTwentyOneMod.LOGGER.error("Could not read {}: {}", file, error)).ifPresent(changes::add);
            } catch (IOException | RuntimeException exception) {
                OneTwentyOneMod.LOGGER.error("Could not read {}", file, exception);
            }
        }
        return changes;
    }

    /** The biomes of the Wild Update exist only with the mod that brings them, under its own name. */
    private static JsonArray keepKnown(JsonArray names, Registry<Biome> biomes) {
        JsonArray known = new JsonArray();
        for (JsonElement name : names) {
            ResourceLocation id = new ResourceLocation(name.getAsString());
            ResourceLocation other = new ResourceLocation("wildupdate", id.getPath());
            if (biomes.containsKey(id)) {
                known.add(id.toString());
            } else if (biomes.containsKey(other)) {
                known.add(other.toString());
            }
        }
        return known;
    }
}
