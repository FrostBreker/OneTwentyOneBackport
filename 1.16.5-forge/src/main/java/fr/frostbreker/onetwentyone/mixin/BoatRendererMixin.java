package fr.frostbreker.onetwentyone.mixin;

import com.mojang.blaze3d.matrix.MatrixStack;
import fr.frostbreker.onetwentyone.compat.model.EntityRendererProvider;
import fr.frostbreker.onetwentyone.leash.Tied;
import fr.frostbreker.onetwentyone.leash.client.RopeRenderer;
import net.minecraft.client.renderer.IRenderTypeBuffer;
import net.minecraft.client.renderer.culling.ClippingHelper;
import net.minecraft.client.renderer.entity.BoatRenderer;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.entity.item.BoatEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(BoatRenderer.class)
public abstract class BoatRendererMixin extends EntityRenderer<BoatEntity> {
    private BoatRendererMixin(EntityRendererProvider.Context context) {
        super(context.getEntityRenderDispatcher());
    }

    @Inject(method = "render(Lnet/minecraft/entity/item/BoatEntity;FFLcom/mojang/blaze3d/matrix/MatrixStack;Lnet/minecraft/client/renderer/IRenderTypeBuffer;I)V", at = @At("TAIL"))
    private void onetwentyone$renderRopes(BoatEntity boat, float yaw, float partialTick, MatrixStack pose, IRenderTypeBuffer buffers, int light, CallbackInfo info) {
        Entity holder = ((Tied) boat).onetwentyone$getHolder();
        if (holder != null) {
            RopeRenderer.render(boat, holder, partialTick, pose, buffers);
        }
    }

    @Override
    public boolean shouldRender(BoatEntity boat, ClippingHelper frustum, double x, double y, double z) {
        return super.shouldRender(boat, frustum, x, y, z) || RopeRenderer.isHolderVisible(boat, frustum);
    }
}
