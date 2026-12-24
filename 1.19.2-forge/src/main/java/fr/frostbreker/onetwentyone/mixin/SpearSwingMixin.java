package fr.frostbreker.onetwentyone.mixin;

import fr.frostbreker.onetwentyone.mounts.spear.SpearItem;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** The stab of a spear lasts as long as the rest it asks for. */
@Mixin(LivingEntity.class)
public abstract class SpearSwingMixin {
    @Shadow
    public abstract ItemStack getMainHandItem();

    @Inject(method = "getCurrentSwingDuration", at = @At("RETURN"), cancellable = true)
    private void onetwentyone$swingSlowly(CallbackInfoReturnable<Integer> info) {
        if (this.getMainHandItem().getItem() instanceof SpearItem spear) {
            info.setReturnValue(info.getReturnValue() - 6 + spear.getCharge().attackTicks());
        }
    }
}
