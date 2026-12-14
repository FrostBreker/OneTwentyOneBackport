package fr.frostbreker.onetwentyone.block.entity;

import fr.frostbreker.onetwentyone.block.CrafterBlock;
import fr.frostbreker.onetwentyone.init.ModBlockEntities;
import fr.frostbreker.onetwentyone.init.ModSounds;
import fr.frostbreker.onetwentyone.menu.CrafterMenu;
import net.minecraft.block.BlockState;
import net.minecraft.entity.item.ItemEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.ISidedInventory;
import net.minecraft.inventory.ItemStackHelper;
import net.minecraft.inventory.CraftingInventory;
import net.minecraft.inventory.container.Container;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.ICraftingRecipe;
import net.minecraft.item.crafting.IRecipeType;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.tileentity.LockableTileEntity;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.Direction;
import net.minecraft.util.IIntArray;
import net.minecraft.util.NonNullList;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TranslationTextComponent;
import net.minecraft.world.server.ServerWorld;
import net.minecraftforge.items.CapabilityItemHandler;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.ItemHandlerHelper;

import javax.annotation.Nullable;
import java.util.Optional;

public class CrafterBlockEntity extends LockableTileEntity implements ISidedInventory {
    public static final int SLOT_COUNT = 9;
    private static final int[] SLOTS = {0, 1, 2, 3, 4, 5, 6, 7, 8};

    private NonNullList<ItemStack> items = NonNullList.withSize(SLOT_COUNT, ItemStack.EMPTY);
    private final boolean[] disabledSlots = new boolean[SLOT_COUNT];

    private final IIntArray containerData = new IIntArray() {
        @Override
        public int get(int index) {
            return (index >= 0 && index < SLOT_COUNT && disabledSlots[index]) ? 1 : 0;
        }

        @Override
        public void set(int index, int value) {
            if (index >= 0 && index < SLOT_COUNT) {
                disabledSlots[index] = value != 0;
                setChanged();
            }
        }

        @Override
        public int getCount() {
            return SLOT_COUNT;
        }
    };

    public CrafterBlockEntity() {
        super(ModBlockEntities.CRAFTER.get());
    }

    public boolean isSlotDisabled(int slot) {
        return slot >= 0 && slot < SLOT_COUNT && disabledSlots[slot];
    }

    public void toggleSlotDisabled(int slot) {
        if (slot >= 0 && slot < SLOT_COUNT && items.get(slot).isEmpty()) {
            disabledSlots[slot] = !disabledSlots[slot];
            setChanged();
        }
    }

    public int getRedstoneSignal() {
        int signal = 0;
        for (int i = 0; i < SLOT_COUNT; i++) {
            if (!items.get(i).isEmpty() || disabledSlots[i]) {
                signal++;
            }
        }
        return signal;
    }

    public boolean tryCraft(ServerWorld level, BlockState state) {
        CraftingInventory craftingContainer = new CraftingInventory(new Container(null, -1) {
            @Override
            public boolean stillValid(PlayerEntity player) {
                return false;
            }
        }, 3, 3);

        for (int i = 0; i < SLOT_COUNT; i++) {
            craftingContainer.setItem(i, items.get(i).copy());
        }

        Optional<ICraftingRecipe> recipeOpt = level.getRecipeManager()
                .getRecipeFor(IRecipeType.CRAFTING, craftingContainer, level);
        if (!recipeOpt.isPresent()) {
            level.playSound(null, worldPosition, ModSounds.CRAFTER_FAIL.get(), SoundCategory.BLOCKS, 1.0F, 1.0F);
            return false;
        }

        ICraftingRecipe recipe = recipeOpt.get();
        ItemStack result = recipe.assemble(craftingContainer);
        if (result.isEmpty()) {
            return false;
        }

        NonNullList<ItemStack> remainingItems = recipe.getRemainingItems(craftingContainer);
        for (int i = 0; i < SLOT_COUNT; i++) {
            ItemStack current = items.get(i);
            ItemStack remaining = remainingItems.get(i);
            if (!current.isEmpty()) {
                current.shrink(1);
                if (current.isEmpty()) {
                    items.set(i, ItemStack.EMPTY);
                }
            }
            if (!remaining.isEmpty()) {
                if (items.get(i).isEmpty()) {
                    items.set(i, remaining);
                } else {
                    dispenseOrInsert(level, state, remaining);
                }
            }
        }

        dispenseOrInsert(level, state, result);
        level.playSound(null, worldPosition, ModSounds.CRAFTER_CRAFT.get(), SoundCategory.BLOCKS, 1.0F, 1.0F);
        setChanged();
        return true;
    }

    private void dispenseOrInsert(ServerWorld level, BlockState state, ItemStack stack) {
        Direction facing = state.getValue(CrafterBlock.FACING);
        BlockPos targetPos = worldPosition.relative(facing);
        TileEntity targetBe = level.getBlockEntity(targetPos);

        ItemStack leftover = stack.copy();
        if (targetBe != null) {
            Optional<IItemHandler> handlerOpt = targetBe.getCapability(CapabilityItemHandler.ITEM_HANDLER_CAPABILITY, facing.getOpposite()).resolve();
            if (handlerOpt.isPresent()) {
                leftover = ItemHandlerHelper.insertItemStacked(handlerOpt.get(), leftover, false);
            } else if (targetBe instanceof IInventory) {
                leftover = insertIntoVanillaContainer((IInventory) targetBe, leftover);
            }
        }

        if (!leftover.isEmpty()) {
            double x = worldPosition.getX() + 0.5 + facing.getStepX() * 0.7;
            double y = worldPosition.getY() + 0.5 + facing.getStepY() * 0.7;
            double z = worldPosition.getZ() + 0.5 + facing.getStepZ() * 0.7;
            ItemEntity entity = new ItemEntity(level, x, y, z, leftover);
            entity.setDeltaMovement(facing.getStepX() * 0.25, facing.getStepY() * 0.25 + 0.1, facing.getStepZ() * 0.25);
            level.addFreshEntity(entity);
        }
    }

    private ItemStack insertIntoVanillaContainer(IInventory container, ItemStack stack) {
        ItemStack remaining = stack.copy();
        for (int i = 0; i < container.getContainerSize() && !remaining.isEmpty(); i++) {
            ItemStack slot = container.getItem(i);
            if (slot.isEmpty()) {
                container.setItem(i, remaining.copy());
                remaining = ItemStack.EMPTY;
            } else if (ItemStack.isSame(slot, remaining) && ItemStack.tagMatches(slot, remaining) && slot.getCount() < slot.getMaxStackSize()) {
                int move = Math.min(remaining.getCount(), slot.getMaxStackSize() - slot.getCount());
                slot.grow(move);
                remaining.shrink(move);
            }
        }
        container.setChanged();
        return remaining;
    }

    @Override
    protected ITextComponent getDefaultName() {
        return new TranslationTextComponent("container.onetwentyone.crafter");
    }

    @Override
    protected Container createMenu(int containerId, PlayerInventory inventory) {
        return new CrafterMenu(containerId, inventory, this, this.containerData);
    }

    @Override
    public int getContainerSize() {
        return SLOT_COUNT;
    }

    @Override
    public boolean isEmpty() {
        for (ItemStack stack : items) {
            if (!stack.isEmpty()) return false;
        }
        return true;
    }

    @Override
    public ItemStack getItem(int slot) {
        return items.get(slot);
    }

    @Override
    public ItemStack removeItem(int slot, int amount) {
        ItemStack result = ItemStackHelper.removeItem(items, slot, amount);
        if (!result.isEmpty()) setChanged();
        return result;
    }

    @Override
    public ItemStack removeItemNoUpdate(int slot) {
        return ItemStackHelper.takeItem(items, slot);
    }

    @Override
    public void setItem(int slot, ItemStack stack) {
        if (isSlotDisabled(slot) && !stack.isEmpty()) {
            disabledSlots[slot] = false;
        }
        items.set(slot, stack);
        if (stack.getCount() > getMaxStackSize()) {
            stack.setCount(getMaxStackSize());
        }
        setChanged();
    }

    @Override
    public boolean stillValid(PlayerEntity player) {
        return this.level != null && this.level.getBlockEntity(this.worldPosition) == this
                && player.distanceToSqr(this.worldPosition.getX() + 0.5, this.worldPosition.getY() + 0.5, this.worldPosition.getZ() + 0.5) <= 64.0;
    }

    @Override
    public void clearContent() {
        items.clear();
    }

    @Override
    public int[] getSlotsForFace(Direction side) {
        return SLOTS;
    }

    @Override
    public boolean canPlaceItemThroughFace(int index, ItemStack stack, @Nullable Direction direction) {
        if (isSlotDisabled(index)) return false;
        ItemStack existing = items.get(index);
        if (existing.isEmpty()) return true;
        return ItemStack.isSame(existing, stack) && ItemStack.tagMatches(existing, stack) && existing.getCount() < existing.getMaxStackSize();
    }

    @Override
    public boolean canTakeItemThroughFace(int index, ItemStack stack, Direction direction) {
        return true;
    }

    @Override
    public void load(BlockState state, CompoundNBT tag) {
        super.load(state, tag);
        items = NonNullList.withSize(SLOT_COUNT, ItemStack.EMPTY);
        ItemStackHelper.loadAllItems(tag, items);
        int[] disabled = tag.getIntArray("disabled_slots");
        for (int i = 0; i < SLOT_COUNT; i++) disabledSlots[i] = false;
        for (int idx : disabled) {
            if (idx >= 0 && idx < SLOT_COUNT) disabledSlots[idx] = true;
        }
    }

    @Override
    public CompoundNBT save(CompoundNBT tag) {
        super.save(tag);
        ItemStackHelper.saveAllItems(tag, items);
        int count = 0;
        for (boolean b : disabledSlots) if (b) count++;
        int[] disabled = new int[count];
        int p = 0;
        for (int i = 0; i < SLOT_COUNT; i++) if (disabledSlots[i]) disabled[p++] = i;
        tag.putIntArray("disabled_slots", disabled);
        return tag;
    }
}
