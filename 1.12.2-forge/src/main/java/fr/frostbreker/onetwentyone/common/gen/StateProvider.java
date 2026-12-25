package fr.frostbreker.onetwentyone.common.gen;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import net.minecraft.block.state.IBlockState;
import net.minecraft.util.math.BlockPos;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/** simple_state_provider and weighted_state_provider, the only kinds that the mod uses. */
public interface StateProvider {
    IBlockState getState(Random random, BlockPos pos);

    static StateProvider parse(JsonElement json) {
        JsonObject o = json.getAsJsonObject();
        String type = Gen.type(o, "type");
        if (type.equals("simple_state_provider")) {
            IBlockState state = Gen.state(o.get("state"));
            return (random, pos) -> state;
        }
        if (!type.equals("weighted_state_provider")) {
            throw new IllegalStateException("Unknown block state provider " + o);
        }
        List<IBlockState> states = new ArrayList<>();
        for (JsonElement element : o.getAsJsonArray("entries")) {
            IBlockState state = Gen.state(element.getAsJsonObject().get("data"));
            for (int i = element.getAsJsonObject().get("weight").getAsInt(); i > 0; i--) {
                states.add(state);
            }
        }
        return (random, pos) -> states.get(random.nextInt(states.size()));
    }
}
