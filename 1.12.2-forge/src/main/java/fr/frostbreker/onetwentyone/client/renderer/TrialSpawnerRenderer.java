package fr.frostbreker.onetwentyone.client.renderer;

import fr.frostbreker.onetwentyone.block.entity.TrialSpawnerBlockEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.entity.Entity;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

/** The small mob that turns inside the cage. */
@SideOnly(Side.CLIENT)
public class TrialSpawnerRenderer extends TileEntitySpecialRenderer<TrialSpawnerBlockEntity> {
    @Override
    public void render(TrialSpawnerBlockEntity spawner, double x, double y, double z, float partialTick, int damage, float alpha) {
        Entity mob = spawner.getShownMob();
        if (mob == null) {
            return;
        }
        float size = 0.53125F / Math.max(1.0F, Math.max(mob.width, mob.height));
        GlStateManager.pushMatrix();
        GlStateManager.translate(x + 0.5D, y + 0.4D, z + 0.5D);
        GlStateManager.rotate((float) spawner.getSpin(partialTick) * 10.0F, 0.0F, 1.0F, 0.0F);
        GlStateManager.translate(0.0F, -0.2F, 0.0F);
        GlStateManager.rotate(-30.0F, 1.0F, 0.0F, 0.0F);
        GlStateManager.scale(size, size, size);
        mob.setLocationAndAngles(spawner.getPos().getX() + 0.5D, spawner.getPos().getY(), spawner.getPos().getZ() + 0.5D, 0.0F, 0.0F);
        Minecraft.getMinecraft().getRenderManager().renderEntity(mob, 0.0D, 0.0D, 0.0D, 0.0F, partialTick, false);
        GlStateManager.popMatrix();
        // The drawing of a mob leaves the light map switched off.
        GlStateManager.setActiveTexture(OpenGlHelper.lightmapTexUnit);
        GlStateManager.enableTexture2D();
        GlStateManager.setActiveTexture(OpenGlHelper.defaultTexUnit);
    }
}
