package fr.frostbreker.onetwentyone.worldgen;

import com.github.bsideup.jabel.Desugar;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import fr.frostbreker.onetwentyone.common.gen.Gen;
import fr.frostbreker.onetwentyone.common.worldgen.FlatTemplate;
import net.minecraft.util.ResourceLocation;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

/** The lists of rooms that can follow each other in the Trial Chambers (data/onetwentyone/worldgen/trial_chambers.json). */
final class TrialPools {
    /** A room of a list; the end of the building has no template. */
    @Desugar
    record Element(@Nullable FlatTemplate template, boolean ages) {
    }

    @Desugar
    private record Pool(List<Element> elements, String fallback) {
    }

    private final JsonObject config = Gen.json("/data/onetwentyone/worldgen/trial_chambers.json");
    private final Map<String, Pool> pools = new HashMap<>();

    TrialPools() {
        for (Map.Entry<String, JsonElement> entry : this.config.getAsJsonObject("pools").entrySet()) {
            JsonObject json = entry.getValue().getAsJsonObject();
            List<Element> elements = new ArrayList<>();
            for (JsonElement part : json.getAsJsonArray("elements")) {
                JsonObject room = part.getAsJsonObject();
                Element element = new Element(room.has("location") ? FlatTemplate.get(new ResourceLocation(room.get("location").getAsString())) : null, room.has("ages"));
                elements.addAll(Collections.nCopies(room.get("weight").getAsInt(), element));
            }
            this.pools.put(entry.getKey(), new Pool(elements, json.get("fallback").getAsString()));
        }
    }

    Element start(Random random) {
        List<Element> elements = this.pools.get(this.config.get("start_pool").getAsString()).elements;
        return elements.get(random.nextInt(elements.size()));
    }

    boolean contains(String pool) {
        return this.pools.containsKey(pool);
    }

    /** The rooms of the list in a random order, then those of the list that ends it. */
    List<Element> candidates(String pool, boolean isEnd, Random random) {
        List<Element> candidates = new ArrayList<>();
        if (!isEnd) {
            candidates.addAll(this.shuffled(pool, random));
        }
        candidates.addAll(this.shuffled(this.pools.get(pool).fallback, random));
        return candidates;
    }

    private List<Element> shuffled(String pool, Random random) {
        List<Element> elements = this.pools.containsKey(pool) ? new ArrayList<>(this.pools.get(pool).elements) : new ArrayList<>();
        Collections.shuffle(elements, random);
        return elements;
    }

    /** Draws one mob of each kind for the whole structure. */
    Map<String, String> drawAliases(Random random) {
        Map<String, String> drawn = new HashMap<>();
        for (JsonElement group : this.config.getAsJsonArray("pool_aliases")) {
            int total = 0;
            for (JsonElement choice : group.getAsJsonArray()) {
                total += choice.getAsJsonObject().get("weight").getAsInt();
            }
            int pick = random.nextInt(total);
            for (JsonElement choice : group.getAsJsonArray()) {
                pick -= choice.getAsJsonObject().get("weight").getAsInt();
                if (pick < 0) {
                    choice.getAsJsonObject().getAsJsonObject("pools").entrySet().forEach(pair -> drawn.put(pair.getKey(), pair.getValue().getAsString()));
                    break;
                }
            }
        }
        return drawn;
    }
}
