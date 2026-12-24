package fr.frostbreker.onetwentyone.client.renderer;

import com.mojang.blaze3d.matrix.MatrixStack;
import fr.frostbreker.onetwentyone.block.entity.TrialSpawnerBlockEntity;
import fr.frostbreker.onetwentyone.compat.model.BlockEntityRendererProvider;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.IRenderTypeBuffer;
import net.minecraft.client.renderer.entity.EntityRendererManager;
import net.minecraft.client.renderer.tileentity.TileEntityRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.vector.Vector3f;

/** The small mob that turns inside the cage. */
public class TrialSpawnerRenderer extends TileEntityRenderer<TrialSpawnerBlockEntity> {
    private final EntityRendererManager entities;

    public TrialSpawnerRenderer(BlockEntityRendererProvider.Context context) {
        super(context.getBlockEntityRenderDispatcher());
        this.entities = Minecraft.getInstance().getEntityRenderDispatcher();
    }

    @Override
    public void render(TrialSpawnerBlockEntity spawner, float partialTick, MatrixStack pose, IRenderTypeBuffer buffers, int light, int overlay) {
        Entity mob = spawner.getShownMob();
        if (mob == null) {
            return;
        }
        float size = 0.53125F / Math.max(1.0F, Math.max(mob.getBbWidth(), mob.getBbHeight()));
        pose.pushPose();
        pose.translate(0.5F, 0.4F, 0.5F);
        pose.mulPose(Vector3f.YP.rotationDegrees((float) spawner.getSpin(partialTick) * 10.0F));
        pose.translate(0.0F, -0.2F, 0.0F);
        pose.mulPose(Vector3f.XP.rotationDegrees(-30.0F));
        pose.scale(size, size, size);
        this.entities.render(mob, 0.0D, 0.0D, 0.0D, 0.0F, partialTick, pose, buffers, light);
        pose.popPose();
    }
}
