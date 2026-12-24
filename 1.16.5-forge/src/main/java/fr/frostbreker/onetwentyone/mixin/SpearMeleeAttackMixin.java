package fr.frostbreker.onetwentyone.mixin;

import fr.frostbreker.onetwentyone.mounts.spear.SpearItem;
import net.minecraft.entity.MobEntity;
import net.minecraft.entity.ai.brain.task.AttackTargetTask;
import net.minecraft.entity.monster.piglin.PiglinEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** A piglin with a spear charges: it does not hit with it like with a sword. */
@Mixin(AttackTargetTask.class)
public abstract class SpearMeleeAttackMixin {
    @Inject(method = "isHoldingUsableProjectileWeapon", at = @At("HEAD"), cancellable = true)
    private void onetwentyone$chargeOnly(MobEntity mob, CallbackInfoReturnable<Boolean> info) {
        if (mob instanceof PiglinEntity && mob.getMainHandItem().getItem() instanceof SpearItem) {
            info.setReturnValue(true);
        }
    }
}
