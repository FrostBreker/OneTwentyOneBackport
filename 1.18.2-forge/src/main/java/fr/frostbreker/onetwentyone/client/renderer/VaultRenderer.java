package fr.frostbreker.onetwentyone.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Vector3f;
import fr.frostbreker.onetwentyone.block.VaultBlock;
import fr.frostbreker.onetwentyone.block.VaultState;
import fr.frostbreker.onetwentyone.block.entity.VaultBlockEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.block.model.ItemTransforms;
import net.minecraft.world.item.ItemStack;

/** Vanilla 1.21 {@code VaultRenderer}: the spinning display item inside an active vault. */
public class VaultRenderer implements BlockEntityRenderer<VaultBlockEntity> {
    public VaultRenderer(BlockEntityRendererProvider.Context ctx) {
    }

    @Override
    public void render(VaultBlockEntity vault, float partialTick, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        if (vault.getBlockState().getValue(VaultBlock.STATE) == VaultState.INACTIVE) return;
        ItemStack item = vault.getDisplayItem();
        if (item.isEmpty() || vault.getLevel() == null) return;
        float spin = (vault.getLevel().getGameTime() + partialTick) * 3.0F;
        pose.pushPose();
        pose.translate(0.5D, 0.4D, 0.5D);
        pose.mulPose(Vector3f.YP.rotationDegrees(spin));
        pose.scale(0.75F, 0.75F, 0.75F);
        Minecraft.getInstance().getItemRenderer().renderStatic(item, ItemTransforms.TransformType.GROUND, light, OverlayTexture.NO_OVERLAY,
                pose, buffers, 0);
        pose.popPose();
    }
}
