package fr.frostbreker.onetwentyone.mixin;

import fr.frostbreker.onetwentyone.mounts.client.SpearClient;
import fr.frostbreker.onetwentyone.mounts.spear.SpearItem;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.ItemInHandRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** A spear stays up after a blow. */
@Mixin(ItemInHandRenderer.class)
public abstract class SpearInHandRendererMixin {
    @Redirect(method = "tick", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/LocalPlayer;getAttackStrengthScale(F)F"))
    private float onetwentyone$keepUp(LocalPlayer player, float partialTick) {
        return player.getMainHandItem().getItem() instanceof SpearItem ? SpearClient.swapScale(player) : player.getAttackStrengthScale(partialTick);
    }
}
