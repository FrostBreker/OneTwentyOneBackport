package fr.frostbreker.onetwentyone.copper;

import fr.frostbreker.frostbackport.gameevent.WildGameEvent;
import fr.frostbreker.onetwentyone.compat.GameEvent;
import fr.frostbreker.onetwentyone.compat.SyncedTileEntity;
import fr.frostbreker.onetwentyone.util.Later;
import net.minecraft.block.BlockState;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.ItemStackHelper;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.util.NonNullList;

/** Three stacks in the open. Hoppers and droppers reach them. */
public class ShelfBlockEntity extends SyncedTileEntity implements IInventory {
    public static final int SIZE = 3;
    private static final String ALIGN_TAG = "align_items_to_bottom";
    private final NonNullList<ItemStack> items = NonNullList.withSize(SIZE, ItemStack.EMPTY);
    private boolean alignedToBottom;

    public ShelfBlockEntity() {
        super(CopperAge.SHELF_ENTITY.get());
    }

    public boolean isAlignedToBottom() {
        return this.alignedToBottom;
    }

    /** Puts a stack in a slot and gives back what was there. The caller tells the world with {@link #changed}. */
    ItemStack swap(int slot, ItemStack stack) {
        return this.items.set(slot, stack);
    }

    void changed(WildGameEvent event) {
        super.setChanged();
        if (this.level != null) {
            GameEvent.post(this.level, event, this.worldPosition);
            this.level.sendBlockUpdated(this.worldPosition, this.getBlockState(), this.getBlockState(), 3);
        }
    }

    @Override
    public void setChanged() {
        this.changed(GameEvent.BLOCK_SWITCH);
    }

    @Override
    public int getContainerSize() {
        return SIZE;
    }

    @Override
    public boolean isEmpty() {
        return this.items.stream().allMatch(ItemStack::isEmpty);
    }

    @Override
    public ItemStack getItem(int slot) {
        return this.items.get(slot);
    }

    @Override
    public ItemStack removeItem(int slot, int count) {
        ItemStack taken = ItemStackHelper.removeItem(this.items, slot, count);
        if (!taken.isEmpty()) {
            this.setChanged();
        }
        return taken;
    }

    @Override
    public ItemStack removeItemNoUpdate(int slot) {
        return ItemStackHelper.takeItem(this.items, slot);
    }

    @Override
    public void setItem(int slot, ItemStack stack) {
        this.items.set(slot, stack);
        if (stack.getCount() > this.getMaxStackSize()) {
            stack.setCount(this.getMaxStackSize());
        }
        this.setChanged();
    }

    @Override
    public boolean stillValid(PlayerEntity player) {
        return Later.stillValid(this, player);
    }

    @Override
    public void clearContent() {
        this.items.clear();
    }

    @Override
    public CompoundNBT save(CompoundNBT tag) {
        super.save(tag);
        ItemStackHelper.saveAllItems(tag, this.items);
        tag.putBoolean(ALIGN_TAG, this.alignedToBottom);
        return tag;
    }

    @Override
    public void load(BlockState state, CompoundNBT tag) {
        super.load(state, tag);
        this.items.clear();
        ItemStackHelper.loadAllItems(tag, this.items);
        this.alignedToBottom = tag.getBoolean(ALIGN_TAG);
    }
}
