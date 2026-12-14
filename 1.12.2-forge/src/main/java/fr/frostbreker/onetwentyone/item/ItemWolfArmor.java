package fr.frostbreker.onetwentyone.item;

import fr.frostbreker.onetwentyone.OneTwentyOneMod;
import fr.frostbreker.onetwentyone.init.ModItems;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

public class ItemWolfArmor extends Item {
    public ItemWolfArmor() {
        this.setRegistryName(OneTwentyOneMod.id("wolf_armor"));
        this.setTranslationKey(OneTwentyOneMod.MOD_ID + ".wolf_armor");
        this.setCreativeTab(OneTwentyOneMod.TAB);
        this.setMaxStackSize(1);
        this.setMaxDamage(64);
    }

    @Override
    public boolean getIsRepairable(ItemStack toRepair, ItemStack repair) {
        return repair.getItem() == ModItems.ARMADILLO_SCUTE || super.getIsRepairable(toRepair, repair);
    }
}
