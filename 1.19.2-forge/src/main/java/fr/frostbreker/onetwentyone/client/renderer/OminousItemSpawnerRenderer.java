package fr.frostbreker.onetwentyone.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Vector3f;
import fr.frostbreker.onetwentyone.entity.OminousItemSpawner;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.block.model.ItemTransforms;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;

public class OminousItemSpawnerRenderer extends EntityRenderer<OminousItemSpawner> {
    private final ItemRenderer items;

    public OminousItemSpawnerRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.items = context.getItemRenderer();
    }

    @Override
    public void render(OminousItemSpawner spawner, float yaw, float partialTick, PoseStack pose, MultiBufferSource buffers, int light) {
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
        pose.mulPose(Vector3f.YP.rotationDegrees(Mth.rotLerp(partialTick, Mth.wrapDegrees(time - 1L) * 40.0F, Mth.wrapDegrees(time) * 40.0F)));
        this.items.renderStatic(stack, ItemTransforms.TransformType.GROUND, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, pose, buffers, spawner.getId());
        pose.popPose();
    }

    @SuppressWarnings("deprecation")
    @Override
    public ResourceLocation getTextureLocation(OminousItemSpawner spawner) {
        return TextureAtlas.LOCATION_BLOCKS;
    }
}
