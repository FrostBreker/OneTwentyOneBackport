package fr.frostbreker.onetwentyone.block.tile;

import fr.frostbreker.onetwentyone.block.BlockCrafter;
import fr.frostbreker.onetwentyone.init.ModSounds;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.ISidedInventory;
import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.inventory.ItemStackHelper;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.CraftingManager;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.NonNullList;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraft.world.World;
import net.minecraftforge.items.CapabilityItemHandler;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.ItemHandlerHelper;

public class TileEntityCrafter extends TileEntity implements ISidedInventory {
    public static final int SLOT_COUNT = 9;
    private static final int[] SLOTS = {0, 1, 2, 3, 4, 5, 6, 7, 8};

    private NonNullList<ItemStack> items = NonNullList.withSize(SLOT_COUNT, ItemStack.EMPTY);
    private final boolean[] disabledSlots = new boolean[SLOT_COUNT];

    public boolean isSlotDisabled(int slot) { return slot >= 0 && slot < SLOT_COUNT && disabledSlots[slot]; }

    public void toggleSlotDisabled(int slot) {
        if (slot >= 0 && slot < SLOT_COUNT && items.get(slot).isEmpty()) {
            disabledSlots[slot] = !disabledSlots[slot];
            markDirty();
        }
    }

    public int getRedstoneSignal() {
        int s = 0;
        for (int i = 0; i < SLOT_COUNT; i++) {
            if (!items.get(i).isEmpty() || disabledSlots[i]) s++;
        }
        return s;
    }

    public boolean tryCraft(World world, IBlockState state) {
        InventoryCrafting inv = new InventoryCrafting(new Container() {
            @Override
            public boolean canInteractWith(EntityPlayer playerIn) { return false; }
        }, 3, 3);
        for (int i = 0; i < SLOT_COUNT; i++) inv.setInventorySlotContents(i, items.get(i).copy());

        IRecipe recipe = CraftingManager.findMatchingRecipe(inv, world);
        if (recipe == null) {
            world.playSound(null, pos, ModSounds.CRAFTER_FAIL, SoundCategory.BLOCKS, 1.0F, 1.0F);
            return false;
        }
        ItemStack result = recipe.getCraftingResult(inv);
        if (result.isEmpty()) return false;

        NonNullList<ItemStack> remaining = recipe.getRemainingItems(inv);
        for (int i = 0; i < SLOT_COUNT; i++) {
            ItemStack cur = items.get(i);
            if (!cur.isEmpty()) {
                cur.shrink(1);
                if (cur.isEmpty()) items.set(i, ItemStack.EMPTY);
            }
            ItemStack rem = remaining.get(i);
            if (!rem.isEmpty()) {
                if (items.get(i).isEmpty()) items.set(i, rem);
                else dispenseOrInsert(world, state, rem);
            }
        }
        dispenseOrInsert(world, state, result);
        world.playSound(null, pos, ModSounds.CRAFTER_CRAFT, SoundCategory.BLOCKS, 1.0F, 1.0F);
        markDirty();
        return true;
    }

    private void dispenseOrInsert(World world, IBlockState state, ItemStack stack) {
        EnumFacing facing = state.getValue(BlockCrafter.FACING);
        BlockPos targetPos = pos.offset(facing);
        TileEntity targetTe = world.getTileEntity(targetPos);
        ItemStack leftover = stack.copy();

        if (targetTe != null && targetTe.hasCapability(CapabilityItemHandler.ITEM_HANDLER_CAPABILITY, facing.getOpposite())) {
            IItemHandler handler = targetTe.getCapability(CapabilityItemHandler.ITEM_HANDLER_CAPABILITY, facing.getOpposite());
            if (handler != null) leftover = ItemHandlerHelper.insertItemStacked(handler, leftover, false);
        }
        if (!leftover.isEmpty()) {
            double x = pos.getX() + 0.5 + facing.getXOffset() * 0.7;
            double y = pos.getY() + 0.5 + facing.getYOffset() * 0.7;
            double z = pos.getZ() + 0.5 + facing.getZOffset() * 0.7;
            EntityItem ei = new EntityItem(world, x, y, z, leftover);
            ei.motionX = facing.getXOffset() * 0.25;
            ei.motionY = facing.getYOffset() * 0.25 + 0.1;
            ei.motionZ = facing.getZOffset() * 0.25;
            world.spawnEntity(ei);
        }
    }

    @Override public int getSizeInventory() { return SLOT_COUNT; }
    @Override public boolean isEmpty() { for (ItemStack s : items) if (!s.isEmpty()) return false; return true; }
    @Override public ItemStack getStackInSlot(int index) { return items.get(index); }
    @Override public ItemStack decrStackSize(int index, int count) { ItemStack s = ItemStackHelper.getAndSplit(items, index, count); if (!s.isEmpty()) markDirty(); return s; }
    @Override public ItemStack removeStackFromSlot(int index) { return ItemStackHelper.getAndRemove(items, index); }
    @Override public void setInventorySlotContents(int index, ItemStack stack) {
        if (isSlotDisabled(index) && !stack.isEmpty()) disabledSlots[index] = false;
        items.set(index, stack);
        markDirty();
    }
    @Override public int getInventoryStackLimit() { return 64; }
    @Override public boolean isUsableByPlayer(EntityPlayer player) { return world.getTileEntity(pos) == this && player.getDistanceSq(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5) <= 64.0; }
    @Override public void openInventory(EntityPlayer player) {}
    @Override public void closeInventory(EntityPlayer player) {}
    @Override public boolean isItemValidForSlot(int index, ItemStack stack) { return !isSlotDisabled(index); }
    @Override public int getField(int id) { return (id >= 0 && id < SLOT_COUNT && disabledSlots[id]) ? 1 : 0; }
    @Override public void setField(int id, int value) { if (id >= 0 && id < SLOT_COUNT) { disabledSlots[id] = value != 0; markDirty(); } }
    @Override public int getFieldCount() { return SLOT_COUNT; }
    @Override public void clear() { items.clear(); }
    @Override public String getName() { return "container.onetwentyone.crafter"; }
    @Override public boolean hasCustomName() { return false; }
    @Override public ITextComponent getDisplayName() { return new TextComponentTranslation(getName()); }
    @Override public int[] getSlotsForFace(EnumFacing side) { return SLOTS; }
    @Override public boolean canInsertItem(int index, ItemStack stack, EnumFacing direction) { return !isSlotDisabled(index); }
    @Override public boolean canExtractItem(int index, ItemStack stack, EnumFacing direction) { return true; }

    /** Keep the content when only a property of the block changes. */
    @Override
    public boolean shouldRefresh(World world, BlockPos pos, IBlockState oldState, IBlockState newState) {
        return oldState.getBlock() != newState.getBlock();
    }

    @Override
    public void readFromNBT(NBTTagCompound tag) {
        super.readFromNBT(tag);
        items = NonNullList.withSize(SLOT_COUNT, ItemStack.EMPTY);
        ItemStackHelper.loadAllItems(tag, items);
        for (int i = 0; i < SLOT_COUNT; i++) disabledSlots[i] = false;
        for (int idx : tag.getIntArray("disabled_slots")) if (idx >= 0 && idx < SLOT_COUNT) disabledSlots[idx] = true;
    }

    @Override
    public NBTTagCompound writeToNBT(NBTTagCompound tag) {
        super.writeToNBT(tag);
        ItemStackHelper.saveAllItems(tag, items);
        int c = 0;
        for (boolean b : disabledSlots) if (b) c++;
        int[] arr = new int[c];
        int p = 0;
        for (int i = 0; i < SLOT_COUNT; i++) if (disabledSlots[i]) arr[p++] = i;
        tag.setIntArray("disabled_slots", arr);
        return tag;
    }
}
