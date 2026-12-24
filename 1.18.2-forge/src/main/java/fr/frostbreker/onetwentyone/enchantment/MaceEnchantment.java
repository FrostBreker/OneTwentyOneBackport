package fr.frostbreker.onetwentyone.enchantment;

import fr.frostbreker.onetwentyone.item.MaceItem;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.enchantment.DamageEnchantment;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentCategory;
import net.minecraft.world.item.enchantment.TridentImpalerEnchantment;

/** Density, Breach and Wind Burst. The first two exclude each other and the other damage enchantments. */
public class MaceEnchantment extends Enchantment {
    public static final EnchantmentCategory MACE_CATEGORY = EnchantmentCategory.create("onetwentyone_mace", item -> item instanceof MaceItem);

    private final int maxLevel;
    private final int minCost;
    private final int costPerLevel;
    private final boolean windBurst;

    public MaceEnchantment(Rarity rarity, int maxLevel, int minCost, int costPerLevel, boolean windBurst) {
        super(rarity, MACE_CATEGORY, new EquipmentSlot[]{EquipmentSlot.MAINHAND});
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
        return super.checkCompatibility(other) && (this.windBurst || !(other instanceof DamageEnchantment || other instanceof TridentImpalerEnchantment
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
