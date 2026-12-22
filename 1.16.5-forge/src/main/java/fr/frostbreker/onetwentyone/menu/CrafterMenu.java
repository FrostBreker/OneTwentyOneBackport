package fr.frostbreker.onetwentyone.menu;

import fr.frostbreker.onetwentyone.block.entity.CrafterBlockEntity;
import fr.frostbreker.onetwentyone.init.ModMenuTypes;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.inventory.CraftResultInventory;
import net.minecraft.inventory.CraftingInventory;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.container.Container;
import net.minecraft.inventory.container.Slot;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.IRecipeType;
import net.minecraft.network.PacketBuffer;
import net.minecraft.util.IIntArray;
import net.minecraft.util.IntArray;
import net.minecraft.world.World;

public class CrafterMenu extends Container {
    private final IInventory container;
    private final IIntArray data;
    private final CraftResultInventory resultContainer = new CraftResultInventory();
    private final World level;

    public CrafterMenu(int containerId, PlayerInventory playerInv, PacketBuffer extraData) {
        this(containerId, playerInv, new Inventory(CrafterBlockEntity.SLOT_COUNT), new IntArray(CrafterBlockEntity.SLOT_COUNT));
    }

    public CrafterMenu(int containerId, PlayerInventory playerInv, IInventory container, IIntArray data) {
        super(ModMenuTypes.CRAFTER.get(), containerId);
        this.container = container;
        this.data = data;
        this.level = playerInv.player.level;

        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 3; col++) {
                final int slotIndex = col + row * 3;
                this.addSlot(new Slot(container, slotIndex, 26 + col * 18, 17 + row * 18) {
                    @Override
                    public boolean mayPlace(ItemStack stack) {
                        return !isSlotDisabled(slotIndex);
                    }

                    @Override
                    public void setChanged() {
                        super.setChanged();
                        refreshResultPreview();
                    }
                });
            }
        }

        this.addSlot(new Slot(resultContainer, 0, 134, 35) {
            @Override
            public boolean mayPlace(ItemStack stack) { return false; }
            @Override
            public boolean mayPickup(PlayerEntity player) { return false; }
        });

        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                this.addSlot(new Slot(playerInv, col + row * 9 + 9, 8 + col * 18, 84 + row * 18));
            }
        }
        for (int col = 0; col < 9; col++) {
            this.addSlot(new Slot(playerInv, col, 8 + col * 18, 142));
        }

        this.addDataSlots(data);
        refreshResultPreview();
    }

    public void refreshResultPreview() {
        CraftingInventory tmp = new CraftingInventory(this, 3, 3);
        for (int i = 0; i < CrafterBlockEntity.SLOT_COUNT; i++) {
            tmp.setItem(i, container.getItem(i));
        }
        ItemStack preview = level.getRecipeManager()
                .getRecipeFor(IRecipeType.CRAFTING, tmp, level)
                .map(recipe -> recipe.assemble(tmp))
                .orElse(ItemStack.EMPTY);
        resultContainer.setItem(0, preview);
    }

    /**
     * The preview grid built by {@link #refreshResultPreview()} reports every change to this menu. The default
     * reaction refreshes the menu, which builds the preview again and never ends.
     */
    @Override
    public void slotsChanged(IInventory changed) {
    }

    public boolean isSlotDisabled(int slot) {
        return slot >= 0 && slot < CrafterBlockEntity.SLOT_COUNT && data.get(slot) != 0;
    }

    @Override
    public void broadcastChanges() {
        refreshResultPreview();
        super.broadcastChanges();
    }

    @Override
    public boolean clickMenuButton(PlayerEntity player, int id) {
        if (id >= 0 && id < CrafterBlockEntity.SLOT_COUNT && container instanceof CrafterBlockEntity) {
            ((CrafterBlockEntity) container).toggleSlotDisabled(id);
            return true;
        }
        return false;
    }

    @Override
    public ItemStack quickMoveStack(PlayerEntity player, int index) {
        ItemStack copy = ItemStack.EMPTY;
        Slot slot = this.slots.get(index);
        if (slot != null && slot.hasItem() && index != 9) {
            ItemStack stack = slot.getItem();
            copy = stack.copy();
            if (index < CrafterBlockEntity.SLOT_COUNT) {
                if (!this.moveItemStackTo(stack, 10, this.slots.size(), true)) return ItemStack.EMPTY;
            } else if (!this.moveItemStackTo(stack, 0, CrafterBlockEntity.SLOT_COUNT, false)) {
                return ItemStack.EMPTY;
            }
            if (stack.isEmpty()) slot.set(ItemStack.EMPTY);
            else slot.setChanged();
            refreshResultPreview();
        }
        return copy;
    }

    @Override
    public boolean stillValid(PlayerEntity player) {
        return this.container.stillValid(player);
    }
}
