package fr.frostbreker.onetwentyone.common.gen;

import com.google.gson.JsonElement;
import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;

import java.util.HashSet;
import java.util.Set;

/** A block id, a list of block ids or a "#tag". */
public final class BlockSet {
    private final Set<Block> blocks;

    private BlockSet(Set<Block> blocks) {
        this.blocks = blocks;
    }

    public static BlockSet parse(JsonElement json) {
        Set<Block> blocks = new HashSet<>();
        if (json.isJsonArray()) {
            for (JsonElement element : json.getAsJsonArray()) {
                blocks.add(Gen.block(element.getAsString()));
            }
        } else if (json.getAsString().startsWith("#")) {
            return new BlockSet(Gen.tag(json.getAsString().substring(1)));
        } else {
            blocks.add(Gen.block(json.getAsString()));
        }
        return new BlockSet(blocks);
    }

    public boolean contains(IBlockState state) {
        return this.blocks.contains(state.getBlock());
    }
}
