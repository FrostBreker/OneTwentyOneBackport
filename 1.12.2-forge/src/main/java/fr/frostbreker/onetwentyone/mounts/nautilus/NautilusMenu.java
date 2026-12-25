package fr.frostbreker.onetwentyone.mounts.nautilus;

import fr.frostbreker.onetwentyone.util.Later;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.init.Items;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.InventoryBasic;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;

/** The saddle and the armor of a nautilus. */
public class NautilusMenu extends Container {
    private final AbstractNautilus nautilus;
    private final IInventory equipment;

    public NautilusMenu(InventoryPlayer bag, AbstractNautilus nautilus) {
        this.nautilus = nautilus;
        this.equipment = bag.player.world.isRemote ? new InventoryBasic("nautilus", false, 2) : nautilus.inventory;
        this.addSlotToContainer(new Slot(this.equipment, AbstractNautilus.SADDLE_SLOT, 8, 18) {
            @Override
            public boolean isItemValid(ItemStack stack) {
                return Later.is(stack, Items.SADDLE) && !this.getHasStack();
            }
        });
        this.addSlotToContainer(new Slot(this.equipment, AbstractNautilus.ARMOR_SLOT, 8, 36) {
            @Override
            public boolean isItemValid(ItemStack stack) {
                return stack.getItem() instanceof NautilusArmorItem;
            }

            @Override
            public int getSlotStackLimit() {
                return 1;
            }
        });
        for (int row = 0; row < 3; row++) {
            for (int column = 0; column < 9; column++) {
                this.addSlotToContainer(new Slot(bag, column + row * 9 + 9, 8 + column * 18, 84 + row * 18));
            }
        }
        for (int column = 0; column < 9; column++) {
            this.addSlotToContainer(new Slot(bag, column, 8 + column * 18, 142));
        }
    }

    public AbstractNautilus getNautilus() {
        return this.nautilus;
    }

    @Override
    public boolean canInteractWith(EntityPlayer player) {
        return this.nautilus.isEntityAlive() && this.nautilus.getDistance(player) < 8.0F;
    }

    @Override
    public ItemStack transferStackInSlot(EntityPlayer player, int index) {
        Slot slot = this.inventorySlots.get(index);
        if (!slot.getHasStack()) {
            return ItemStack.EMPTY;
        }
        ItemStack stack = slot.getStack();
        ItemStack before = stack.copy();
        int size = this.equipment.getSizeInventory();
        boolean moved;
        if (index < size) {
            moved = this.mergeItemStack(stack, size, this.inventorySlots.size(), true);
        } else {
            moved = this.inventorySlots.get(1).isItemValid(stack) && !this.inventorySlots.get(1).getHasStack() && this.mergeItemStack(stack, 1, 2, false)
                    || this.inventorySlots.get(0).isItemValid(stack) && this.mergeItemStack(stack, 0, 1, false)
                    || (index < size + 27 ? this.mergeItemStack(stack, size + 27, size + 36, false) : this.mergeItemStack(stack, size, size + 27, false));
        }
        if (!moved) {
            return ItemStack.EMPTY;
        }
        if (stack.isEmpty()) {
            slot.putStack(ItemStack.EMPTY);
        } else {
            slot.onSlotChanged();
        }
        return before;
    }
}
