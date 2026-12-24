package fr.frostbreker.onetwentyone.copper;

import fr.frostbreker.onetwentyone.copper.client.CopperItemRenderer;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.client.IItemRenderProperties;

import java.util.function.Consumer;

/** A copper chest or a statue, drawn in the hand by the renderer of its block. */
public class ModelBlockItem extends BlockItem {
    public ModelBlockItem(Block block, Properties properties) {
        super(block, properties);
    }

    @Override
    public void initializeClient(Consumer<IItemRenderProperties> consumer) {
        consumer.accept(new IItemRenderProperties() {
            @Override
            public BlockEntityWithoutLevelRenderer getItemStackRenderer() {
                return CopperItemRenderer.get();
            }
        });
    }
}
