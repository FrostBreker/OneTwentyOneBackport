package fr.frostbreker.onetwentyone.mixin;

import fr.frostbreker.frostbackport.api.BackportCapabilities;
import net.minecraft.world.entity.raid.Raider;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** The captain of a patrol gives no omen of its own any more. EffectEvents makes it leave a bottle. */
@Mixin(Raider.class)
public abstract class RaiderMixin {
    @Redirect(method = "die", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;isEmpty()Z"))
    private boolean onetwentyone$noOmen(ItemStack banner) {
        return BackportCapabilities.isFeatureEnabled("onetwentyone:trial_chambers") || banner.isEmpty();
    }
}
