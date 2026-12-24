package fr.frostbreker.onetwentyone.mixin;

import fr.frostbreker.onetwentyone.omen.RaidOmen;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.raid.Raid;
import net.minecraft.world.raid.RaidManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(RaidManager.class)
public abstract class RaidsMixin {
    @Inject(method = "createOrExtendRaid", at = @At("HEAD"), cancellable = true)
    private void onetwentyone$warnFirst(ServerPlayerEntity player, CallbackInfoReturnable<Raid> result) {
        if (!player.isSpectator() && RaidOmen.delay(player)) {
            result.setReturnValue(null);
        }
    }

    @Redirect(method = "createOrExtendRaid", at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/player/ServerPlayerEntity;blockPosition()Lnet/minecraft/util/math/BlockPos;"))
    private BlockPos onetwentyone$raidPlace(ServerPlayerEntity player) {
        BlockPos place = RaidOmen.raidPlace();
        return place != null ? place : player.blockPosition();
    }
}
