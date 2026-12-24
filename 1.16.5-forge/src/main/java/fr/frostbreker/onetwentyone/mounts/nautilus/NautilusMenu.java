package fr.frostbreker.onetwentyone.mounts.nautilus;

import fr.frostbreker.onetwentyone.mounts.MountsOfMayhem;
import fr.frostbreker.onetwentyone.util.Later;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.container.Container;
import net.minecraft.inventory.container.Slot;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.network.PacketBuffer;

import javax.annotation.Nullable;

/** The saddle and the armor of a nautilus. */
public class NautilusMenu extends Container {
    @Nullable
    private final AbstractNautilus nautilus;
    private final IInventory equipment;

    public NautilusMenu(int id, PlayerInventory bag, PacketBuffer buf) {
        this(id, bag, bag.player.level.getEntity(buf.readVarInt()) instanceof AbstractNautilus found ? found : null, new Inventory(2));
    }

    NautilusMenu(int id, PlayerInventory bag, AbstractNautilus nautilus) {
        this(id, bag, nautilus, nautilus.inventory);
    }

    private NautilusMenu(int id, PlayerInventory bag, @Nullable AbstractNautilus nautilus, IInventory equipment) {
        super(MountsOfMayhem.NAUTILUS_MENU.get(), id);
        this.nautilus = nautilus;
        this.equipment = equipment;
        this.addSlot(new Slot(equipment, AbstractNautilus.SADDLE_SLOT, 8, 18) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return Later.is(stack, Items.SADDLE) && !this.hasItem();
            }
        });
        this.addSlot(new Slot(equipment, AbstractNautilus.ARMOR_SLOT, 8, 36) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return stack.getItem() instanceof NautilusArmorItem;
            }

            @Override
            public int getMaxStackSize() {
                return 1;
            }
        });
        for (int row = 0; row < 3; row++) {
            for (int column = 0; column < 9; column++) {
                this.addSlot(new Slot(bag, column + row * 9 + 9, 8 + column * 18, 84 + row * 18));
            }
        }
        for (int column = 0; column < 9; column++) {
            this.addSlot(new Slot(bag, column, 8 + column * 18, 142));
        }
    }

    @Nullable
    public AbstractNautilus getNautilus() {
        return this.nautilus;
    }

    @Override
    public boolean stillValid(PlayerEntity player) {
        return this.nautilus != null && this.nautilus.isAlive() && this.nautilus.distanceTo(player) < 8.0F;
    }

    @Override
    public ItemStack quickMoveStack(PlayerEntity player, int index) {
        Slot slot = this.slots.get(index);
        if (!slot.hasItem()) {
            return ItemStack.EMPTY;
        }
        ItemStack stack = slot.getItem();
        ItemStack before = stack.copy();
        int size = this.equipment.getContainerSize();
        boolean moved;
        if (index < size) {
            moved = this.moveItemStackTo(stack, size, this.slots.size(), true);
        } else {
            moved = this.slots.get(1).mayPlace(stack) && !this.slots.get(1).hasItem() && this.moveItemStackTo(stack, 1, 2, false)
                    || this.slots.get(0).mayPlace(stack) && this.moveItemStackTo(stack, 0, 1, false)
                    || (index < size + 27 ? this.moveItemStackTo(stack, size + 27, size + 36, false) : this.moveItemStackTo(stack, size, size + 27, false));
        }
        if (!moved) {
            return ItemStack.EMPTY;
        }
        if (stack.isEmpty()) {
            slot.set(ItemStack.EMPTY);
        } else {
            slot.setChanged();
        }
        return before;
    }
}
