package fr.frostbreker.onetwentyone.mixin;

import fr.frostbreker.onetwentyone.leash.Leashes;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.LeadItem;
import net.minecraft.util.ActionResultType;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Boats can be tied to fences too. */
@Mixin(LeadItem.class)
public abstract class LeadItemMixin {
    @Inject(method = "bindPlayerMobs", at = @At("HEAD"), cancellable = true)
    private static void onetwentyone$tieToFence(PlayerEntity player, World level, BlockPos pos, CallbackInfoReturnable<ActionResultType> info) {
        info.setReturnValue(Leashes.tieToFence(player, level, pos));
    }
}
