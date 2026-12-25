package fr.frostbreker.onetwentyone.entity;

import fr.frostbreker.onetwentyone.common.compat.C;
import fr.frostbreker.onetwentyone.compat.GameEvent;
import fr.frostbreker.onetwentyone.init.ModItems;
import fr.frostbreker.onetwentyone.init.ModParticles;
import fr.frostbreker.onetwentyone.init.ModSounds;
import fr.frostbreker.onetwentyone.trial.TrialEvents;
import fr.frostbreker.onetwentyone.util.Later;
import net.minecraft.block.material.EnumPushReaction;
import net.minecraft.entity.Entity;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.projectile.EntityArrow;
import net.minecraft.entity.projectile.EntityPotion;
import net.minecraft.entity.projectile.EntitySmallFireball;
import net.minecraft.entity.projectile.EntitySpectralArrow;
import net.minecraft.entity.projectile.EntityTippedArrow;
import net.minecraft.init.Items;
import net.minecraft.item.ItemArrow;
import net.minecraft.item.ItemPotion;
import net.minecraft.item.ItemSpectralArrow;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;

/** The item that hangs in the air during an ominous trial and then falls on whoever is below. */
public class OminousItemSpawner extends Entity {
    private static final DataParameter<ItemStack> ITEM = EntityDataManager.createKey(OminousItemSpawner.class, DataSerializers.ITEM_STACK);
    private static final int WARNING_TICKS = 36;

    private long dropAfter;

    public OminousItemSpawner(World level) {
        super(level);
        this.setSize(0.25F, 0.25F);
        this.noClip = true;
    }

    public static OminousItemSpawner create(World level, ItemStack stack) {
        OminousItemSpawner spawner = new OminousItemSpawner(level);
        spawner.dropAfter = MathHelper.getInt(level.rand, 60, 120);
        spawner.dataManager.set(ITEM, stack);
        return spawner;
    }

    @Override
    protected void entityInit() {
        this.dataManager.register(ITEM, ItemStack.EMPTY);
    }

    public ItemStack getItem() {
        return this.dataManager.get(ITEM);
    }

    @Override
    public void onUpdate() {
        super.onUpdate();
        if (this.world instanceof WorldServer level) {
            if (this.ticksExisted == this.dropAfter - WARNING_TICKS) {
                level.playSound(null, this.getPosition(), ModSounds.TRIAL_SPAWNER_ABOUT_TO_SPAWN_ITEM.get(), SoundCategory.NEUTRAL, 1.0F, 1.0F);
            }
            if (this.ticksExisted >= this.dropAfter) {
                this.dropItem(level);
                this.setDead();
            }
        } else if (this.world.getTotalWorldTime() % 5L == 0L) {
            for (int i = 1 + this.rand.nextInt(3); i > 0; i--) {
                C.addParticle(this.world, ModParticles.OMINOUS_SPAWNING.get(), this.posX, this.posY, this.posZ, this.scatter(), this.scatter(), this.scatter());
            }
        }
    }

    private double scatter() {
        return 0.4D * (this.rand.nextGaussian() - this.rand.nextGaussian());
    }

    private void dropItem(WorldServer level) {
        ItemStack stack = this.getItem();
        if (stack.isEmpty()) {
            return;
        }
        Entity dropped = this.projectile(level, stack);
        if (dropped == null) {
            dropped = new EntityItem(level, this.posX, this.posY, this.posZ, stack.copy());
        }
        level.spawnEntity(dropped);
        TrialEvents.send(level, TrialEvents.SPAWN_ITEM, this.getPosition(), 1);
        GameEvent.post(level, dropped, GameEvent.ENTITY_PLACE, this.getPosition());
        this.dataManager.set(ITEM, ItemStack.EMPTY);
    }

    /** Potions, arrows and charges come down as a dispenser would shoot them; null for anything else. */
    private Entity projectile(WorldServer level, ItemStack stack) {
        int sound = 1002;
        Entity projectile;
        if (stack.getItem() instanceof ItemPotion && stack.getItem() != Items.POTIONITEM) {
            EntityPotion potion = new EntityPotion(level, this.posX, this.posY, this.posZ, stack);
            potion.shoot(0.0D, -1.0D, 0.0D, 1.375F, 3.0F);
            projectile = potion;
        } else if (stack.getItem() instanceof ItemArrow) {
            EntityArrow arrow;
            if (stack.getItem() instanceof ItemSpectralArrow) {
                arrow = new EntitySpectralArrow(level, this.posX, this.posY, this.posZ);
            } else {
                EntityTippedArrow tipped = new EntityTippedArrow(level, this.posX, this.posY, this.posZ);
                tipped.setPotionEffect(stack);
                arrow = tipped;
            }
            arrow.pickupStatus = EntityArrow.PickupStatus.ALLOWED;
            arrow.shoot(0.0D, -1.0D, 0.0D, 1.1F, 6.0F);
            projectile = arrow;
        } else if (Later.is(stack, Items.FIRE_CHARGE)) {
            projectile = new EntitySmallFireball(level, this.posX, this.posY, this.posZ, 0.0D, -1.0D, 0.0D);
            sound = 1018;
        } else if (Later.is(stack, ModItems.WIND_CHARGE.get())) {
            WindCharge charge = new WindCharge(level, this.posX, this.posY, this.posZ);
            C.setDeltaMovement(charge, new Vec3d(Later.triangle(this.rand, 0.0D, 0.115D), Later.triangle(this.rand, -1.0D, 0.115D), Later.triangle(this.rand, 0.0D, 0.115D)));
            charge.setOwner(this);
            projectile = charge;
            sound = 1018;
        } else {
            return null;
        }
        level.playEvent(sound, this.getPosition(), 0);
        return projectile;
    }

    @Override
    protected void readEntityFromNBT(NBTTagCompound tag) {
        this.dataManager.set(ITEM, new ItemStack(tag.getCompoundTag("item")));
        this.dropAfter = tag.getLong("spawn_item_after_ticks");
    }

    @Override
    protected void writeEntityToNBT(NBTTagCompound tag) {
        if (!this.getItem().isEmpty()) {
            tag.setTag("item", this.getItem().writeToNBT(new NBTTagCompound()));
        }
        tag.setLong("spawn_item_after_ticks", this.dropAfter);
    }

    @Override
    protected boolean canFitPassenger(Entity passenger) {
        return false;
    }

    @Override
    public EnumPushReaction getPushReaction() {
        return EnumPushReaction.IGNORE;
    }

    @Override
    public boolean doesEntityNotTriggerPressurePlate() {
        return true;
    }
}
