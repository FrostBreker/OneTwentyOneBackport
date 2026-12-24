package fr.frostbreker.onetwentyone.mixin;

import fr.frostbreker.onetwentyone.wolf.WolfExtras;
import fr.frostbreker.onetwentyone.wolf.WolfVariant;
import net.minecraft.client.renderer.entity.WolfRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.animal.Wolf;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(WolfRenderer.class)
public abstract class WolfRendererMixin {
    @Inject(method = "getTextureLocation(Lnet/minecraft/world/entity/animal/Wolf;)Lnet/minecraft/resources/ResourceLocation;", at = @At("HEAD"), cancellable = true)
    private void onetwentyone$coat(Wolf wolf, CallbackInfoReturnable<ResourceLocation> info) {
        WolfVariant variant = WolfExtras.variant(wolf);
        if (variant != WolfVariant.PALE) {
            info.setReturnValue(variant.texture(wolf.isTame(), wolf.isAngry()));
        }
    }
}
