package fr.frostbreker.onetwentyone.mixin;

import fr.frostbreker.onetwentyone.mounts.MountsOfMayhem;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** The breath of the nautilus keeps the air as it is under water. It does not give any back. */
@Mixin(LivingEntity.class)
public abstract class LivingEntityBreathMixin {
    @Inject(method = "decreaseAirSupply", at = @At("HEAD"), cancellable = true)
    private void onetwentyone$keepAir(int air, CallbackInfoReturnable<Integer> callback) {
        if (((LivingEntity) (Object) this).hasEffect(MountsOfMayhem.BREATH_OF_THE_NAUTILUS.get())) {
            callback.setReturnValue(air);
        }
    }
}
