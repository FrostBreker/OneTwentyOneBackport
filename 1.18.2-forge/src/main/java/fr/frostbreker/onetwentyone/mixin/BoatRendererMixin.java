package fr.frostbreker.onetwentyone.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import fr.frostbreker.onetwentyone.leash.Tied;
import fr.frostbreker.onetwentyone.leash.client.RopeRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.BoatRenderer;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.vehicle.Boat;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(BoatRenderer.class)
public abstract class BoatRendererMixin extends EntityRenderer<Boat> {
    private BoatRendererMixin(EntityRendererProvider.Context context) {
        super(context);
    }

    @Inject(method = "render(Lnet/minecraft/world/entity/vehicle/Boat;FFLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V", at = @At("TAIL"))
    private void onetwentyone$renderRopes(Boat boat, float yaw, float partialTick, PoseStack pose, MultiBufferSource buffers, int light, CallbackInfo info) {
        Entity holder = ((Tied) boat).onetwentyone$getHolder();
        if (holder != null) {
            RopeRenderer.render(boat, holder, partialTick, pose, buffers);
        }
    }

    @Override
    public boolean shouldRender(Boat boat, Frustum frustum, double x, double y, double z) {
        return super.shouldRender(boat, frustum, x, y, z) || RopeRenderer.isHolderVisible(boat, frustum);
    }
}
