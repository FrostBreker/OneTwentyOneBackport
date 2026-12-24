package fr.frostbreker.onetwentyone.mounts.spear;

import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentType;
import net.minecraft.inventory.EquipmentSlotType;

/** A stab carries its bearer forward. */
public class LungeEnchantment extends Enchantment {
    public static final EnchantmentType SPEAR = EnchantmentType.create("onetwentyone_spear", item -> item instanceof SpearItem);

    public LungeEnchantment() {
        super(Rarity.UNCOMMON, SPEAR, new EquipmentSlotType[]{EquipmentSlotType.MAINHAND});
    }

    @Override
    public int getMaxLevel() {
        return 3;
    }

    @Override
    public int getMinCost(int level) {
        return 5 + 8 * (level - 1);
    }

    @Override
    public int getMaxCost(int level) {
        return this.getMinCost(level) + 20;
    }
}
