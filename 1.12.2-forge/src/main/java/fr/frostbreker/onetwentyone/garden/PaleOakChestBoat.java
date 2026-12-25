package fr.frostbreker.onetwentyone.garden;

import fr.frostbreker.onetwentyone.compat.GameEvent;
import fr.frostbreker.onetwentyone.util.Later;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.InventoryBasic;
import net.minecraft.inventory.InventoryHelper;
import net.minecraft.inventory.ItemStackHelper;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.EnumHand;
import net.minecraft.util.NonNullList;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ITeleporter;

import javax.annotation.Nullable;

/** Pale oak boat with a chest: one passenger and 27 slots. */
public class PaleOakChestBoat extends PaleOakBoat implements IInventory {
    private static final int SIZE = 27;
    private final InventoryBasic inventory = new InventoryBasic("entity.onetwentyone.pale_oak_chest_boat.name", false, SIZE);
    private boolean dropContents = true;

    public PaleOakChestBoat(World level) {
        super(level);
    }

    @Override
    protected boolean canFitPassenger(Entity passenger) {
        return this.getPassengers().isEmpty();
    }

    /** The rider sits in front of the chest. */
    @Override
    public void updatePassenger(Entity passenger) {
        super.updatePassenger(passenger);
        if (this.isPassenger(passenger)) {
            float yaw = this.rotationYaw * Later.DEG_TO_RAD;
            passenger.setPosition(passenger.posX - MathHelper.sin(yaw) * 0.15F, passenger.posY, passenger.posZ + MathHelper.cos(yaw) * 0.15F);
        }
    }

    /** A second click, or one while sneaking, opens the chest. */
    @Override
    public boolean processInitialInteract(EntityPlayer player, EnumHand hand) {
        if (this.canFitPassenger(player) && !player.isSneaking()) {
            return super.processInitialInteract(player, hand);
        }
        this.openChest(player);
        return true;
    }

    public void openChest(EntityPlayer player) {
        if (!this.world.isRemote) {
            player.displayGUIChest(this);
            GameEvent.post(this, GameEvent.CONTAINER_OPEN, player);
        }
    }

    @Override
    public void setDead() {
        if (this.dropContents && !this.isDead && !this.world.isRemote) {
            InventoryHelper.dropInventoryItems(this.world, this, this);
        }
        super.setDead();
    }

    /** The boat that arrives in the other dimension holds the items. */
    @Override
    public @Nullable Entity changeDimension(int dimension, ITeleporter teleporter) {
        this.dropContents = false;
        return super.changeDimension(dimension, teleporter);
    }

    @Override
    public Item getItemBoat() {
        return PaleGarden.PALE_OAK_CHEST_BOAT.get();
    }

    @Override
    protected void writeEntityToNBT(NBTTagCompound tag) {
        super.writeEntityToNBT(tag);
        NonNullList<ItemStack> stacks = NonNullList.withSize(SIZE, ItemStack.EMPTY);
        for (int slot = 0; slot < SIZE; slot++) {
            stacks.set(slot, this.inventory.getStackInSlot(slot));
        }
        ItemStackHelper.saveAllItems(tag, stacks);
    }

    @Override
    protected void readEntityFromNBT(NBTTagCompound tag) {
        super.readEntityFromNBT(tag);
        NonNullList<ItemStack> stacks = NonNullList.withSize(SIZE, ItemStack.EMPTY);
        ItemStackHelper.loadAllItems(tag, stacks);
        for (int slot = 0; slot < SIZE; slot++) {
            this.inventory.setInventorySlotContents(slot, stacks.get(slot));
        }
    }

    // --- the chest, also for the hoppers ------------------------------------------------------------------------

    @Override
    public int getSizeInventory() {
        return SIZE;
    }

    @Override
    public boolean isEmpty() {
        return this.inventory.isEmpty();
    }

    @Override
    public ItemStack getStackInSlot(int slot) {
        return this.inventory.getStackInSlot(slot);
    }

    @Override
    public ItemStack decrStackSize(int slot, int count) {
        return this.inventory.decrStackSize(slot, count);
    }

    @Override
    public ItemStack removeStackFromSlot(int slot) {
        return this.inventory.removeStackFromSlot(slot);
    }

    @Override
    public void setInventorySlotContents(int slot, ItemStack stack) {
        this.inventory.setInventorySlotContents(slot, stack);
    }

    @Override
    public int getInventoryStackLimit() {
        return this.inventory.getInventoryStackLimit();
    }

    @Override
    public void markDirty() {
        this.inventory.markDirty();
    }

    @Override
    public boolean isUsableByPlayer(EntityPlayer player) {
        return !this.isDead && player.getDistanceSq(this) <= 64.0D;
    }

    @Override
    public void openInventory(EntityPlayer player) {
    }

    @Override
    public void closeInventory(EntityPlayer player) {
        GameEvent.post(this.world, player, GameEvent.CONTAINER_CLOSE, this.getPosition());
    }

    @Override
    public boolean isItemValidForSlot(int slot, ItemStack stack) {
        return true;
    }

    @Override
    public int getField(int id) {
        return 0;
    }

    @Override
    public void setField(int id, int value) {
    }

    @Override
    public int getFieldCount() {
        return 0;
    }

    @Override
    public void clear() {
        this.inventory.clear();
    }
}
