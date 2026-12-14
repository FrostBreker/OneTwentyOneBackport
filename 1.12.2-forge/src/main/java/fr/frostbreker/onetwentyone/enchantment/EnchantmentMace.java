package fr.frostbreker.onetwentyone.enchantment;

import fr.frostbreker.onetwentyone.OneTwentyOneMod;
import fr.frostbreker.onetwentyone.item.ItemMace;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnumEnchantmentType;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.item.ItemStack;

public class EnchantmentMace extends Enchantment {
    private final int maxLevel;
    private final boolean treasure;

    public EnchantmentMace(String name, Rarity rarity, int maxLevel, boolean treasure) {
        super(rarity, EnumEnchantmentType.WEAPON, new EntityEquipmentSlot[]{EntityEquipmentSlot.MAINHAND});
        this.maxLevel = maxLevel;
        this.treasure = treasure;
        this.setRegistryName(OneTwentyOneMod.id(name));
        this.setName(OneTwentyOneMod.MOD_ID + "." + name);
    }

    @Override public int getMaxLevel() { return this.maxLevel; }
    @Override public boolean isTreasureEnchantment() { return this.treasure; }
    @Override public boolean canApply(ItemStack stack) { return stack.getItem() instanceof ItemMace; }
    @Override public boolean canApplyAtEnchantingTable(ItemStack stack) { return !this.treasure && stack.getItem() instanceof ItemMace; }
}
