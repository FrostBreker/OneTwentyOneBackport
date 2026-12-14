package fr.frostbreker.onetwentyone.item;

import fr.frostbreker.onetwentyone.OneTwentyOneMod;
import net.minecraft.item.Item;

public class ItemSimple121 extends Item {
    public ItemSimple121(String name) {
        this.setRegistryName(OneTwentyOneMod.id(name));
        this.setTranslationKey(OneTwentyOneMod.MOD_ID + "." + name);
        this.setCreativeTab(OneTwentyOneMod.TAB);
    }
}
