package fr.frostbreker.onetwentyone.mixin;

import fr.frostbreker.onetwentyone.omen.RaidOmen;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.raid.Raid;
import net.minecraft.world.entity.raid.Raids;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Raids.class)
public abstract class RaidsMixin {
    @Inject(method = "createOrExtendRaid", at = @At("HEAD"), cancellable = true)
    private void onetwentyone$warnFirst(ServerPlayer player, CallbackInfoReturnable<Raid> result) {
        if (!player.isSpectator() && RaidOmen.delay(player)) {
            result.setReturnValue(null);
        }
    }

    @Redirect(method = "createOrExtendRaid", at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ServerPlayer;blockPosition()Lnet/minecraft/core/BlockPos;"))
    private BlockPos onetwentyone$raidPlace(ServerPlayer player) {
        BlockPos place = RaidOmen.raidPlace();
        return place != null ? place : player.blockPosition();
    }
}
