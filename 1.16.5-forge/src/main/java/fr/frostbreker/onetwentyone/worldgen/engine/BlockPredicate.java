package fr.frostbreker.onetwentyone.worldgen.engine;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.ISeedReader;

import java.util.Set;

/** Block predicates of the later versions. */
public interface BlockPredicate {
    BlockPredicate ALWAYS = (level, pos) -> true;

    boolean test(ISeedReader level, BlockPos pos);

    static BlockPredicate parse(JsonElement json) {
        JsonObject o = json.getAsJsonObject();
        BlockPredicate predicate = parseBase(o);
        if (!o.has("offset")) {
            return predicate;
        }
        JsonArray offset = o.getAsJsonArray("offset");
        int x = offset.get(0).getAsInt();
        int y = offset.get(1).getAsInt();
        int z = offset.get(2).getAsInt();
        return (level, pos) -> predicate.test(level, pos.offset(x, y, z));
    }

    static BlockPredicate parseBase(JsonObject o) {
        String type = Gen.type(o, "type");
        switch (type) {
            case "matching_blocks": {
                BlockSet blocks = BlockSet.parse(o.get("blocks"));
                return (level, pos) -> blocks.contains(level.getBlockState(pos));
            }
            case "matching_block_tag": {
                Set<Block> blocks = Gen.tag(o.get("tag").getAsString());
                return (level, pos) -> blocks.contains(level.getBlockState(pos).getBlock());
            }
            case "matching_fluids":
                return (level, pos) -> level.getFluidState(pos).is(FluidTags.WATER);
            case "solid":
                return (level, pos) -> level.getBlockState(pos).getMaterial().isSolid();
            case "would_survive": {
                BlockState state = Gen.state(o.get("state"));
                return (level, pos) -> state.canSurvive(level, pos);
            }
            case "not": {
                BlockPredicate inner = parse(o.get("predicate"));
                return (level, pos) -> !inner.test(level, pos);
            }
            case "any_of":
            case "all_of": {
                JsonArray array = o.getAsJsonArray("predicates");
                BlockPredicate[] list = new BlockPredicate[array.size()];
                for (int i = 0; i < list.length; i++) {
                    list[i] = parse(array.get(i));
                }
                boolean any = type.equals("any_of");
                return (level, pos) -> {
                    for (BlockPredicate p : list) {
                        if (p.test(level, pos) == any) {
                            return any;
                        }
                    }
                    return !any;
                };
            }
            default:
                throw new IllegalStateException("Unknown block predicate " + type);
        }
    }
}
