package fr.frostbreker.onetwentyone.client.renderer;

import fr.frostbreker.onetwentyone.block.entity.VaultBlockEntity;
import fr.frostbreker.onetwentyone.client.Draw;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.item.ItemStack;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

/** The item that turns inside a vault that is awake. */
@SideOnly(Side.CLIENT)
public class VaultRenderer extends TileEntitySpecialRenderer<VaultBlockEntity> {
    @Override
    public void render(VaultBlockEntity vault, double x, double y, double z, float partialTick, int damage, float alpha) {
        ItemStack stack = vault.getDisplayItem();
        if (stack.isEmpty()) {
            return;
        }
        GlStateManager.pushMatrix();
        GlStateManager.translate(x + 0.5D, y + 0.4D, z + 0.5D);
        GlStateManager.rotate(vault.getSpin(partialTick), 0.0F, 1.0F, 0.0F);
        Draw.item(stack);
        GlStateManager.popMatrix();
    }
}
