package fr.frostbreker.onetwentyone.copper.client;

import fr.frostbreker.onetwentyone.copper.CopperChestBlock;
import fr.frostbreker.onetwentyone.copper.CopperStatueBlock;
import net.minecraft.block.Block;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.tileentity.TileEntityItemStackRenderer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumFacing;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

/** Draws the items of the copper chests and of the statues. */
@SideOnly(Side.CLIENT)
public class CopperItemRenderer extends TileEntityItemStackRenderer {
    private final CopperChestRenderer chests;
    private final StatueRenderer statues;

    CopperItemRenderer(CopperChestRenderer chests, StatueRenderer statues) {
        this.chests = chests;
        this.statues = statues;
    }

    @Override
    public void renderByItem(ItemStack stack, float partialTick) {
        Block block = Block.getBlockFromItem(stack.getItem());
        GlStateManager.pushMatrix();
        if (block instanceof CopperStatueBlock statue) {
            // The display settings of the item turn it upside down once more
            GlStateManager.translate(0.5F, 1.5F, 0.5F);
            GlStateManager.scale(-1.0F, -1.0F, 1.0F);
            this.statues.draw(CopperStatueBlock.poseOf(stack), statue.getOxidation(), EnumFacing.SOUTH);
        } else if (block instanceof CopperChestBlock chest) {
            this.chests.renderItem(chest.getOxidation());
        }
        GlStateManager.popMatrix();
    }
}
