package fr.frostbreker.onetwentyone.copper;

import fr.frostbreker.frostbackport.gameevent.WildGameEvent;
import fr.frostbreker.onetwentyone.common.compat.C;
import fr.frostbreker.onetwentyone.compat.GameEvent;
import fr.frostbreker.onetwentyone.compat.SyncedInventory;
import fr.frostbreker.onetwentyone.util.Later;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.ItemStackHelper;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.NonNullList;

/** Three stacks in the open. Hoppers and droppers reach them. */
public class ShelfBlockEntity extends SyncedInventory {
    public static final int SIZE = 3;
    private static final String ALIGN_TAG = "align_items_to_bottom";
    private final NonNullList<ItemStack> items = NonNullList.withSize(SIZE, ItemStack.EMPTY);
    private boolean alignedToBottom;
    private ShelfPart part = ShelfPart.UNCONNECTED;

    public boolean isAlignedToBottom() {
        return this.alignedToBottom;
    }

    ShelfPart getPart() {
        return this.part;
    }

    void setPart(ShelfPart next) {
        if (this.part != next) {
            this.part = next;
            super.markDirty();
            this.world.notifyBlockUpdate(this.pos, C.stateOf(this), C.stateOf(this), 3);
        }
    }

    /** Puts a stack in a slot and gives back what was there. The caller tells the world with {@link #changed}. */
    ItemStack swap(int slot, ItemStack stack) {
        return this.items.set(slot, stack);
    }

    void changed(WildGameEvent event) {
        super.markDirty();
        if (this.world != null) {
            GameEvent.post(this.world, event, this.pos);
            this.world.notifyBlockUpdate(this.pos, C.stateOf(this), C.stateOf(this), 3);
        }
    }

    @Override
    public void markDirty() {
        this.changed(GameEvent.BLOCK_SWITCH);
    }

    @Override
    public int getSizeInventory() {
        return SIZE;
    }

    @Override
    public boolean isEmpty() {
        return this.items.stream().allMatch(ItemStack::isEmpty);
    }

    @Override
    public ItemStack getStackInSlot(int slot) {
        return this.items.get(slot);
    }

    @Override
    public ItemStack decrStackSize(int slot, int count) {
        ItemStack taken = ItemStackHelper.getAndSplit(this.items, slot, count);
        if (!taken.isEmpty()) {
            this.markDirty();
        }
        return taken;
    }

    @Override
    public ItemStack removeStackFromSlot(int slot) {
        return ItemStackHelper.getAndRemove(this.items, slot);
    }

    @Override
    public void setInventorySlotContents(int slot, ItemStack stack) {
        this.items.set(slot, stack);
        if (stack.getCount() > this.getInventoryStackLimit()) {
            stack.setCount(this.getInventoryStackLimit());
        }
        this.markDirty();
    }

    @Override
    public boolean isUsableByPlayer(EntityPlayer player) {
        return Later.stillValid(this, player);
    }

    @Override
    public void clear() {
        this.items.clear();
    }

    @Override
    public String getName() {
        return "block.onetwentyone.shelf";
    }

    @Override
    public NBTTagCompound writeToNBT(NBTTagCompound tag) {
        super.writeToNBT(tag);
        ItemStackHelper.saveAllItems(tag, this.items);
        tag.setBoolean(ALIGN_TAG, this.alignedToBottom);
        tag.setByte("side_chain", (byte) this.part.ordinal());
        return tag;
    }

    @Override
    public void readFromNBT(NBTTagCompound tag) {
        super.readFromNBT(tag);
        this.items.clear();
        ItemStackHelper.loadAllItems(tag, this.items);
        this.alignedToBottom = tag.getBoolean(ALIGN_TAG);
        this.part = ShelfPart.values()[tag.getByte("side_chain") & 3];
    }
}
