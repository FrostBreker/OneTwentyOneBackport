package fr.frostbreker.onetwentyone.block.entity;

import fr.frostbreker.onetwentyone.block.CrafterBlock;
import fr.frostbreker.onetwentyone.init.ModBlockEntities;
import fr.frostbreker.onetwentyone.menu.CrafterMenu;
import fr.frostbreker.onetwentyone.util.Later;
import net.minecraft.block.BlockState;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.inventory.ItemStackHelper;
import net.minecraft.inventory.container.Container;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.tileentity.ITickableTileEntity;
import net.minecraft.tileentity.LockableLootTileEntity;
import net.minecraft.util.IIntArray;
import net.minecraft.util.IntArray;
import net.minecraft.util.NonNullList;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TranslationTextComponent;
import net.minecraft.world.World;

import java.util.stream.IntStream;

/** The grid of a crafter. A slot is open or closed, and only an empty slot can be closed. */
public class CrafterBlockEntity extends LockableLootTileEntity implements ITickableTileEntity {
    public static final int SLOT_COUNT = 9;
    /** The nine slots, 1 when closed, then 1 when the crafter has power. */
    public static final int DATA_COUNT = 10;
    private static final int TRIGGERED = 9;

    private final IIntArray data = new IntArray(DATA_COUNT);
    private NonNullList<ItemStack> items = NonNullList.withSize(SLOT_COUNT, ItemStack.EMPTY);
    private int craftingTicksRemaining;

    public CrafterBlockEntity() {
        super(ModBlockEntities.CRAFTER.get());
    }

    @Override
    public void tick() {
        if (!this.level.isClientSide) {
            serverTick(this.level, this.worldPosition, this.getBlockState(), this);
        }
    }

    public static void serverTick(World level, BlockPos pos, BlockState state, CrafterBlockEntity crafter) {
        if (crafter.craftingTicksRemaining > 0 && --crafter.craftingTicksRemaining == 0) {
            level.setBlock(pos, state.setValue(CrafterBlock.CRAFTING, false), 3);
        }
    }

    public void setCraftingTicksRemaining(int ticks) {
        this.craftingTicksRemaining = ticks;
    }

    public void setTriggered(boolean triggered) {
        this.data.set(TRIGGERED, triggered ? 1 : 0);
    }

    public boolean isSlotDisabled(int slot) {
        return slot >= 0 && slot < SLOT_COUNT && this.data.get(slot) == 1;
    }

    public void setSlotState(int slot, boolean open) {
        if (slot >= 0 && slot < SLOT_COUNT && this.items.get(slot).isEmpty()) {
            this.data.set(slot, open ? 0 : 1);
            this.setChanged();
        }
    }

    public int getRedstoneSignal() {
        return (int) IntStream.range(0, SLOT_COUNT).filter(slot -> !this.getItem(slot).isEmpty() || this.isSlotDisabled(slot)).count();
    }

    /** A hopper fills the grid evenly: an item goes into a slot only if no later slot with the same item has fewer. */
    @Override
    public boolean canPlaceItem(int slot, ItemStack stack) {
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
                ItemStack stack = this.getItem(other);
                if (stack.isEmpty() || stack.getCount() < present.getCount() && Later.isSameItemSameTags(stack, present)) {
                    return true;
                }
            }
        }
        return false;
    }

    @Override
    public void setItem(int slot, ItemStack stack) {
        if (this.isSlotDisabled(slot)) {
            this.setSlotState(slot, true);
        }
        super.setItem(slot, stack);
    }

    @Override
    public ItemStack getItem(int slot) {
        return this.items.get(slot);
    }

    @Override
    public boolean isEmpty() {
        return this.items.stream().allMatch(ItemStack::isEmpty);
    }

    @Override
    public int getContainerSize() {
        return SLOT_COUNT;
    }

    @Override
    protected NonNullList<ItemStack> getItems() {
        return this.items;
    }

    @Override
    protected void setItems(NonNullList<ItemStack> items) {
        this.items = items;
    }

    @Override
    public boolean stillValid(PlayerEntity player) {
        return Later.stillValid(this, player);
    }

    @Override
    protected ITextComponent getDefaultName() {
        return new TranslationTextComponent("container.onetwentyone.crafter");
    }

    @Override
    protected Container createMenu(int id, PlayerInventory inventory) {
        return new CrafterMenu(id, inventory, this, this.data);
    }

    @Override
    public void load(BlockState state, CompoundNBT tag) {
        super.load(state, tag);
        this.craftingTicksRemaining = tag.getInt("crafting_ticks_remaining");
        this.items = NonNullList.withSize(SLOT_COUNT, ItemStack.EMPTY);
        if (!this.tryLoadLootTable(tag)) {
            ItemStackHelper.loadAllItems(tag, this.items);
        }
        for (int slot = 0; slot < SLOT_COUNT; slot++) {
            this.data.set(slot, 0);
        }
        for (int slot : tag.getIntArray("disabled_slots")) {
            if (slot >= 0 && slot < SLOT_COUNT && this.items.get(slot).isEmpty()) {
                this.data.set(slot, 1);
            }
        }
        this.data.set(TRIGGERED, tag.getInt("triggered"));
    }

    @Override
    public CompoundNBT save(CompoundNBT tag) {
        super.save(tag);
        tag.putInt("crafting_ticks_remaining", this.craftingTicksRemaining);
        if (!this.trySaveLootTable(tag)) {
            ItemStackHelper.saveAllItems(tag, this.items);
        }
        tag.putIntArray("disabled_slots", IntStream.range(0, SLOT_COUNT).filter(this::isSlotDisabled).toArray());
        tag.putInt("triggered", this.data.get(TRIGGERED));
        return tag;
    }
}
