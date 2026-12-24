package fr.frostbreker.onetwentyone.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import fr.frostbreker.onetwentyone.copper.client.EndFlash;
import net.minecraft.client.renderer.LevelRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LevelRenderer.class)
public abstract class LevelRendererMixin {
    @Inject(method = "renderEndSky", at = @At("TAIL"))
    private void onetwentyone$drawFlash(PoseStack pose, CallbackInfo info) {
        EndFlash.render(pose);
    }
}
