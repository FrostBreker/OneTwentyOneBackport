package fr.frostbreker.onetwentyone.mounts.spear;

import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentCategory;

/** A stab carries its bearer forward. */
public class LungeEnchantment extends Enchantment {
    public static final EnchantmentCategory SPEAR = EnchantmentCategory.create("onetwentyone_spear", item -> item instanceof SpearItem);

    public LungeEnchantment() {
        super(Rarity.UNCOMMON, SPEAR, new EquipmentSlot[]{EquipmentSlot.MAINHAND});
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
