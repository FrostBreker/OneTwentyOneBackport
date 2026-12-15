package fr.frostbreker.onetwentyone.entity;

import fr.frostbreker.onetwentyone.init.ModItems;
import fr.frostbreker.onetwentyone.init.ModSounds;
import net.minecraft.entity.EntityAgeable;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.EntityAIFollowParent;
import net.minecraft.entity.ai.EntityAILookIdle;
import net.minecraft.entity.ai.EntityAIMate;
import net.minecraft.entity.ai.EntityAIPanic;
import net.minecraft.entity.ai.EntityAISwimming;
import net.minecraft.entity.ai.EntityAITempt;
import net.minecraft.entity.ai.EntityAIWanderAvoidWater;
import net.minecraft.entity.ai.EntityAIWatchClosest;
import net.minecraft.entity.passive.EntityAnimal;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.util.DamageSource;
import net.minecraft.util.SoundEvent;
import net.minecraft.world.World;

import javax.annotation.Nullable;

public class EntityArmadillo extends EntityAnimal {
    private static final DataParameter<Boolean> ROLLED_UP = EntityDataManager.createKey(EntityArmadillo.class, DataSerializers.BOOLEAN);
    private int scuteTimer = 6000;
    private int unrollTimer = 0;

    public EntityArmadillo(World worldIn) {
        super(worldIn);
        this.setSize(0.7F, 0.65F);
        this.scuteTimer = 6000 + this.rand.nextInt(6000);
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        this.getEntityAttribute(SharedMonsterAttributes.MAX_HEALTH).setBaseValue(12.0);
        this.getEntityAttribute(SharedMonsterAttributes.MOVEMENT_SPEED).setBaseValue(0.14);
    }

    @Override
    protected void entityInit() {
        super.entityInit();
        this.dataManager.register(ROLLED_UP, false);
    }

    public boolean isRolledUp() { return this.dataManager.get(ROLLED_UP); }
    public void setRolledUp(boolean r) { this.dataManager.set(ROLLED_UP, r); if (r) unrollTimer = 80; }

    @Override
    protected void initEntityAI() {
        this.tasks.addTask(0, new EntityAISwimming(this));
        this.tasks.addTask(1, new EntityAIPanic(this, 2.0));
        this.tasks.addTask(2, new EntityAIMate(this, 1.0));
        this.tasks.addTask(3, new EntityAITempt(this, 1.25, Items.SPIDER_EYE, false));
        this.tasks.addTask(4, new EntityAIFollowParent(this, 1.25));
        this.tasks.addTask(5, new EntityAIWanderAvoidWater(this, 1.0));
        this.tasks.addTask(6, new EntityAIWatchClosest(this, EntityPlayer.class, 6.0F));
        this.tasks.addTask(7, new EntityAILookIdle(this));
    }

    @Override
    public void onLivingUpdate() {
        super.onLivingUpdate();
        if (!world.isRemote && isEntityAlive() && !isChild()) {
            if (--scuteTimer <= 0) {
                this.dropItem(ModItems.ARMADILLO_SCUTE, 1);
                this.playSound(ModSounds.ARMADILLO_SCUTE_DROP, 1.0F, 1.0F);
                scuteTimer = 6000 + rand.nextInt(6000);
            }
            if (this.ticksExisted % 10 == 0 && isThreatened()) {
                // Vanilla: stay rolled up while a threat is within 7 blocks
                if (!isRolledUp()) {
                    setRolledUp(true);
                    playSound(ModSounds.ARMADILLO_ROLL, 1.0F, 1.0F);
                } else {
                    unrollTimer = 80;
                }
            }
            if (isRolledUp()) this.getNavigator().clearPath();
            if (isRolledUp() && --unrollTimer <= 0) setRolledUp(false);
        }
    }

    /** Vanilla armadillo threats: undead mobs, and players that sprint or ride, within 7 blocks. */
    private boolean isThreatened() {
        return !world.getEntitiesWithinAABB(net.minecraft.entity.EntityLivingBase.class, this.getEntityBoundingBox().grow(7.0D), e -> {
            if (e == this || e == null || !e.isEntityAlive()) return false;
            if (e.isEntityUndead()) return true;
            if (e instanceof EntityPlayer) {
                EntityPlayer pl = (EntityPlayer) e;
                return !pl.isSpectator() && !pl.isCreative() && (pl.isSprinting() || pl.isRiding());
            }
            return false;
        }).isEmpty();
    }

    @Override
    public boolean attackEntityFrom(DamageSource source, float amount) {
        if (isRolledUp()) {
            amount = Math.max(0.0F, (amount - 1.0F) * 0.5F);
        }
        // Vanilla: a hurt armadillo that is not rolled up panics (EntityAIPanic) instead of rolling up
        return super.attackEntityFrom(source, amount);
    }

    @Override public boolean isBreedingItem(ItemStack stack) { return stack.getItem() == Items.SPIDER_EYE; }

    @Nullable
    @Override
    public EntityAgeable createChild(EntityAgeable ageable) { return new EntityArmadillo(this.world); }

    @Override public void writeEntityToNBT(NBTTagCompound tag) { super.writeEntityToNBT(tag); tag.setInteger("scute", scuteTimer); tag.setBoolean("rolled", isRolledUp()); }
    @Override public void readEntityFromNBT(NBTTagCompound tag) { super.readEntityFromNBT(tag); if (tag.hasKey("scute")) scuteTimer = tag.getInteger("scute"); setRolledUp(tag.getBoolean("rolled")); }

    @Override protected SoundEvent getAmbientSound() { return ModSounds.ARMADILLO_AMBIENT; }
    @Override protected SoundEvent getHurtSound(DamageSource source) { return ModSounds.ARMADILLO_HURT; }
    @Override protected SoundEvent getDeathSound() { return ModSounds.ARMADILLO_DEATH; }
}
