package fr.frostbreker.onetwentyone.mixin;

import fr.frostbreker.onetwentyone.mounts.spear.SpearItem;
import net.minecraft.client.player.LocalPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** A lowered spear does not slow its bearer, who can also sprint. */
@Mixin(LocalPlayer.class)
public abstract class SpearPlayerMixin {
    @Redirect(method = {"aiStep", "canStartSprinting"}, at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/LocalPlayer;isUsingItem()Z"))
    private boolean onetwentyone$runWithSpear(LocalPlayer player) {
        return player.isUsingItem() && !(player.getUseItem().getItem() instanceof SpearItem);
    }
}
