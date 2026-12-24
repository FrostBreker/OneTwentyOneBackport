package fr.frostbreker.onetwentyone.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Vector3f;
import fr.frostbreker.onetwentyone.block.entity.TrialSpawnerBlockEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.world.entity.Entity;

/** The small mob that turns inside the cage. */
public class TrialSpawnerRenderer implements BlockEntityRenderer<TrialSpawnerBlockEntity> {
    private final EntityRenderDispatcher entities;

    public TrialSpawnerRenderer(BlockEntityRendererProvider.Context context) {
        this.entities = Minecraft.getInstance().getEntityRenderDispatcher();
    }

    @Override
    public void render(TrialSpawnerBlockEntity spawner, float partialTick, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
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
