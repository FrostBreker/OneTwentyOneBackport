package fr.frostbreker.onetwentyone.init;

import net.minecraft.item.ItemGroup;
import net.minecraft.item.ItemStack;

public final class ModCreativeTabs {
    public static final ItemGroup ONE_TWENTY_ONE_TAB = new ItemGroup("onetwentyone") {
        @Override
        public ItemStack makeIcon() {
            return new ItemStack(ModItems.MACE.get());
        }
    };

    private ModCreativeTabs() {
    }
}
