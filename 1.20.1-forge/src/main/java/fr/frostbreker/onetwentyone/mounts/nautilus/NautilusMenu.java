package fr.frostbreker.onetwentyone.mounts.nautilus;

import fr.frostbreker.onetwentyone.mounts.MountsOfMayhem;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.jetbrains.annotations.Nullable;

/** The saddle and the armor of a nautilus. */
public class NautilusMenu extends AbstractContainerMenu {
    @Nullable
    private final AbstractNautilus nautilus;
    private final Container equipment;

    public NautilusMenu(int id, Inventory bag, FriendlyByteBuf buf) {
        this(id, bag, bag.player.level().getEntity(buf.readVarInt()) instanceof AbstractNautilus found ? found : null, new SimpleContainer(2));
    }

    NautilusMenu(int id, Inventory bag, AbstractNautilus nautilus) {
        this(id, bag, nautilus, nautilus.getInventory());
    }

    private NautilusMenu(int id, Inventory bag, @Nullable AbstractNautilus nautilus, Container equipment) {
        super(MountsOfMayhem.NAUTILUS_MENU.get(), id);
        this.nautilus = nautilus;
        this.equipment = equipment;
        this.addSlot(new Slot(equipment, AbstractNautilus.SADDLE_SLOT, 8, 18) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return stack.is(Items.SADDLE) && !this.hasItem();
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
    public boolean stillValid(Player player) {
        return this.nautilus != null && this.nautilus.isAlive() && this.nautilus.distanceTo(player) < 8.0F;
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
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
            slot.setByPlayer(ItemStack.EMPTY);
        } else {
            slot.setChanged();
        }
        return before;
    }
}
