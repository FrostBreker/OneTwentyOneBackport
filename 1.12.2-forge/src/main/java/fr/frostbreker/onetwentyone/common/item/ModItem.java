package fr.frostbreker.onetwentyone.common.item;

import fr.frostbreker.onetwentyone.common.compat.ItemProps;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.item.EnumRarity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

/** An item described by {@link ItemProps}. */
public class ModItem extends Item {
    protected final ItemProps props;

    public ModItem(ItemProps props) {
        this.props = props;
        props.apply(this);
    }

    @Override
    public EnumRarity getRarity(ItemStack stack) {
        return this.props.rarity;
    }

    @Override
    public boolean onEntityItemUpdate(EntityItem entity) {
        this.props.protect(entity);
        return false;
    }
}
