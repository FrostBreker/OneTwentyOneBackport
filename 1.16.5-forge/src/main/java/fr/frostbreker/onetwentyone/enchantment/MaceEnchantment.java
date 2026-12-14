package fr.frostbreker.onetwentyone.enchantment;

import fr.frostbreker.onetwentyone.item.MaceItem;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentType;
import net.minecraft.inventory.EquipmentSlotType;

public class MaceEnchantment extends Enchantment {
    public static final EnchantmentType MACE_CATEGORY =
            EnchantmentType.create("onetwentyone_mace", item -> item instanceof MaceItem);

    private final int maxLevel;
    private final boolean treasureOnly;

    public MaceEnchantment(Rarity rarity, int maxLevel, boolean treasureOnly) {
        super(rarity, MACE_CATEGORY, new EquipmentSlotType[]{EquipmentSlotType.MAINHAND});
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
