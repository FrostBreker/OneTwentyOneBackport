package fr.frostbreker.onetwentyone.copper;

import fr.frostbreker.onetwentyone.copper.client.CopperItemRenderer;
import net.minecraft.block.Block;
import net.minecraft.item.BlockItem;

/** A copper chest or a statue, drawn in the hand by the renderer of its block. */
public class ModelBlockItem extends BlockItem {
    public ModelBlockItem(Block block, Properties properties) {
        super(block, properties.setISTER(() -> CopperItemRenderer::get));
    }
}
