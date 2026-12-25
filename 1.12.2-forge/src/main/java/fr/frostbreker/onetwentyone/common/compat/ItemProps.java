package fr.frostbreker.onetwentyone.common.compat;

import net.minecraft.entity.item.EntityItem;
import net.minecraft.item.EnumRarity;
import net.minecraft.item.Item;
import net.minecraft.util.DamageSource;

/** The properties of an item, with the names of the later versions. */
public final class ItemProps {
    public int stackSize = 64;
    public int durability;
    public EnumRarity rarity = EnumRarity.COMMON;
    public boolean fireproof;

    public ItemProps stacksTo(int count) {
        this.stackSize = count;
        return this;
    }

    public ItemProps durability(int uses) {
        this.durability = uses;
        this.stackSize = 1;
        return this;
    }

    public ItemProps rarity(EnumRarity value) {
        this.rarity = value;
        return this;
    }

    public ItemProps fireResistant() {
        this.fireproof = true;
        return this;
    }

    /** Copies the values that have public setters. */
    public void apply(Item item) {
        item.setMaxStackSize(this.stackSize);
        if (this.durability > 0) {
            item.setMaxDamage(this.durability);
        }
    }

    /** An item in the world that fire cannot burn, for {@link Item#onEntityItemUpdate}. */
    public void protect(EntityItem entity) {
        if (this.fireproof) {
            entity.setEntityInvulnerable(entity.isInLava() || entity.isBurning() || entity.isEntityInvulnerable(DamageSource.LAVA));
            entity.extinguish();
        }
    }
}
