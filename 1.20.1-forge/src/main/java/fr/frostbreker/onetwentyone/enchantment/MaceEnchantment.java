package fr.frostbreker.onetwentyone.enchantment;

import fr.frostbreker.onetwentyone.item.MaceItem;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentCategory;

/**
 * Minecraft 1.21 Mace-exclusive enchantments: Density, Breach, Wind Burst.
 */
public class MaceEnchantment extends Enchantment {
    public static final EnchantmentCategory MACE_CATEGORY =
            EnchantmentCategory.create("onetwentyone_mace", item -> item instanceof MaceItem);

    private final int maxLevel;
    private final boolean treasureOnly;

    public MaceEnchantment(Rarity rarity, int maxLevel, boolean treasureOnly) {
        super(rarity, MACE_CATEGORY, new EquipmentSlot[]{EquipmentSlot.MAINHAND});
        this.maxLevel = maxLevel;
        this.treasureOnly = treasureOnly;
    }

    @Override
    public int getMaxLevel() {
        return this.maxLevel;
    }

    @Override
    public boolean isTreasureOnly() {
        return this.treasureOnly;
    }

    @Override
    public boolean isTradeable() {
        return !this.treasureOnly;
    }
}
