package fr.frostbreker.onetwentyone.copper;

import fr.frostbreker.onetwentyone.init.ModSounds;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;

/** Copper armor, between leather and iron. */
public enum CopperArmor implements ArmorMaterial {
    COPPER;

    @Override
    public int getDurabilityForSlot(EquipmentSlot type) {
        return 11 * switch (type) {
            case HEAD -> 11;
            case CHEST -> 16;
            case LEGS -> 15;
            case FEET -> 13;
            default -> 0;
        };
    }

    @Override
    public int getDefenseForSlot(EquipmentSlot type) {
        return switch (type) {
            case HEAD -> 2;
            case CHEST -> 4;
            case LEGS -> 3;
            case FEET -> 1;
            default -> 0;
        };
    }

    @Override
    public int getEnchantmentValue() {
        return 8;
    }

    @Override
    public SoundEvent getEquipSound() {
        return ModSounds.ARMOR_EQUIP_COPPER.get();
    }

    @Override
    public Ingredient getRepairIngredient() {
        return Ingredient.of(Items.COPPER_INGOT);
    }

    @Override
    public String getName() {
        return "onetwentyone:copper";
    }

    @Override
    public float getToughness() {
        return 0.0F;
    }

    @Override
    public float getKnockbackResistance() {
        return 0.0F;
    }
}
