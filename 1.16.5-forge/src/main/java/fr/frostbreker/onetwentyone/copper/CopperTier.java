package fr.frostbreker.onetwentyone.copper;

import fr.frostbreker.onetwentyone.compat.Cliffs;
import net.minecraft.item.IItemTier;
import net.minecraft.item.crafting.Ingredient;

/** Between stone and iron. */
final class CopperTier implements IItemTier {
    @Override
    public int getUses() {
        return 190;
    }

    @Override
    public float getSpeed() {
        return 5.0F;
    }

    @Override
    public float getAttackDamageBonus() {
        return 1.0F;
    }

    @Override
    public int getLevel() {
        return 1;
    }

    @Override
    public int getEnchantmentValue() {
        return 13;
    }

    @Override
    public Ingredient getRepairIngredient() {
        return Ingredient.of(Cliffs.item("copper_ingot"));
    }
}
