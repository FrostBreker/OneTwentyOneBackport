package fr.frostbreker.onetwentyone.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import fr.frostbreker.onetwentyone.leash.client.RopeRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MobRenderer.class)
public abstract class MobRendererMixin {
    @Inject(method = "renderLeash", at = @At("HEAD"), cancellable = true)
    private void onetwentyone$renderRopes(Mob mob, float partialTick, PoseStack pose, MultiBufferSource buffers, Entity holder, CallbackInfo info) {
        RopeRenderer.render(mob, holder, partialTick, pose, buffers);
        info.cancel();
    }
}
