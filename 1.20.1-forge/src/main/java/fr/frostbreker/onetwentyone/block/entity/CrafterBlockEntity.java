package fr.frostbreker.onetwentyone.block.entity;

import fr.frostbreker.onetwentyone.block.CrafterBlock;
import fr.frostbreker.onetwentyone.init.ModBlockEntities;
import fr.frostbreker.onetwentyone.menu.CrafterMenu;
import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.Container;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.player.StackedContents;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;

import java.util.stream.IntStream;

/** The grid of a crafter. A slot is open or closed, and only an empty slot can be closed. */
public class CrafterBlockEntity extends RandomizableContainerBlockEntity implements CraftingContainer {
    public static final int SLOT_COUNT = 9;
    /** The nine slots, 1 when closed, then 1 when the crafter has power. */
    public static final int DATA_COUNT = 10;
    private static final int TRIGGERED = 9;

    private final ContainerData data = new SimpleContainerData(DATA_COUNT);
    private NonNullList<ItemStack> items = NonNullList.withSize(SLOT_COUNT, ItemStack.EMPTY);
    private int craftingTicksRemaining;

    public CrafterBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.CRAFTER.get(), pos, state);
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, CrafterBlockEntity crafter) {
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
                if (stack.isEmpty() || stack.getCount() < present.getCount() && ItemStack.isSameItemSameTags(stack, present)) {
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
    public NonNullList<ItemStack> getItems() {
        return this.items;
    }

    @Override
    protected void setItems(NonNullList<ItemStack> items) {
        this.items = items;
    }

    @Override
    public int getWidth() {
        return 3;
    }

    @Override
    public int getHeight() {
        return 3;
    }

    @Override
    public void fillStackedContents(StackedContents contents) {
        this.items.forEach(contents::accountSimpleStack);
    }

    @Override
    public boolean stillValid(Player player) {
        return Container.stillValidBlockEntity(this, player);
    }

    @Override
    protected Component getDefaultName() {
        return Component.translatable("container.onetwentyone.crafter");
    }

    @Override
    protected AbstractContainerMenu createMenu(int id, Inventory inventory) {
        return new CrafterMenu(id, inventory, this, this.data);
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        this.craftingTicksRemaining = tag.getInt("crafting_ticks_remaining");
        this.items = NonNullList.withSize(SLOT_COUNT, ItemStack.EMPTY);
        if (!this.tryLoadLootTable(tag)) {
            ContainerHelper.loadAllItems(tag, this.items);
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
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.putInt("crafting_ticks_remaining", this.craftingTicksRemaining);
        if (!this.trySaveLootTable(tag)) {
            ContainerHelper.saveAllItems(tag, this.items);
        }
        tag.putIntArray("disabled_slots", IntStream.range(0, SLOT_COUNT).filter(this::isSlotDisabled).toArray());
        tag.putInt("triggered", this.data.get(TRIGGERED));
    }
}
