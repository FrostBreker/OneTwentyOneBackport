package fr.frostbreker.onetwentyone.gui;

import fr.frostbreker.onetwentyone.block.tile.TileEntityCrafter;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.IContainerListener;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.InventoryCraftResult;
import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.CraftingManager;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.world.World;

public class ContainerCrafter extends Container {
    private final TileEntityCrafter tile;
    private final InventoryCraftResult resultInv = new InventoryCraftResult();
    private final World world;
    private final int[] cachedDisabled = new int[9];

    public ContainerCrafter(InventoryPlayer playerInv, TileEntityCrafter tile) {
        this.tile = tile;
        this.world = playerInv.player.world;

        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 3; col++) {
                final int idx = col + row * 3;
                this.addSlotToContainer(new Slot(tile, idx, 26 + col * 18, 17 + row * 18) {
                    @Override public boolean isItemValid(ItemStack stack) { return !tile.isSlotDisabled(idx); }
                    @Override public void onSlotChanged() { super.onSlotChanged(); refreshPreview(); }
                });
            }
        }

        this.addSlotToContainer(new Slot(resultInv, 0, 134, 35) {
            @Override public boolean isItemValid(ItemStack stack) { return false; }
            @Override public boolean canTakeStack(EntityPlayer playerIn) { return false; }
        });

        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                this.addSlotToContainer(new Slot(playerInv, col + row * 9 + 9, 8 + col * 18, 84 + row * 18));
            }
        }
        for (int col = 0; col < 9; col++) {
            this.addSlotToContainer(new Slot(playerInv, col, 8 + col * 18, 142));
        }
        refreshPreview();
    }

    public boolean isSlotDisabled(int slot) { return tile.isSlotDisabled(slot); }

    public void toggleSlot(int slot) {
        tile.toggleSlotDisabled(slot);
        detectAndSendChanges();
    }

    public void refreshPreview() {
        InventoryCrafting tmp = new InventoryCrafting(this, 3, 3);
        for (int i = 0; i < 9; i++) tmp.setInventorySlotContents(i, tile.getStackInSlot(i));
        IRecipe recipe = CraftingManager.findMatchingRecipe(tmp, world);
        resultInv.setInventorySlotContents(0, recipe != null ? recipe.getCraftingResult(tmp) : ItemStack.EMPTY);
    }

    /**
     * The preview grid built by {@link #refreshPreview()} reports every change to this menu. The default
     * reaction refreshes the menu, which builds the preview again and never ends.
     */
    @Override
    public void onCraftMatrixChanged(IInventory changed) {}

    @Override
    public void detectAndSendChanges() {
        refreshPreview();
        super.detectAndSendChanges();
        for (int i = 0; i < 9; i++) {
            int val = tile.getField(i);
            if (cachedDisabled[i] != val) {
                for (IContainerListener l : this.listeners) l.sendWindowProperty(this, i, val);
                cachedDisabled[i] = val;
            }
        }
    }

    @Override
    public void updateProgressBar(int id, int data) { tile.setField(id, data); }

    @Override
    public ItemStack transferStackInSlot(EntityPlayer playerIn, int index) {
        ItemStack copy = ItemStack.EMPTY;
        Slot slot = this.inventorySlots.get(index);
        if (slot != null && slot.getHasStack() && index != 9) {
            ItemStack stack = slot.getStack();
            copy = stack.copy();
            if (index < 9) {
                if (!this.mergeItemStack(stack, 10, this.inventorySlots.size(), true)) return ItemStack.EMPTY;
            } else if (!this.mergeItemStack(stack, 0, 9, false)) {
                return ItemStack.EMPTY;
            }
            if (stack.isEmpty()) slot.putStack(ItemStack.EMPTY);
            else slot.onSlotChanged();
            refreshPreview();
        }
        return copy;
    }

    @Override
    public boolean canInteractWith(EntityPlayer playerIn) { return tile.isUsableByPlayer(playerIn); }
}
