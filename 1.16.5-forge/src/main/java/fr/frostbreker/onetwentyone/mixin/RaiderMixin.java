package fr.frostbreker.onetwentyone.mixin;

import fr.frostbreker.frostbackport.api.BackportCapabilities;
import net.minecraft.entity.monster.AbstractRaiderEntity;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** The captain of a patrol gives no omen of its own any more. EffectEvents makes it leave a bottle. */
@Mixin(AbstractRaiderEntity.class)
public abstract class RaiderMixin {
    @Redirect(method = "die", at = @At(value = "INVOKE", target = "Lnet/minecraft/item/ItemStack;isEmpty()Z"))
    private boolean onetwentyone$noOmen(ItemStack banner) {
        return BackportCapabilities.isFeatureEnabled("onetwentyone:trial_chambers") || banner.isEmpty();
    }
}
