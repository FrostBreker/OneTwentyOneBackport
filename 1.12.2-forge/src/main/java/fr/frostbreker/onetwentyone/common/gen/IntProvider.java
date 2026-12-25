package fr.frostbreker.onetwentyone.common.gen;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import net.minecraft.util.math.MathHelper;

import java.util.Random;

/** Int providers of the later versions: constant, uniform, trapezoid, clamped, clamped_normal, biased_to_bottom and weighted_list. */
public interface IntProvider {
    int sample(Random random);

    static int between(Random random, int min, int max) {
        return min >= max ? min : min + random.nextInt(max - min + 1);
    }

    static IntProvider parse(JsonElement json) {
        if (json.isJsonPrimitive()) {
            int value = json.getAsInt();
            return random -> value;
        }
        JsonObject outer = json.getAsJsonObject();
        JsonObject o = outer.has("value") && outer.get("value").isJsonObject() ? outer.getAsJsonObject("value") : outer;
        String type = Gen.type(outer, "type");
        switch (type) {
            case "uniform": {
                int min = o.get("min_inclusive").getAsInt();
                int max = o.get("max_inclusive").getAsInt();
                return random -> between(random, min, max);
            }
            case "onetwentyone:trapezoid": {
                int min = o.get("min").getAsInt();
                int max = o.get("max").getAsInt();
                int plateau = o.get("plateau").getAsInt();
                int range = max - min;
                if (plateau >= range) {
                    return random -> between(random, min, max);
                }
                int slope = (range - plateau) / 2;
                return random -> min + between(random, 0, range - slope) + between(random, 0, slope);
            }
            case "biased_to_bottom": {
                int min = o.get("min_inclusive").getAsInt();
                int max = o.get("max_inclusive").getAsInt();
                return random -> min + random.nextInt(random.nextInt(max - min + 1) + 1);
            }
            case "clamped": {
                IntProvider source = parse(o.get("source"));
                int min = o.get("min_inclusive").getAsInt();
                int max = o.get("max_inclusive").getAsInt();
                return random -> MathHelper.clamp(source.sample(random), min, max);
            }
            case "clamped_normal": {
                float mean = o.get("mean").getAsFloat();
                float deviation = o.get("deviation").getAsFloat();
                int min = o.get("min_inclusive").getAsInt();
                int max = o.get("max_inclusive").getAsInt();
                return random -> (int) MathHelper.clamp(mean + (float) random.nextGaussian() * deviation, (float) min, (float) max);
            }
            case "weighted_list": {
                JsonArray list = o.getAsJsonArray("distribution");
                int total = 0;
                for (JsonElement e : list) {
                    total += e.getAsJsonObject().get("weight").getAsInt();
                }
                int sum = total;
                IntProvider[] values = new IntProvider[list.size()];
                int[] weights = new int[list.size()];
                for (int i = 0; i < values.length; i++) {
                    values[i] = parse(list.get(i).getAsJsonObject().get("data"));
                    weights[i] = list.get(i).getAsJsonObject().get("weight").getAsInt();
                }
                return random -> {
                    int pick = random.nextInt(sum);
                    int i = 0;
                    while (pick >= weights[i]) {
                        pick -= weights[i++];
                    }
                    return values[i].sample(random);
                };
            }
            default:
                throw new IllegalStateException("Unknown int provider " + type);
        }
    }
}
