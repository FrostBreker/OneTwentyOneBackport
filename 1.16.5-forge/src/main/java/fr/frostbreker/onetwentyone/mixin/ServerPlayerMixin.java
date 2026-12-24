package fr.frostbreker.onetwentyone.mixin;

import fr.frostbreker.onetwentyone.rule.WorldRules;
import net.minecraft.entity.player.ServerPlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ServerPlayerEntity.class)
public abstract class ServerPlayerMixin {
    @Inject(method = "isPvpAllowed", at = @At("HEAD"), cancellable = true)
    private void onetwentyone$pvpRule(CallbackInfoReturnable<Boolean> callback) {
        if (!WorldRules.allows(((ServerPlayerEntity) (Object) this).level, WorldRules.PVP)) {
            callback.setReturnValue(false);
        }
    }
}
