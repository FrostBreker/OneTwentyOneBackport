package fr.frostbreker.onetwentyone.copper;

import fr.frostbreker.onetwentyone.init.ModSounds;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;

/** Copper armor, between leather and iron. */
public enum CopperArmor implements ArmorMaterial {
    COPPER;

    @Override
    public int getDurabilityForType(ArmorItem.Type type) {
        return 11 * switch (type) {
            case HELMET -> 11;
            case CHESTPLATE -> 16;
            case LEGGINGS -> 15;
            case BOOTS -> 13;
        };
    }

    @Override
    public int getDefenseForType(ArmorItem.Type type) {
        return switch (type) {
            case HELMET -> 2;
            case CHESTPLATE -> 4;
            case LEGGINGS -> 3;
            case BOOTS -> 1;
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
