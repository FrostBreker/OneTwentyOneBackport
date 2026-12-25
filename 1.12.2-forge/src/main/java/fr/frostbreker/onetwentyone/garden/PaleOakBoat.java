package fr.frostbreker.onetwentyone.garden;

import fr.frostbreker.onetwentyone.common.compat.C;
import net.minecraft.entity.item.EntityBoat;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

import javax.annotation.Nullable;

/** Pale oak boat. The list of the boat woods of this version is closed, so it is an entity of its own. */
public class PaleOakBoat extends EntityBoat {
    public PaleOakBoat(World level) {
        super(level);
    }

    @Override
    public Item getItemBoat() {
        return PaleGarden.PALE_OAK_BOAT.get();
    }

    /** A boat that breaks in a fall leaves the planks of its own wood. */
    @Override
    public @Nullable EntityItem entityDropItem(ItemStack stack, float offset) {
        return super.entityDropItem(C.is(stack, Item.getItemFromBlock(Blocks.PLANKS)) ? new ItemStack(PaleGarden.PALE_OAK_PLANKS.get(), stack.getCount()) : stack, offset);
    }
}
