package fr.frostbreker.onetwentyone.mounts;

import fr.frostbreker.onetwentyone.OneTwentyOneMod;
import fr.frostbreker.onetwentyone.compat.GameEvent;
import fr.frostbreker.onetwentyone.compat.ai.TemptGoal;
import fr.frostbreker.onetwentyone.init.ModSounds;
import fr.frostbreker.onetwentyone.util.Later;
import net.minecraft.entity.EntityAgeable;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EnumCreatureType;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.entity.ai.attributes.IAttributeInstance;
import net.minecraft.entity.passive.EntityZombieHorse;
import net.minecraft.entity.passive.HorseArmorType;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.SoundEvents;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.ItemMonsterPlacer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.pathfinding.PathNodeType;
import net.minecraft.util.EnumHand;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundEvent;
import net.minecraft.world.World;

import javax.annotation.Nullable;
import java.util.UUID;

/** The zombie horse of 1.21.11 comes at night under a zombie. It can be tamed, wears armor, and burns in the sun without it. */
public class ZombieHorse extends EntityZombieHorse {
    private static final UUID ARMOR_ID = UUID.fromString("556e1665-8b10-40c8-8f9d-cf9b1667f295");
    private static final int ARMOR_SLOT = 1;
    private static final DataParameter<ItemStack> ARMOR = EntityDataManager.createKey(ZombieHorse.class, DataSerializers.ITEM_STACK);

    public ZombieHorse(World level) {
        super(level);
        this.setPathPriority(PathNodeType.DANGER_OTHER, -1.0F);
        this.setPathPriority(PathNodeType.DAMAGE_OTHER, -1.0F);
    }

    @Override
    protected void entityInit() {
        super.entityInit();
        this.dataManager.register(ARMOR, ItemStack.EMPTY);
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        this.getEntityAttribute(SharedMonsterAttributes.MAX_HEALTH).setBaseValue(25.0D);
        this.getEntityAttribute(JUMP_STRENGTH).setBaseValue(0.5D + this.luck() / 15.0D);
        this.getEntityAttribute(SharedMonsterAttributes.MOVEMENT_SPEED).setBaseValue((9.0D + this.luck()) / 42.16D);
    }

    private double luck() {
        return this.rand.nextDouble() + this.rand.nextDouble() + this.rand.nextDouble();
    }

    @Override
    protected void initEntityAI() {
        super.initEntityAI();
        this.tasks.addTask(3, new TemptGoal(this, 1.25D, MountsOfMayhem.ZOMBIE_HORSE_FOOD));
    }

    // ---- spawning ----

    /** It counts as a monster among those that the world lets in, although it is an animal. */
    @Override
    public boolean isCreatureType(EnumCreatureType type, boolean forSpawnCount) {
        return !(forSpawnCount && this.isNoDespawnRequired()) && type == EnumCreatureType.MONSTER;
    }

    @Override
    public boolean getCanSpawnHere() {
        return MountsOfMayhem.canSpawnInTheDark(this);
    }

    @Override
    protected boolean canDespawn() {
        return true;
    }

    @Override
    public void onLivingUpdate() {
        if (this.isEntityAlive() && !this.world.isRemote && this.getArmor().isEmpty() && MountsOfMayhem.isInSun(this) && MountsOfMayhem.isEnabled()) {
            this.setFire(8);
        }
        super.onLivingUpdate();
    }

    // ---- care ----

    @Override
    public boolean processInteract(EntityPlayer player, EnumHand hand) {
        this.enablePersistence();
        ItemStack stack = player.getHeldItem(hand);
        boolean inventory = !this.isChild() && this.isTame() && player.isSneaking();
        if (!MountsOfMayhem.isEnabled() || stack.getItem() instanceof ItemMonsterPlacer || this.isBeingRidden() || inventory) {
            return super.processInteract(player, hand);
        }
        if (this.isBreedingItem(stack)) {
            if (this.handleEating(player, stack)) {
                this.consumeItemFromStack(player, stack);
            }
            return true;
        }
        if (!stack.isEmpty() && !this.isTame()) {
            if (stack.interactWithEntity(player, this, hand)) {
                return true;
            }
            this.makeMad();
            return true;
        }
        if (!this.isChild() && !this.isTame()) {
            this.mountTo(player);
            return true;
        }
        if (this.isArmor(stack) && this.getArmor().isEmpty()) {
            // Like the other horses of this version, which only take armor in their inventory.
            this.openGUI(player);
            return true;
        }
        return super.processInteract(player, hand);
    }

    @Override
    public boolean isBreedingItem(ItemStack stack) {
        return Later.is(stack, MountsOfMayhem.ZOMBIE_HORSE_FOOD);
    }

    @Override
    protected boolean handleEating(EntityPlayer player, ItemStack stack) {
        boolean ate = false;
        if (this.getHealth() < this.getMaxHealth()) {
            this.heal(3.0F);
            ate = true;
        }
        if (!this.isTame() && this.getTemper() < this.getMaxTemper()) {
            ate = true;
            if (!this.world.isRemote) {
                this.increaseTemper(3);
            }
        }
        if (ate) {
            this.world.playSound(null, this.posX, this.posY, this.posZ, ModSounds.ZOMBIE_HORSE_EAT.get(), this.getSoundCategory(), 1.0F, 1.0F + (this.rand.nextFloat() - this.rand.nextFloat()) * 0.2F);
            GameEvent.post(this, GameEvent.EAT);
        }
        return ate;
    }

    @Nullable
    @Override
    public EntityAgeable createChild(EntityAgeable other) {
        return null;
    }

    @Override
    public boolean canBeLeashedTo(EntityPlayer player) {
        return !this.getLeashed() && (this.isTame() || !(Later.firstPassenger(this) instanceof EntityLiving));
    }

    // ---- armor ----

    public ItemStack getArmor() {
        return this.dataManager.get(ARMOR);
    }

    @Override
    public boolean wearsArmor() {
        return true;
    }

    @Override
    public boolean isArmor(ItemStack stack) {
        return HorseArmorType.isHorseArmor(stack);
    }

    @Override
    protected void updateHorseSlots() {
        super.updateHorseSlots();
        if (!this.world.isRemote) {
            ItemStack armor = this.horseChest.getStackInSlot(ARMOR_SLOT);
            if (!ItemStack.areItemStacksEqual(armor, this.getArmor())) {
                this.dataManager.set(ARMOR, armor.copy());
            }
            IAttributeInstance protection = this.getEntityAttribute(SharedMonsterAttributes.ARMOR);
            protection.removeModifier(ARMOR_ID);
            int amount = armor.isEmpty() ? 0 : HorseArmorType.getByItemStack(armor).getProtection();
            if (amount != 0) {
                protection.applyModifier(new AttributeModifier(ARMOR_ID, "Horse armor bonus", amount, 0).setSaved(false));
            }
        }
    }

    @Override
    public void onInventoryChanged(IInventory inventory) {
        ItemStack before = this.getArmor();
        super.onInventoryChanged(inventory);
        if (this.ticksExisted > 20 && !this.getArmor().isEmpty() && !ItemStack.areItemStacksEqual(before, this.getArmor())) {
            this.playSound(SoundEvents.ENTITY_HORSE_ARMOR, 0.5F, 1.0F);
        }
    }

    @Override
    public void writeEntityToNBT(NBTTagCompound tag) {
        super.writeEntityToNBT(tag);
        if (!this.horseChest.getStackInSlot(ARMOR_SLOT).isEmpty()) {
            tag.setTag("ArmorItem", this.horseChest.getStackInSlot(ARMOR_SLOT).writeToNBT(new NBTTagCompound()));
        }
    }

    @Override
    public void readEntityFromNBT(NBTTagCompound tag) {
        super.readEntityFromNBT(tag);
        ItemStack armor = new ItemStack(tag.getCompoundTag("ArmorItem"));
        if (!armor.isEmpty() && this.isArmor(armor)) {
            this.horseChest.setInventorySlotContents(ARMOR_SLOT, armor);
        }
        this.updateHorseSlots();
    }

    @Override
    protected SoundEvent getAngrySound() {
        super.getAngrySound();
        return ModSounds.ZOMBIE_HORSE_ANGRY.get();
    }

    @Override
    protected ResourceLocation getLootTable() {
        return OneTwentyOneMod.id("inject/mounts/zombie_horse");
    }
}
