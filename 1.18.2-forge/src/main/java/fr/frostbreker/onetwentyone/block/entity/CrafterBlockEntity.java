package fr.frostbreker.onetwentyone.block.entity;

import fr.frostbreker.onetwentyone.block.CrafterBlock;
import fr.frostbreker.onetwentyone.init.ModBlockEntities;
import fr.frostbreker.onetwentyone.init.ModSounds;
import fr.frostbreker.onetwentyone.menu.CrafterMenu;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TranslatableComponent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Container;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.block.entity.BaseContainerBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.items.CapabilityItemHandler;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.ItemHandlerHelper;

import javax.annotation.Nullable;
import java.util.Optional;

/**
 * BlockEntity for the 1.21 Crafter: stores 9 crafting slots + per-slot disabled flags,
 * supports hopper insertion into enabled slots (distributing evenly), and crafts on redstone pulse.
 */
public class CrafterBlockEntity extends BaseContainerBlockEntity implements WorldlyContainer {
    public static final int SLOT_COUNT = 9;
    private static final int[] SLOTS = {0, 1, 2, 3, 4, 5, 6, 7, 8};

    private NonNullList<ItemStack> items = NonNullList.withSize(SLOT_COUNT, ItemStack.EMPTY);
    private final boolean[] disabledSlots = new boolean[SLOT_COUNT];

    private final ContainerData containerData = new ContainerData() {
        @Override
        public int get(int index) {
            if (index >= 0 && index < SLOT_COUNT) {
                return disabledSlots[index] ? 1 : 0;
            }
            return 0;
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

    public CrafterBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.CRAFTER.get(), pos, state);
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

    public boolean tryCraft(ServerLevel level, BlockState state) {
        CraftingContainer craftingContainer = new CraftingContainer(new AbstractContainerMenu(null, -1) {
            @Override
            public ItemStack quickMoveStack(Player player, int index) {
                return ItemStack.EMPTY;
            }

            @Override
            public boolean stillValid(Player player) {
                return false;
            }
        }, 3, 3);

        for (int i = 0; i < SLOT_COUNT; i++) {
            craftingContainer.setItem(i, items.get(i).copy());
        }

        Optional<CraftingRecipe> recipeOpt = level.getRecipeManager()
                .getRecipeFor(RecipeType.CRAFTING, craftingContainer, level);
        if (recipeOpt.isEmpty()) {
            level.playSound(null, worldPosition, ModSounds.CRAFTER_FAIL.get(), SoundSource.BLOCKS, 1.0F, 1.0F);
            return false;
        }

        CraftingRecipe recipe = recipeOpt.get();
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
        level.playSound(null, worldPosition, ModSounds.CRAFTER_CRAFT.get(), SoundSource.BLOCKS, 1.0F, 1.0F);
        setChanged();
        return true;
    }

    private void dispenseOrInsert(ServerLevel level, BlockState state, ItemStack stack) {
        Direction facing = state.getValue(CrafterBlock.FACING);
        BlockPos targetPos = worldPosition.relative(facing);
        BlockEntity targetBe = level.getBlockEntity(targetPos);

        ItemStack leftover = stack.copy();
        if (targetBe != null) {
            Optional<IItemHandler> handlerOpt = targetBe.getCapability(CapabilityItemHandler.ITEM_HANDLER_CAPABILITY, facing.getOpposite()).resolve();
            if (handlerOpt.isPresent()) {
                leftover = ItemHandlerHelper.insertItemStacked(handlerOpt.get(), leftover, false);
            } else if (targetBe instanceof Container container) {
                leftover = insertIntoVanillaContainer(container, leftover);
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

    private ItemStack insertIntoVanillaContainer(Container container, ItemStack stack) {
        ItemStack remaining = stack.copy();
        for (int i = 0; i < container.getContainerSize() && !remaining.isEmpty(); i++) {
            ItemStack slot = container.getItem(i);
            if (slot.isEmpty()) {
                container.setItem(i, remaining.copy());
                remaining = ItemStack.EMPTY;
            } else if (ItemStack.isSameItemSameTags(slot, remaining) && slot.getCount() < slot.getMaxStackSize()) {
                int move = Math.min(remaining.getCount(), slot.getMaxStackSize() - slot.getCount());
                slot.grow(move);
                remaining.shrink(move);
            }
        }
        container.setChanged();
        return remaining;
    }

    @Override
    protected Component getDefaultName() {
        return new TranslatableComponent("container.onetwentyone.crafter");
    }

    @Override
    protected AbstractContainerMenu createMenu(int containerId, Inventory inventory) {
        return new CrafterMenu(containerId, inventory, this, this.containerData);
    }

    @Override
    public int getContainerSize() {
        return SLOT_COUNT;
    }

    @Override
    public boolean isEmpty() {
        for (ItemStack stack : items) {
            if (!stack.isEmpty()) {
                return false;
            }
        }
        return true;
    }

    @Override
    public ItemStack getItem(int slot) {
        return items.get(slot);
    }

    @Override
    public ItemStack removeItem(int slot, int amount) {
        ItemStack result = ContainerHelper.removeItem(items, slot, amount);
        if (!result.isEmpty()) {
            setChanged();
        }
        return result;
    }

    @Override
    public ItemStack removeItemNoUpdate(int slot) {
        return ContainerHelper.takeItem(items, slot);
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
    public boolean stillValid(Player player) {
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
        if (isSlotDisabled(index)) {
            return false;
        }
        ItemStack existing = items.get(index);
        if (existing.isEmpty()) {
            return true;
        }
        return ItemStack.isSameItemSameTags(existing, stack) && existing.getCount() < existing.getMaxStackSize();
    }

    @Override
    public boolean canTakeItemThroughFace(int index, ItemStack stack, Direction direction) {
        return true;
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        items = NonNullList.withSize(SLOT_COUNT, ItemStack.EMPTY);
        ContainerHelper.loadAllItems(tag, items);
        int[] disabled = tag.getIntArray("disabled_slots");
        for (int i = 0; i < SLOT_COUNT; i++) {
            disabledSlots[i] = false;
        }
        for (int idx : disabled) {
            if (idx >= 0 && idx < SLOT_COUNT) {
                disabledSlots[idx] = true;
            }
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        ContainerHelper.saveAllItems(tag, items);
        int count = 0;
        for (boolean b : disabledSlots) {
            if (b) count++;
        }
        int[] disabled = new int[count];
        int p = 0;
        for (int i = 0; i < SLOT_COUNT; i++) {
            if (disabledSlots[i]) {
                disabled[p++] = i;
            }
        }
        tag.putIntArray("disabled_slots", disabled);
    }
}
