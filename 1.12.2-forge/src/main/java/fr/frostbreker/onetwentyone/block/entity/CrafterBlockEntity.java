package fr.frostbreker.onetwentyone.block.entity;

import fr.frostbreker.onetwentyone.compat.SyncedInventory;
import fr.frostbreker.onetwentyone.util.Later;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.ItemStackHelper;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.ITickable;
import net.minecraft.util.NonNullList;

import java.util.Arrays;
import java.util.stream.IntStream;

/** The grid of a crafter. A slot is open or closed, and only an empty slot can be closed. */
public class CrafterBlockEntity extends SyncedInventory implements ITickable {
    public static final int SLOT_COUNT = 9;
    /** The nine slots, 1 when closed, then 1 when the crafter has power. */
    public static final int DATA_COUNT = 10;
    public static final int TRIGGERED = 9;
    private final int[] data = new int[DATA_COUNT];
    private NonNullList<ItemStack> items = NonNullList.withSize(SLOT_COUNT, ItemStack.EMPTY);
    private int craftingTicksRemaining;
    private EnumFacing top = EnumFacing.UP;
    private String customName = "";

    @Override
    public void update() {
        if (!this.world.isRemote && this.craftingTicksRemaining > 0 && --this.craftingTicksRemaining == 0) {
            this.show();
        }
    }

    /** Sends the look of the block to the players. */
    private void show() {
        this.markDirty();
        if (this.world != null && !this.world.isRemote) {
            IBlockState state = this.world.getBlockState(this.pos);
            this.world.notifyBlockUpdate(this.pos, state, state, 2);
        }
    }

    public boolean isCrafting() {
        return this.craftingTicksRemaining > 0;
    }

    public void setCraftingTicksRemaining(int ticks) {
        boolean before = this.isCrafting();
        this.craftingTicksRemaining = ticks;
        if (before != this.isCrafting()) {
            this.show();
        }
    }

    public EnumFacing getTop() {
        return this.top;
    }

    public void setTop(EnumFacing top) {
        if (this.top != top) {
            this.top = top;
            this.show();
        }
    }

    public void setCustomName(String name) {
        this.customName = name;
    }

    public void setTriggered(boolean triggered) {
        this.data[TRIGGERED] = triggered ? 1 : 0;
    }

    public boolean isSlotDisabled(int slot) {
        return slot >= 0 && slot < SLOT_COUNT && this.data[slot] == 1;
    }

    public void setSlotState(int slot, boolean open) {
        if (slot >= 0 && slot < SLOT_COUNT && this.items.get(slot).isEmpty()) {
            this.data[slot] = open ? 0 : 1;
            this.markDirty();
        }
    }

    public int getRedstoneSignal() {
        return (int) IntStream.range(0, SLOT_COUNT).filter(slot -> !this.getStackInSlot(slot).isEmpty() || this.isSlotDisabled(slot)).count();
    }

    /** A hopper fills the grid evenly: an item goes into a slot only if no later slot with the same item has fewer. */
    @Override
    public boolean isItemValidForSlot(int slot, ItemStack stack) {
        if (this.isSlotDisabled(slot)) {
            return false;
        }
        ItemStack present = this.items.get(slot);
        if (present.isEmpty()) {
            return true;
        }
        return present.getCount() < present.getMaxStackSize() && !this.smallerStackExists(present, slot);
    }

    private boolean smallerStackExists(ItemStack present, int slot) {
        for (int other = slot + 1; other < SLOT_COUNT; other++) {
            if (!this.isSlotDisabled(other)) {
                ItemStack stack = this.getStackInSlot(other);
                if (stack.isEmpty() || stack.getCount() < present.getCount() && Later.isSameItemSameTags(stack, present)) {
                    return true;
                }
            }
        }
        return false;
    }

    @Override
    public void setInventorySlotContents(int slot, ItemStack stack) {
        if (this.isSlotDisabled(slot)) {
            this.setSlotState(slot, true);
        }
        this.items.set(slot, stack);
        if (stack.getCount() > this.getInventoryStackLimit()) {
            stack.setCount(this.getInventoryStackLimit());
        }
        this.markDirty();
    }

    @Override
    public ItemStack getStackInSlot(int slot) {
        return this.items.get(slot);
    }

    @Override
    public ItemStack decrStackSize(int slot, int count) {
        ItemStack taken = ItemStackHelper.getAndSplit(this.items, slot, count);
        this.markDirty();
        return taken;
    }

    @Override
    public ItemStack removeStackFromSlot(int slot) {
        return ItemStackHelper.getAndRemove(this.items, slot);
    }

    @Override
    public void clear() {
        this.items.clear();
    }

    @Override
    public boolean isEmpty() {
        return this.items.stream().allMatch(ItemStack::isEmpty);
    }

    @Override
    public int getSizeInventory() {
        return SLOT_COUNT;
    }

    @Override
    public boolean isUsableByPlayer(EntityPlayer player) {
        return Later.stillValid(this, player);
    }

    @Override
    public int getField(int id) {
        return this.data[id];
    }

    @Override
    public void setField(int id, int value) {
        this.data[id] = value;
    }

    @Override
    public int getFieldCount() {
        return DATA_COUNT;
    }

    @Override
    public boolean hasCustomName() {
        return !this.customName.isEmpty();
    }

    @Override
    public String getName() {
        return this.hasCustomName() ? this.customName : "container.onetwentyone.crafter";
    }

    @Override
    public void readFromNBT(NBTTagCompound tag) {
        super.readFromNBT(tag);
        this.craftingTicksRemaining = tag.getInteger("crafting_ticks_remaining");
        this.items = NonNullList.withSize(SLOT_COUNT, ItemStack.EMPTY);
        ItemStackHelper.loadAllItems(tag, this.items);
        Arrays.fill(this.data, 0);
        for (int slot : tag.getIntArray("disabled_slots")) {
            if (slot >= 0 && slot < SLOT_COUNT && this.items.get(slot).isEmpty()) {
                this.data[slot] = 1;
            }
        }
        this.data[TRIGGERED] = tag.getInteger("triggered");
        this.top = tag.hasKey("top") ? EnumFacing.byIndex(tag.getByte("top")) : EnumFacing.UP;
        this.customName = tag.getString("CustomName");
    }

    @Override
    public NBTTagCompound writeToNBT(NBTTagCompound tag) {
        super.writeToNBT(tag);
        tag.setInteger("crafting_ticks_remaining", this.craftingTicksRemaining);
        ItemStackHelper.saveAllItems(tag, this.items);
        tag.setIntArray("disabled_slots", IntStream.range(0, SLOT_COUNT).filter(this::isSlotDisabled).toArray());
        tag.setInteger("triggered", this.data[TRIGGERED]);
        tag.setByte("top", (byte) this.top.getIndex());
        if (this.hasCustomName()) {
            tag.setString("CustomName", this.customName);
        }
        return tag;
    }
}
