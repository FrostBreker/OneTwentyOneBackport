package fr.frostbreker.onetwentyone.mounts;

import fr.frostbreker.onetwentyone.OneTwentyOneMod;
import fr.frostbreker.onetwentyone.common.compat.ItemProps;
import fr.frostbreker.onetwentyone.common.item.ModHorseArmor;

/** Its protection is in the armor type of the horse; {@link MountEvents} adds the toughness and the steadiness. */
public class NetheriteHorseArmorItem extends ModHorseArmor {
    public NetheriteHorseArmorItem(ItemProps properties) {
        super("netherite", OneTwentyOneMod.MOD_ID + ":textures/entity/horse/armor/horse_armor_netherite.png", 19, properties);
    }
}
