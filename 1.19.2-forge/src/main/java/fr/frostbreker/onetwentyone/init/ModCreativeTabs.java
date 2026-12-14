package fr.frostbreker.onetwentyone.init;

import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.eventbus.api.IEventBus;

public final class ModCreativeTabs {
    public static final CreativeModeTab ONE_TWENTY_ONE_TAB = new CreativeModeTab("onetwentyone") {
        @Override
        public ItemStack makeIcon() {
            return new ItemStack(ModItems.MACE.get());
        }
    };

    private ModCreativeTabs() {
    }

    public static void register(IEventBus eventBus) {
        // CreativeModeTab is registered on instantiation in 1.19.2
    }
}
