package fr.frostbreker.onetwentyone.mixin;

import fr.frostbreker.onetwentyone.mounts.spear.SpearItem;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.behavior.MeleeAttack;
import net.minecraft.world.entity.monster.piglin.Piglin;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** A piglin with a spear charges: it does not hit with it like with a sword. */
@Mixin(MeleeAttack.class)
public abstract class SpearMeleeAttackMixin {
    @Inject(method = "isHoldingUsableProjectileWeapon", at = @At("HEAD"), cancellable = true)
    private static void onetwentyone$chargeOnly(Mob mob, CallbackInfoReturnable<Boolean> info) {
        if (mob instanceof Piglin && mob.getMainHandItem().getItem() instanceof SpearItem) {
            info.setReturnValue(true);
        }
    }
}
