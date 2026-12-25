package fr.frostbreker.onetwentyone.common.item;

import fr.frostbreker.onetwentyone.OneTwentyOneMod;
import net.minecraft.client.resources.I18n;
import net.minecraft.item.EnumRarity;
import net.minecraft.item.ItemRecord;
import net.minecraft.item.ItemStack;
import net.minecraft.util.SoundEvent;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

/** A music disc of the mod. */
public class ModRecord extends ItemRecord {
    private EnumRarity rarity = EnumRarity.RARE;
    private final String key;

    public ModRecord(String name, SoundEvent sound) {
        super(OneTwentyOneMod.MOD_ID + "." + name, sound);
        this.key = "item.onetwentyone.music_disc_" + name + ".desc";
    }

    public ModRecord rarity(EnumRarity value) {
        this.rarity = value;
        return this;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public String getRecordNameLocal() {
        return I18n.format(this.key);
    }

    @Override
    public EnumRarity getRarity(ItemStack stack) {
        return this.rarity;
    }
}
