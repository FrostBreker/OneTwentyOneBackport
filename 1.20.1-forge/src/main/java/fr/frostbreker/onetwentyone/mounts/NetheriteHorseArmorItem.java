package fr.frostbreker.onetwentyone.mounts;

import com.google.common.collect.Multimap;
import fr.frostbreker.onetwentyone.OneTwentyOneMod;
import fr.frostbreker.onetwentyone.mounts.nautilus.NautilusArmorItem;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.item.HorseArmorItem;

/** The horse itself reads the protection of its armor; the toughness and the steadiness come from here. */
public class NetheriteHorseArmorItem extends HorseArmorItem {
    private final Multimap<Attribute, AttributeModifier> modifiers = NautilusArmorItem.modifiers(0.0D, 3.0D, 0.1D);

    public NetheriteHorseArmorItem(Properties properties) {
        super(19, OneTwentyOneMod.id("textures/entity/horse/armor/horse_armor_netherite.png"), properties);
    }

    @Override
    public Multimap<Attribute, AttributeModifier> getDefaultAttributeModifiers(EquipmentSlot slot) {
        return slot == EquipmentSlot.CHEST ? this.modifiers : super.getDefaultAttributeModifiers(slot);
    }
}
