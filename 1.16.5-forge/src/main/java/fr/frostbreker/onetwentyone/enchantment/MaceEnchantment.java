package fr.frostbreker.onetwentyone.enchantment;

import fr.frostbreker.onetwentyone.item.MaceItem;
import net.minecraft.enchantment.DamageEnchantment;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentType;
import net.minecraft.enchantment.ImpalingEnchantment;
import net.minecraft.inventory.EquipmentSlotType;

/** Density, Breach and Wind Burst. The first two exclude each other and the other damage enchantments. */
public class MaceEnchantment extends Enchantment {
    public static final EnchantmentType MACE_CATEGORY = EnchantmentType.create("onetwentyone_mace", item -> item instanceof MaceItem);

    private final int maxLevel;
    private final int minCost;
    private final int costPerLevel;
    private final boolean windBurst;

    public MaceEnchantment(Rarity rarity, int maxLevel, int minCost, int costPerLevel, boolean windBurst) {
        super(rarity, MACE_CATEGORY, new EquipmentSlotType[]{EquipmentSlotType.MAINHAND});
        this.maxLevel = maxLevel;
        this.minCost = minCost;
        this.costPerLevel = costPerLevel;
        this.windBurst = windBurst;
    }

    @Override
    public int getMaxLevel() {
        return this.maxLevel;
    }

    @Override
    public int getMinCost(int level) {
        return this.minCost + this.costPerLevel * (level - 1);
    }

    @Override
    public int getMaxCost(int level) {
        return this.getMinCost(level) + (this.minCost < 10 ? 20 : 50);
    }

    @Override
    protected boolean checkCompatibility(Enchantment other) {
        return super.checkCompatibility(other) && (this.windBurst || !(other instanceof DamageEnchantment || other instanceof ImpalingEnchantment
                || other instanceof MaceEnchantment mace && !mace.windBurst));
    }

    /** Wind Burst comes only from the ominous vaults. */
    @Override
    public boolean isTreasureOnly() {
        return this.windBurst;
    }

    @Override
    public boolean isTradeable() {
        return !this.windBurst;
    }

    @Override
    public boolean isDiscoverable() {
        return !this.windBurst;
    }
}
