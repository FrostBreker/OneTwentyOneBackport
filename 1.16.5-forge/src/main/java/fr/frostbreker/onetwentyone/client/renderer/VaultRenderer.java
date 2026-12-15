package fr.frostbreker.onetwentyone.client.renderer;

import com.mojang.blaze3d.matrix.MatrixStack;
import fr.frostbreker.onetwentyone.block.VaultBlock;
import fr.frostbreker.onetwentyone.block.VaultState;
import fr.frostbreker.onetwentyone.block.entity.VaultBlockEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.IRenderTypeBuffer;
import net.minecraft.client.renderer.model.ItemCameraTransforms;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.tileentity.TileEntityRenderer;
import net.minecraft.client.renderer.tileentity.TileEntityRendererDispatcher;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.vector.Vector3f;

/** Vanilla 1.21 {@code VaultRenderer}: the spinning display item inside an active vault. */
public class VaultRenderer extends TileEntityRenderer<VaultBlockEntity> {
    public VaultRenderer(TileEntityRendererDispatcher dispatcher) {
        super(dispatcher);
    }

    @Override
    public void render(VaultBlockEntity vault, float partialTick, MatrixStack pose, IRenderTypeBuffer buffers, int light, int overlay) {
        if (!vault.getBlockState().hasProperty(VaultBlock.STATE) || vault.getBlockState().getValue(VaultBlock.STATE) == VaultState.INACTIVE) return;
        ItemStack item = vault.getDisplayItem();
        if (item.isEmpty() || vault.getLevel() == null) return;
        float spin = (vault.getLevel().getGameTime() + partialTick) * 3.0F;
        pose.pushPose();
        pose.translate(0.5D, 0.4D, 0.5D);
        pose.mulPose(Vector3f.YP.rotationDegrees(spin));
        pose.scale(0.75F, 0.75F, 0.75F);
        Minecraft.getInstance().getItemRenderer().renderStatic(item, ItemCameraTransforms.TransformType.GROUND, light, OverlayTexture.NO_OVERLAY, pose, buffers);
        pose.popPose();
    }
}
