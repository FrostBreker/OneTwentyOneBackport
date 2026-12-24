package fr.frostbreker.onetwentyone.mixin;

import fr.frostbreker.onetwentyone.rule.WorldRules;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** How long a portal takes is a game rule. */
@Mixin(Player.class)
public abstract class PlayerMixin {
    @Inject(method = "getPortalWaitTime", at = @At("HEAD"), cancellable = true)
    private void onetwentyone$portalDelay(CallbackInfoReturnable<Integer> callback) {
        Player player = (Player) (Object) this;
        callback.setReturnValue(WorldRules.portalDelay(player.level(), player.getAbilities().invulnerable));
    }
}
