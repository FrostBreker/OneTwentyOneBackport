package fr.frostbreker.onetwentyone.mixin;

import fr.frostbreker.onetwentyone.item.MaceItem;
import net.minecraft.enchantment.DamageEnchantment;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** An anvil can put Smite and Bane of Arthropods on a mace, but not Sharpness. */
@Mixin(DamageEnchantment.class)
public abstract class DamageEnchantmentMixin {
    @Shadow
    @Final
    public int type;

    @Inject(method = "canEnchant", at = @At("HEAD"), cancellable = true)
    private void onetwentyone$mace(ItemStack stack, CallbackInfoReturnable<Boolean> result) {
        if (this.type != 0 && stack.getItem() instanceof MaceItem) {
            result.setReturnValue(true);
        }
    }
}
