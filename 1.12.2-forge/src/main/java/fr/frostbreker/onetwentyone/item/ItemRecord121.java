package fr.frostbreker.onetwentyone.item;

import fr.frostbreker.onetwentyone.OneTwentyOneMod;
import net.minecraft.item.ItemRecord;
import net.minecraft.util.SoundEvent;

public class ItemRecord121 extends ItemRecord {
    public ItemRecord121(String name, SoundEvent soundIn) {
        super(name, soundIn);
        this.setRegistryName(OneTwentyOneMod.id(name));
        this.setTranslationKey(OneTwentyOneMod.MOD_ID + "." + name);
        this.setCreativeTab(OneTwentyOneMod.TAB);
    }
}
