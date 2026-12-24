package fr.frostbreker.onetwentyone.mixin;

import fr.frostbreker.frostbackport.api.BackportCapabilities;
import fr.frostbreker.onetwentyone.copper.CopperAge;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.Item;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.Redirect;

/** Copper armor on monsters, with the chances of 1.21.9. */
@Mixin(Mob.class)
public abstract class MobEquipmentMixin {
    @Shadow
    public static Item getEquipmentForSlot(EquipmentSlot slot, int quality) {
        throw new AssertionError();
    }

    @ModifyConstant(method = "populateDefaultEquipmentSlots", constant = @Constant(intValue = 2, ordinal = 0))
    private int onetwentyone$startQuality(int bound) {
        return BackportCapabilities.isFeatureEnabled(CopperAge.FEATURE) ? 3 : bound;
    }

    @ModifyConstant(method = "populateDefaultEquipmentSlots", constant = @Constant(floatValue = 0.095F))
    private float onetwentyone$betterChance(float chance) {
        return BackportCapabilities.isFeatureEnabled(CopperAge.FEATURE) ? 0.1087F : chance;
    }

    @Redirect(method = "populateDefaultEquipmentSlots", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Mob;getEquipmentForSlot(Lnet/minecraft/world/entity/EquipmentSlot;I)Lnet/minecraft/world/item/Item;"))
    private Item onetwentyone$copperArmor(EquipmentSlot slot, int quality) {
        if (!BackportCapabilities.isFeatureEnabled(CopperAge.FEATURE)) {
            return getEquipmentForSlot(slot, quality);
        }
        return quality == 1 ? CopperAge.armorFor(slot) : getEquipmentForSlot(slot, Math.max(quality - 1, 0));
    }
}
