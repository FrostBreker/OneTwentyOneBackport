package fr.frostbreker.onetwentyone.copper;

import fr.frostbreker.onetwentyone.copper.client.CopperItemRenderer;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;

import java.util.function.Consumer;

/** A copper chest or a statue, drawn in the hand by the renderer of its block. */
public class ModelBlockItem extends BlockItem {
    public ModelBlockItem(Block block, Properties properties) {
        super(block, properties);
    }

    @Override
    public void initializeClient(Consumer<IClientItemExtensions> consumer) {
        consumer.accept(new IClientItemExtensions() {
            @Override
            public BlockEntityWithoutLevelRenderer getCustomRenderer() {
                return CopperItemRenderer.get();
            }
        });
    }
}
