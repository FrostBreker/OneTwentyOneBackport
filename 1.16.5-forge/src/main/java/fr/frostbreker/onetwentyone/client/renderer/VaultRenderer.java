package fr.frostbreker.onetwentyone.client.renderer;

import com.mojang.blaze3d.matrix.MatrixStack;
import fr.frostbreker.onetwentyone.block.entity.VaultBlockEntity;
import fr.frostbreker.onetwentyone.compat.model.BlockEntityRendererProvider;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.IRenderTypeBuffer;
import net.minecraft.client.renderer.ItemRenderer;
import net.minecraft.client.renderer.model.ItemCameraTransforms;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.tileentity.TileEntityRenderer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.vector.Vector3f;

/** The item that turns inside a vault that is awake. */
public class VaultRenderer extends TileEntityRenderer<VaultBlockEntity> {
    private final ItemRenderer items;

    public VaultRenderer(BlockEntityRendererProvider.Context context) {
        super(context.getBlockEntityRenderDispatcher());
        this.items = Minecraft.getInstance().getItemRenderer();
    }

    @Override
    public void render(VaultBlockEntity vault, float partialTick, MatrixStack pose, IRenderTypeBuffer buffers, int light, int overlay) {
        ItemStack stack = vault.getDisplayItem();
        if (stack.isEmpty() || vault.getLevel() == null) {
            return;
        }
        pose.pushPose();
        pose.translate(0.5F, 0.4F, 0.5F);
        pose.mulPose(Vector3f.YP.rotationDegrees(vault.getSpin(partialTick)));
        this.items.renderStatic(stack, ItemCameraTransforms.TransformType.GROUND, light, OverlayTexture.NO_OVERLAY, pose, buffers);
        pose.popPose();
    }
}
