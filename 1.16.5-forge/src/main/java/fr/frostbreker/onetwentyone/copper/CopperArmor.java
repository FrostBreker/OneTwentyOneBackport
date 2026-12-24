package fr.frostbreker.onetwentyone.copper;

import fr.frostbreker.onetwentyone.compat.Cliffs;
import fr.frostbreker.onetwentyone.init.ModSounds;
import net.minecraft.inventory.EquipmentSlotType;
import net.minecraft.item.IArmorMaterial;
import net.minecraft.item.crafting.Ingredient;
import net.minecraft.util.SoundEvent;

/** Copper armor, between leather and iron. */
public enum CopperArmor implements IArmorMaterial {
    COPPER;

    @Override
    public int getDurabilityForSlot(EquipmentSlotType type) {
        return 11 * switch (type) {
            case HEAD -> 11;
            case CHEST -> 16;
            case LEGS -> 15;
            case FEET -> 13;
            default -> 0;
        };
    }

    @Override
    public int getDefenseForSlot(EquipmentSlotType type) {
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
        return Ingredient.of(Cliffs.item("copper_ingot"));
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
