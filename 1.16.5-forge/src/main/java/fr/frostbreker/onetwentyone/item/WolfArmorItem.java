package fr.frostbreker.onetwentyone.item;

import fr.frostbreker.onetwentyone.init.ModItems;
import net.minecraft.item.IDyeableArmorItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

public class WolfArmorItem extends Item implements IDyeableArmorItem {
    public WolfArmorItem(Properties properties) {
        super(properties);
    }

    @Override
    public boolean isValidRepairItem(ItemStack toRepair, ItemStack repair) {
        return repair.getItem() == ModItems.ARMADILLO_SCUTE.get() || super.isValidRepairItem(toRepair, repair);
    }
}
