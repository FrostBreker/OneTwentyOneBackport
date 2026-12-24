package fr.frostbreker.onetwentyone.mixin;

import fr.frostbreker.onetwentyone.leash.Leashes;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.LeadItem;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Boats can be tied to fences too. */
@Mixin(LeadItem.class)
public abstract class LeadItemMixin {
    @Inject(method = "bindPlayerMobs", at = @At("HEAD"), cancellable = true)
    private static void onetwentyone$tieToFence(Player player, Level level, BlockPos pos, CallbackInfoReturnable<InteractionResult> info) {
        info.setReturnValue(Leashes.tieToFence(player, level, pos));
    }
}
