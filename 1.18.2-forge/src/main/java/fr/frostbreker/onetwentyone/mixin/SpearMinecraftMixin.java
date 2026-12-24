package fr.frostbreker.onetwentyone.mixin;

import fr.frostbreker.onetwentyone.mounts.client.SpearClient;
import fr.frostbreker.onetwentyone.mounts.spear.SpearItem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** A click with a spear stabs, whatever stands under the crosshair, and never digs. */
@Mixin(Minecraft.class)
public abstract class SpearMinecraftMixin {
    @Shadow
    public LocalPlayer player;
    @Shadow
    protected int missTime;

    @Inject(method = "startAttack", at = @At("HEAD"), cancellable = true)
    private void onetwentyone$stab(CallbackInfoReturnable<Boolean> info) {
        if (this.player.getMainHandItem().getItem() instanceof SpearItem && !this.player.isSpectator()) {
            info.setReturnValue(this.missTime <= 0 && SpearClient.stab(this.player));
        }
    }

    @Inject(method = "continueAttack", at = @At("HEAD"), cancellable = true)
    private void onetwentyone$neverDig(boolean pressed, CallbackInfo info) {
        if (this.player.getMainHandItem().getItem() instanceof SpearItem) {
            if (!pressed) {
                this.missTime = 0;
            }
            info.cancel();
        }
    }
}
