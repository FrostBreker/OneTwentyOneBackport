package fr.frostbreker.onetwentyone.mounts.spear;

import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnumEnchantmentType;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraftforge.common.util.EnumHelper;

/** A stab carries its bearer forward. */
public class LungeEnchantment extends Enchantment {
    public static final EnumEnchantmentType SPEAR = EnumHelper.addEnchantmentType("ONETWENTYONE_SPEAR", item -> item instanceof SpearItem);

    public LungeEnchantment() {
        super(Enchantment.Rarity.UNCOMMON, SPEAR, new EntityEquipmentSlot[]{EntityEquipmentSlot.MAINHAND});
    }

    @Override
    public int getMaxLevel() {
        return 3;
    }

    @Override
    public int getMinEnchantability(int level) {
        return 5 + 8 * (level - 1);
    }

    @Override
    public int getMaxEnchantability(int level) {
        return this.getMinEnchantability(level) + 20;
    }
}
