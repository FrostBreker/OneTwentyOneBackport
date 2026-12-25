package fr.frostbreker.onetwentyone.common.gen;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

import java.util.Random;

/** Float providers of the later versions: constant and uniform. */
public interface FloatProvider {
    float sample(Random random);

    static FloatProvider parse(JsonElement json) {
        if (json.isJsonPrimitive()) {
            float value = json.getAsFloat();
            return random -> value;
        }
        JsonObject outer = json.getAsJsonObject();
        JsonObject o = outer.has("value") ? outer.getAsJsonObject("value") : outer;
        if (!Gen.type(outer, "type").equals("uniform")) {
            throw new IllegalStateException("Unknown float provider " + outer);
        }
        float min = o.get("min_inclusive").getAsFloat();
        float max = o.get("max_exclusive").getAsFloat();
        return random -> min + random.nextFloat() * (max - min);
    }
}
