package fr.frostbreker.onetwentyone.item;

import fr.frostbreker.onetwentyone.init.ModItems;
import net.minecraft.world.item.DyeableLeatherItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/**
 * Minecraft 1.21 Wolf Armor: dyeable protective armor equipped onto tamed wolves, repairable with Armadillo Scutes.
 */
public class WolfArmorItem extends Item implements DyeableLeatherItem {
    public WolfArmorItem(Properties properties) {
        super(properties);
    }

    @Override
    public boolean isValidRepairItem(ItemStack toRepair, ItemStack repair) {
        return repair.is(ModItems.ARMADILLO_SCUTE.get()) || super.isValidRepairItem(toRepair, repair);
    }
}
