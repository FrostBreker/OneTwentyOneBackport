package fr.frostbreker.onetwentyone.mixin;

import fr.frostbreker.onetwentyone.copper.client.EndFlash;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.texture.NativeImage;
import net.minecraft.util.math.vector.Vector3f;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** A flash lights up the land of the End. */
@Mixin(LightTexture.class)
public abstract class LightTextureMixin {
    @Shadow
    @Final
    private NativeImage lightPixels;

    @Inject(method = "updateLightTexture", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/texture/DynamicTexture;upload()V"))
    private void onetwentyone$flash(float partialTick, CallbackInfo info) {
        if (Minecraft.getInstance().level == null || Minecraft.getInstance().level.dimension() != World.END || EndFlash.getIntensity(partialTick) <= 0.0F) {
            return;
        }
        for (int x = 0; x < 16; x++) {
            for (int y = 0; y < 16; y++) {
                int pixel = this.lightPixels.getPixelRGBA(x, y);
                Vector3f color = new Vector3f((pixel & 255) / 255.0F, (pixel >> 8 & 255) / 255.0F, (pixel >> 16 & 255) / 255.0F);
                EndFlash.brighten(partialTick, color);
                this.lightPixels.setPixelRGBA(x, y, 0xFF000000 | (int) (color.z() * 255.0F) << 16 | (int) (color.y() * 255.0F) << 8 | (int) (color.x() * 255.0F));
            }
        }
    }
}
