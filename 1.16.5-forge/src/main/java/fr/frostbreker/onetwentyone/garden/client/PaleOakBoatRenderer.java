package fr.frostbreker.onetwentyone.garden.client;

import com.mojang.blaze3d.matrix.MatrixStack;
import com.mojang.blaze3d.vertex.IVertexBuilder;
import fr.frostbreker.onetwentyone.OneTwentyOneMod;
import fr.frostbreker.onetwentyone.compat.model.EntityRendererProvider;
import net.minecraft.client.renderer.IRenderTypeBuffer;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.BoatRenderer;
import net.minecraft.client.renderer.model.ModelRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.entity.item.BoatEntity;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.vector.Quaternion;
import net.minecraft.util.math.vector.Vector3f;

/** Pale oak boat; the chest of the chest boat is drawn on top of the vanilla boat model. */
public class PaleOakBoatRenderer extends BoatRenderer {
    private static final ResourceLocation BOAT = OneTwentyOneMod.id("textures/entity/boat/pale_oak.png");
    private static final ResourceLocation CHEST_BOAT = OneTwentyOneMod.id("textures/entity/chest_boat/pale_oak.png");
    private final ModelRenderer[] chest;

    public PaleOakBoatRenderer(EntityRendererProvider.Context context, boolean hasChest) {
        super(context.getEntityRenderDispatcher());
        this.chest = !hasChest ? new ModelRenderer[0] : new ModelRenderer[]{
                part(0, 76, 12, 8, 12, -2.0F, -5.0F, -6.0F),
                part(0, 59, 12, 4, 12, -2.0F, -9.0F, -6.0F),
                part(0, 59, 2, 4, 1, -1.0F, -6.0F, -1.0F)
        };
    }

    private static ModelRenderer part(int u, int v, int width, int height, int depth, float x, float y, float z) {
        ModelRenderer part = new ModelRenderer(128, 128, u, v);
        part.addBox(0.0F, 0.0F, 0.0F, width, height, depth);
        part.setPos(x, y, z);
        part.yRot = (float) -Math.PI / 2.0F;
        return part;
    }

    @Override
    public void render(BoatEntity boat, float yaw, float partialTicks, MatrixStack stack, IRenderTypeBuffer buffers, int light) {
        super.render(boat, yaw, partialTicks, stack, buffers, light);
        if (this.chest.length == 0) {
            return;
        }
        // Same transformations as BoatRenderer.render, which has already popped its own.
        stack.pushPose();
        stack.translate(0.0D, 0.375D, 0.0D);
        stack.mulPose(Vector3f.YP.rotationDegrees(180.0F - yaw));
        float hurt = boat.getHurtTime() - partialTicks;
        float damage = Math.max(boat.getDamage() - partialTicks, 0.0F);
        if (hurt > 0.0F) {
            stack.mulPose(Vector3f.XP.rotationDegrees(MathHelper.sin(hurt) * hurt * damage / 10.0F * boat.getHurtDir()));
        }
        float bubble = boat.getBubbleAngle(partialTicks);
        if (!MathHelper.equal(bubble, 0.0F)) {
            stack.mulPose(new Quaternion(new Vector3f(1.0F, 0.0F, 1.0F), bubble, true));
        }
        stack.scale(-1.0F, -1.0F, 1.0F);
        stack.mulPose(Vector3f.YP.rotationDegrees(90.0F));
        // The chest is in the lower half of the 128x128 chest boat texture.
        IVertexBuilder buffer = buffers.getBuffer(RenderType.entityCutoutNoCull(CHEST_BOAT));
        for (ModelRenderer part : this.chest) {
            part.render(stack, buffer, light, OverlayTexture.NO_OVERLAY);
        }
        stack.popPose();
    }

    /** The hull always uses the 128x64 texture of the plain boat. */
    @Override
    public ResourceLocation getTextureLocation(BoatEntity boat) {
        return BOAT;
    }
}
