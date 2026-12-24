package fr.frostbreker.onetwentyone.mounts;

import com.google.common.collect.Multimap;
import fr.frostbreker.onetwentyone.OneTwentyOneMod;
import fr.frostbreker.onetwentyone.mounts.nautilus.NautilusArmorItem;
import net.minecraft.entity.ai.attributes.Attribute;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.inventory.EquipmentSlotType;
import net.minecraft.item.HorseArmorItem;

/** The horse itself reads the protection of its armor; the toughness and the steadiness come from here. */
public class NetheriteHorseArmorItem extends HorseArmorItem {
    private final Multimap<Attribute, AttributeModifier> modifiers = NautilusArmorItem.modifiers(0.0D, 3.0D, 0.1D);

    public NetheriteHorseArmorItem(Properties properties) {
        super(19, OneTwentyOneMod.id("textures/entity/horse/armor/horse_armor_netherite.png"), properties);
    }

    @Override
    public Multimap<Attribute, AttributeModifier> getDefaultAttributeModifiers(EquipmentSlotType slot) {
        return slot == EquipmentSlotType.CHEST ? this.modifiers : super.getDefaultAttributeModifiers(slot);
    }
}
