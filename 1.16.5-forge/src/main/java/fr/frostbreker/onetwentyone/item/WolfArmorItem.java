package fr.frostbreker.onetwentyone.item;

import fr.frostbreker.onetwentyone.init.ModItems;
import fr.frostbreker.onetwentyone.util.Later;
import net.minecraft.item.IDyeableArmorItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

/**
 * Minecraft 1.21 Wolf Armor: dyeable protective armor equipped onto tamed wolves, repairable with Armadillo Scutes.
 */
public class WolfArmorItem extends Item implements IDyeableArmorItem {
    public WolfArmorItem(Properties properties) {
        super(properties);
    }

    @Override
    public boolean isValidRepairItem(ItemStack toRepair, ItemStack repair) {
        return Later.is(repair, ModItems.ARMADILLO_SCUTE.get()) || super.isValidRepairItem(toRepair, repair);
    }
}
