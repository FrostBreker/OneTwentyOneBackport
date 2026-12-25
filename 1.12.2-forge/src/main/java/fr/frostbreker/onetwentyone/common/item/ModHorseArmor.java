package fr.frostbreker.onetwentyone.common.item;

import fr.frostbreker.onetwentyone.common.compat.ItemProps;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.passive.HorseArmorType;
import net.minecraft.item.ItemStack;
import net.minecraftforge.common.util.EnumHelper;

import java.util.Locale;

/** Horse armor of the mod. */
public class ModHorseArmor extends ModItem {
    private final HorseArmorType type;

    public ModHorseArmor(String name, String texture, int protection, ItemProps props) {
        super(props.stacksTo(1));
        this.type = EnumHelper.addHorseArmor("ONETWENTYONE_" + name.toUpperCase(Locale.ROOT), texture, protection);
    }

    @Override
    public HorseArmorType getHorseArmorType(ItemStack stack) {
        return this.type;
    }

    @Override
    public String getHorseArmorTexture(EntityLiving wearer, ItemStack stack) {
        return this.type.getTextureName();
    }
}
