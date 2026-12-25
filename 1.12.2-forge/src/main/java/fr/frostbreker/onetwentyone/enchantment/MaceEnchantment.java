package fr.frostbreker.onetwentyone.enchantment;

import fr.frostbreker.onetwentyone.item.MaceItem;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentDamage;
import net.minecraft.enchantment.EnumEnchantmentType;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraftforge.common.util.EnumHelper;

/** Density, Breach and Wind Burst. The first two exclude each other and the other damage enchantments. */
public class MaceEnchantment extends Enchantment {
    public static final EnumEnchantmentType MACE_CATEGORY = EnumHelper.addEnchantmentType("onetwentyone_mace", item -> item instanceof MaceItem);

    private final int maxLevel;
    private final int minCost;
    private final int costPerLevel;
    private final boolean windBurst;

    public MaceEnchantment(Rarity rarity, int maxLevel, int minCost, int costPerLevel, boolean windBurst) {
        super(rarity, MACE_CATEGORY, new EntityEquipmentSlot[]{EntityEquipmentSlot.MAINHAND});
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
    public int getMinEnchantability(int level) {
        return this.minCost + this.costPerLevel * (level - 1);
    }

    @Override
    public int getMaxEnchantability(int level) {
        return this.getMinEnchantability(level) + (this.minCost < 10 ? 20 : 50);
    }

    @Override
    protected boolean canApplyTogether(Enchantment other) {
        return super.canApplyTogether(other) && (this.windBurst || !(other instanceof EnchantmentDamage
                || other instanceof MaceEnchantment mace && !mace.windBurst));
    }

    /** Wind Burst comes only from the ominous vaults. */
    @Override
    public boolean isTreasureEnchantment() {
        return this.windBurst;
    }

}
