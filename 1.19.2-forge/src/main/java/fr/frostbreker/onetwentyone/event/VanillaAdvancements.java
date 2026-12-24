package fr.frostbreker.onetwentyone.event;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import fr.frostbreker.onetwentyone.OneTwentyOneMod;
import fr.frostbreker.onetwentyone.garden.PaleGarden;
import fr.frostbreker.onetwentyone.mounts.MountsOfMayhem;
import net.minecraft.resources.ResourceLocation;

import java.util.Map;

/**
 * The new versions made some advancements of the game longer. The JSON is changed when it loads, and not replaced
 * by a file, so that several mods can add to the same advancement.
 */
public final class VanillaAdvancements {
    private VanillaAdvancements() {
    }

    public static void extend(Map<ResourceLocation, JsonElement> advancements) {
        monsters(advancements, "breeze", "bogged");
        if (PaleGarden.isEnabled()) {
            monsters(advancements, "creaking");
            addLike(advancements, "adventure/adventuring_time", "minecraft:plains", true, "onetwentyone:pale_garden");
        }
        addLike(advancements, "husbandry/bred_all_animals", "minecraft:cow", true, "onetwentyone:armadillo");
        if (MountsOfMayhem.isEnabled()) {
            monsters(advancements, "parched", "camel_husk", "zombie_nautilus");
            addMonsters(advancements, "minecraft:zombie_horse");
            addLike(advancements, "husbandry/bred_all_animals", "minecraft:cow", true, "onetwentyone:nautilus");
        }
        addLike(advancements, "adventure/trim_with_any_armor_pattern", "minecraft:coast_armor_trim_smithing_template_smithing_trim", false,
                "onetwentyone:bolt_armor_trim_smithing_template_smithing_trim", "onetwentyone:flow_armor_trim_smithing_template_smithing_trim");
    }

    private static void monsters(Map<ResourceLocation, JsonElement> advancements, String... names) {
        for (String name : names) {
            addMonsters(advancements, OneTwentyOneMod.MOD_ID + ":" + name);
        }
    }

    private static void addMonsters(Map<ResourceLocation, JsonElement> advancements, String id) {
        addLike(advancements, "adventure/kill_a_mob", "minecraft:zombie", false, id);
        addLike(advancements, "adventure/kill_all_mobs", "minecraft:zombie", true, id);
    }

    /** Copies the criterion of one id of the game for each new id. The player needs either all of them or any. */
    private static void addLike(Map<ResourceLocation, JsonElement> advancements, String name, String model, boolean all, String... ids) {
        JsonElement element = advancements.get(new ResourceLocation(name));
        JsonObject criteria = element != null && element.isJsonObject() ? element.getAsJsonObject().getAsJsonObject("criteria") : null;
        if (criteria == null) {
            return;
        }
        String copy = criteria.entrySet().stream().map(entry -> entry.getValue().toString()).filter(json -> json.contains('"' + model + '"')).findFirst().orElse(null);
        JsonArray requirements = element.getAsJsonObject().getAsJsonArray("requirements");
        if (copy == null) {
            return;
        }
        for (String id : ids) {
            criteria.add(id, JsonParser.parseString(copy.replace('"' + model + '"', '"' + id + '"')));
            if (requirements == null) {
                continue;
            }
            if (all || requirements.isEmpty()) {
                JsonArray line = new JsonArray();
                line.add(id);
                requirements.add(line);
            } else {
                requirements.get(0).getAsJsonArray().add(id);
            }
        }
    }
}
