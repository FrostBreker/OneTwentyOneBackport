package fr.frostbreker.onetwentyone.common;

import com.google.gson.JsonElement;
import fr.frostbreker.onetwentyone.common.gen.Gen;
import net.minecraft.block.Block;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.common.registry.ForgeRegistries;

import java.util.Map;

/** Which tool digs a block of the mod faster (the mineable tags of the later versions). */
public final class HarvestTools {
    private HarvestTools() {
    }

    public static void apply() {
        for (Map.Entry<String, JsonElement> entry : Gen.json("/data/onetwentyone/tools.json").entrySet()) {
            ResourceLocation id = new ResourceLocation(entry.getKey());
            Block block = ForgeRegistries.BLOCKS.containsKey(id) ? ForgeRegistries.BLOCKS.getValue(id) : null;
            String tool = entry.getValue().getAsString();
            // 1.12.2 has no hoe class.
            if (block != null && !tool.equals("hoe")) {
                block.setHarvestLevel(tool, 0);
            }
        }
    }
}
