package fr.frostbreker.onetwentyone.mixin;

import fr.frostbreker.onetwentyone.mounts.spear.SpearItem;
import net.minecraft.client.entity.player.ClientPlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** A lowered spear does not slow its bearer, who can also sprint. */
@Mixin(ClientPlayerEntity.class)
public abstract class SpearPlayerMixin {
    @Redirect(method = "aiStep", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/entity/player/ClientPlayerEntity;isUsingItem()Z"))
    private boolean onetwentyone$runWithSpear(ClientPlayerEntity player) {
        return player.isUsingItem() && !(player.getUseItem().getItem() instanceof SpearItem);
    }
}
