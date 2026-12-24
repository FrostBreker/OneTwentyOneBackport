package fr.frostbreker.onetwentyone.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Vector3f;
import fr.frostbreker.onetwentyone.block.entity.VaultBlockEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.block.model.ItemTransforms;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.item.ItemStack;

/** The item that turns inside a vault that is awake. */
public class VaultRenderer implements BlockEntityRenderer<VaultBlockEntity> {
    private final ItemRenderer items;

    public VaultRenderer(BlockEntityRendererProvider.Context context) {
        this.items = Minecraft.getInstance().getItemRenderer();
    }

    @Override
    public void render(VaultBlockEntity vault, float partialTick, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        ItemStack stack = vault.getDisplayItem();
        if (stack.isEmpty() || vault.getLevel() == null) {
            return;
        }
        pose.pushPose();
        pose.translate(0.5F, 0.4F, 0.5F);
        pose.mulPose(Vector3f.YP.rotationDegrees(vault.getSpin(partialTick)));
        this.items.renderStatic(stack, ItemTransforms.TransformType.GROUND, light, OverlayTexture.NO_OVERLAY, pose, buffers, 0);
        pose.popPose();
    }
}
