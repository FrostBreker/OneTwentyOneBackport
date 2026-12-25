package fr.frostbreker.onetwentyone.client.renderer;

import fr.frostbreker.onetwentyone.client.Draw;
import fr.frostbreker.onetwentyone.common.compat.C;
import fr.frostbreker.onetwentyone.entity.OminousItemSpawner;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.MathHelper;

public class OminousItemSpawnerRenderer extends Render<OminousItemSpawner> {
    private static final int GROWING_TICKS = 50;

    public OminousItemSpawnerRenderer(RenderManager manager) {
        super(manager);
    }

    @Override
    public void doRender(OminousItemSpawner spawner, double x, double y, double z, float yaw, float partialTick) {
        ItemStack stack = spawner.getItem();
        if (stack.isEmpty()) {
            return;
        }
        GlStateManager.pushMatrix();
        GlStateManager.translate(x, y, z);
        float size = Math.min(spawner.ticksExisted + partialTick, GROWING_TICKS) / GROWING_TICKS;
        GlStateManager.scale(size, size, size);
        long time = spawner.world.getTotalWorldTime();
        GlStateManager.rotate(C.rotLerp(partialTick, MathHelper.wrapDegrees(time - 1L) * 40.0F, MathHelper.wrapDegrees(time) * 40.0F), 0.0F, 1.0F, 0.0F);
        Draw.bright(() -> Draw.item(stack));
        GlStateManager.popMatrix();
    }

    @Override
    protected ResourceLocation getEntityTexture(OminousItemSpawner spawner) {
        return TextureMap.LOCATION_BLOCKS_TEXTURE;
    }
}
