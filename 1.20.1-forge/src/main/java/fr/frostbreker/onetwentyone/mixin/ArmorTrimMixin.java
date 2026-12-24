package fr.frostbreker.onetwentyone.mixin;

import fr.frostbreker.onetwentyone.copper.CopperArmor;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.armortrim.ArmorTrim;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** A copper trim is darker on copper armor. */
@Mixin(ArmorTrim.class)
public abstract class ArmorTrimMixin {
    @Inject(method = "getColorPaletteSuffix", at = @At("RETURN"), cancellable = true)
    private void onetwentyone$darkerCopper(ArmorMaterial armor, CallbackInfoReturnable<String> info) {
        if (armor == CopperArmor.COPPER && info.getReturnValue().equals("copper")) {
            info.setReturnValue("copper_darker");
        }
    }
}
