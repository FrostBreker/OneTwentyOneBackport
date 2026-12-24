package fr.frostbreker.onetwentyone.worldgen.engine;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import net.minecraft.block.BlockState;
import net.minecraft.util.math.BlockPos;

import java.util.Random;

/** Block state providers of the later versions: a single state, or one of a list by weight. */
public interface StateProvider {
    BlockState getState(Random random, BlockPos pos);

    static StateProvider parse(JsonElement json) {
        JsonObject o = json.getAsJsonObject();
        if (Gen.type(o, "type").equals("simple_state_provider")) {
            BlockState state = Gen.state(o.get("state"));
            return (random, pos) -> state;
        }
        if (!Gen.type(o, "type").equals("weighted_state_provider")) {
            throw new IllegalStateException("Unknown block state provider " + o);
        }
        JsonArray entries = o.getAsJsonArray("entries");
        BlockState[] states = new BlockState[entries.size()];
        int[] weights = new int[states.length];
        int sum = 0;
        for (int i = 0; i < states.length; i++) {
            JsonObject entry = entries.get(i).getAsJsonObject();
            states[i] = Gen.state(entry.get("data"));
            weights[i] = entry.get("weight").getAsInt();
            sum += weights[i];
        }
        int total = sum;
        return (random, pos) -> {
            int pick = random.nextInt(total);
            int i = 0;
            while (pick >= weights[i]) {
                pick -= weights[i++];
            }
            return states[i];
        };
    }
}
