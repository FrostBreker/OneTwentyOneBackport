package fr.frostbreker.onetwentyone.client.renderer;

import com.mojang.blaze3d.matrix.MatrixStack;
import fr.frostbreker.onetwentyone.compat.model.EntityRendererProvider;
import fr.frostbreker.onetwentyone.entity.OminousItemSpawner;
import fr.frostbreker.onetwentyone.util.Later;
import net.minecraft.client.renderer.IRenderTypeBuffer;
import net.minecraft.client.renderer.ItemRenderer;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.model.ItemCameraTransforms;
import net.minecraft.client.renderer.texture.AtlasTexture;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.vector.Vector3f;

public class OminousItemSpawnerRenderer extends EntityRenderer<OminousItemSpawner> {
    private final ItemRenderer items;

    public OminousItemSpawnerRenderer(EntityRendererProvider.Context context) {
        super(context.getEntityRenderDispatcher());
        this.items = context.getItemRenderer();
    }

    @Override
    public void render(OminousItemSpawner spawner, float yaw, float partialTick, MatrixStack pose, IRenderTypeBuffer buffers, int light) {
        ItemStack stack = spawner.getItem();
        if (stack.isEmpty()) {
            return;
        }
        pose.pushPose();
        if (spawner.tickCount <= 50) {
            float size = Math.min(spawner.tickCount + partialTick, 50.0F) / 50.0F;
            pose.scale(size, size, size);
        }
        long time = spawner.level.getGameTime();
        pose.mulPose(Vector3f.YP.rotationDegrees(MathHelper.rotLerp(partialTick, MathHelper.wrapDegrees(time - 1L) * 40.0F, MathHelper.wrapDegrees(time) * 40.0F)));
        this.items.renderStatic(stack, ItemCameraTransforms.TransformType.GROUND, Later.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, pose, buffers);
        pose.popPose();
    }

    @SuppressWarnings("deprecation")
    @Override
    public ResourceLocation getTextureLocation(OminousItemSpawner spawner) {
        return AtlasTexture.LOCATION_BLOCKS;
    }
}
