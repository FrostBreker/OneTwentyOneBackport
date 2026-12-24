package fr.frostbreker.onetwentyone.client;

import fr.frostbreker.onetwentyone.init.ModBlocks;
import fr.frostbreker.onetwentyone.util.J8;
import net.minecraft.block.Block;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.RenderTypeLookup;
import net.minecraftforge.fml.RegistryObject;

import java.util.Set;

/** Which blocks have holes. Later versions of Forge read this in the models. */
final class BlockLayers {
    private static final String[] ENDINGS = {"_door", "_trapdoor", "_grate", "_bars", "_chain", "_lantern", "_torch", "lightning_rod", "_shelf", "_sapling",
            "eyeblossom", "_dry_grass"};
    private static final Set<String> OTHERS = J8.setOf("bush", "cactus_flower", "dried_ghast", "firefly_bush", "heavy_core", "leaf_litter", "pale_hanging_moss",
            "pale_moss_carpet", "resin_clump", "trial_spawner", "vault", "wildflowers");

    private BlockLayers() {
    }

    static void register() {
        for (RegistryObject<Block> block : ModBlocks.BLOCKS.getEntries()) {
            String name = block.getId().getPath();
            if (name.equals("pale_oak_leaves")) {
                RenderTypeLookup.setRenderLayer(block.get(), RenderType.cutoutMipped());
            } else if (OTHERS.contains(name) || hasEnding(name)) {
                RenderTypeLookup.setRenderLayer(block.get(), RenderType.cutout());
            }
        }
    }

    private static boolean hasEnding(String name) {
        for (String ending : ENDINGS) {
            if (name.endsWith(ending)) {
                return true;
            }
        }
        return false;
    }
}
