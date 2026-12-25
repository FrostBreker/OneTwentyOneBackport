package fr.frostbreker.onetwentyone.menu;

import fr.frostbreker.onetwentyone.block.CrafterBlock;
import fr.frostbreker.onetwentyone.block.entity.CrafterBlockEntity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.IContainerListener;
import net.minecraft.inventory.InventoryBasic;
import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.CraftingManager;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.util.NonNullList;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

/** The screen of the crafter: its grid, the inventory of the player and a view of the result, which nobody can take. */
public class CrafterMenu extends Container {
    private static final int GRID = CrafterBlockEntity.SLOT_COUNT;
    private static final int INVENTORY_END = 45;
    private final CrafterBlockEntity crafter;
    private final EntityPlayer player;
    private final InventoryBasic result = new InventoryBasic("result", false, 1);
    private final int[] sent = new int[CrafterBlockEntity.DATA_COUNT];
    private final NonNullList<ItemStack> seen = NonNullList.withSize(GRID, ItemStack.EMPTY);

    public CrafterMenu(InventoryPlayer inventory, CrafterBlockEntity crafter) {
        this.player = inventory.player;
        this.crafter = crafter;
        for (int slot = 0; slot < GRID; slot++) {
            this.addSlotToContainer(new GridSlot(slot, 26 + slot % 3 * 18, 17 + slot / 3 * 18));
        }
        for (int slot = 0; slot < 27; slot++) {
            this.addSlotToContainer(new Slot(inventory, slot + 9, 8 + slot % 9 * 18, 84 + slot / 9 * 18));
        }
        for (int slot = 0; slot < 9; slot++) {
            this.addSlotToContainer(new Slot(inventory, slot, 8 + slot * 18, 142));
        }
        this.addSlotToContainer(new Slot(this.result, 0, 134, 35) {
            @Override
            public boolean isItemValid(ItemStack stack) {
                return false;
            }

            @Override
            public boolean canTakeStack(EntityPlayer player) {
                return false;
            }
        });
        this.refreshResult();
    }

    public CrafterBlockEntity crafter() {
        return this.crafter;
    }

    public boolean isSlotDisabled(int slot) {
        return this.crafter.isSlotDisabled(slot);
    }

    public boolean isPowered() {
        return this.crafter.getField(CrafterBlockEntity.TRIGGERED) == 1;
    }

    /** Used by the screen, before the server answers. */
    public void setSlotState(int slot, boolean open) {
        this.crafter.setField(slot, open ? 0 : 1);
    }

    /** The number of the button that opens or closes a slot. */
    public static int button(int slot, boolean open) {
        return open ? slot : slot + GRID;
    }

    @Override
    public boolean enchantItem(EntityPlayer player, int button) {
        if (button < 0 || button >= GRID * 2 || player.isSpectator()) {
            return false;
        }
        this.crafter.setSlotState(button % GRID, button < GRID);
        return true;
    }

    private void refreshResult() {
        if (this.player.world.isRemote) {
            return;
        }
        InventoryCrafting grid = CrafterBlock.grid(this.crafter);
        IRecipe recipe = CraftingManager.findMatchingRecipe(grid, this.player.world);
        this.result.setInventorySlotContents(0, recipe == null ? ItemStack.EMPTY : recipe.getCraftingResult(grid));
    }

    @Override
    public void addListener(IContainerListener listener) {
        super.addListener(listener);
        for (int id = 0; id < this.sent.length; id++) {
            listener.sendWindowProperty(this, id, this.crafter.getField(id));
        }
    }

    @Override
    public void detectAndSendChanges() {
        boolean changed = false;
        for (int slot = 0; slot < GRID; slot++) {
            ItemStack now = this.crafter.getStackInSlot(slot);
            if (!ItemStack.areItemStacksEqual(now, this.seen.get(slot))) {
                this.seen.set(slot, now.copy());
                changed = true;
            }
        }
        if (changed) {
            this.refreshResult();
        }
        super.detectAndSendChanges();
        for (int id = 0; id < this.sent.length; id++) {
            int value = this.crafter.getField(id);
            if (value != this.sent[id]) {
                this.sent[id] = value;
                for (IContainerListener listener : this.listeners) {
                    listener.sendWindowProperty(this, id, value);
                }
            }
        }
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void updateProgressBar(int id, int value) {
        this.crafter.setField(id, value);
    }

    @Override
    public ItemStack transferStackInSlot(EntityPlayer player, int index) {
        Slot slot = this.inventorySlots.get(index);
        if (!slot.getHasStack() || index == INVENTORY_END) {
            return ItemStack.EMPTY;
        }
        ItemStack stack = slot.getStack();
        ItemStack before = stack.copy();
        if (index < GRID ? !this.mergeItemStack(stack, GRID, INVENTORY_END, true) : !this.mergeItemStack(stack, 0, GRID, false)) {
            return ItemStack.EMPTY;
        }
        if (stack.isEmpty()) {
            slot.putStack(ItemStack.EMPTY);
        } else {
            slot.onSlotChanged();
        }
        if (stack.getCount() == before.getCount()) {
            return ItemStack.EMPTY;
        }
        slot.onTake(player, stack);
        return before;
    }

    @Override
    public boolean canInteractWith(EntityPlayer player) {
        return this.crafter.isUsableByPlayer(player);
    }

    /** A slot of the grid. It takes nothing while it is closed. */
    public final class GridSlot extends Slot {
        private GridSlot(int slot, int x, int y) {
            super(CrafterMenu.this.crafter, slot, x, y);
        }

        @Override
        public boolean isItemValid(ItemStack stack) {
            return !CrafterMenu.this.isSlotDisabled(this.getSlotIndex()) && super.isItemValid(stack);
        }
    }
}
