package fr.frostbreker.onetwentyone.client;

import fr.frostbreker.onetwentyone.block.tile.TileEntityVault;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.block.model.ItemCameraTransforms;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.item.ItemStack;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

/** Renders the rotating display item inside an active or ejecting vault. */
@SideOnly(Side.CLIENT)
public class TileEntityVaultRenderer extends TileEntitySpecialRenderer<TileEntityVault> {
    @Override
    public void render(TileEntityVault te, double x, double y, double z, float partialTicks, int destroyStage, float alpha) {
        ItemStack stack = te.getDisplayItem();
        if (stack.isEmpty()) return;
        GlStateManager.pushMatrix();
        GlStateManager.translate(x + 0.5D, y + 0.45D, z + 0.5D);
        float angle = ((te.getWorld() != null ? te.getWorld().getTotalWorldTime() : 0L) + partialTicks) * 4.0F;
        GlStateManager.rotate(angle, 0.0F, 1.0F, 0.0F);
        GlStateManager.scale(0.6F, 0.6F, 0.6F);
        Minecraft.getMinecraft().getRenderItem().renderItem(stack, ItemCameraTransforms.TransformType.GROUND);
        GlStateManager.popMatrix();
    }
}
