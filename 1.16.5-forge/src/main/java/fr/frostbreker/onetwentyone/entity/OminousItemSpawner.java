package fr.frostbreker.onetwentyone.entity;

import fr.frostbreker.onetwentyone.compat.GameEvent;
import fr.frostbreker.onetwentyone.init.ModEntities;
import fr.frostbreker.onetwentyone.init.ModItems;
import fr.frostbreker.onetwentyone.init.ModParticles;
import fr.frostbreker.onetwentyone.init.ModSounds;
import fr.frostbreker.onetwentyone.trial.TrialEvents;
import fr.frostbreker.onetwentyone.util.Later;
import net.minecraft.block.material.PushReaction;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.item.ItemEntity;
import net.minecraft.entity.projectile.AbstractArrowEntity;
import net.minecraft.entity.projectile.PotionEntity;
import net.minecraft.entity.projectile.ProjectileEntity;
import net.minecraft.entity.projectile.SmallFireballEntity;
import net.minecraft.item.ArrowItem;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.ThrowablePotionItem;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.network.IPacket;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.potion.PotionUtils;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.world.World;
import net.minecraft.world.server.ServerWorld;
import net.minecraftforge.fml.network.NetworkHooks;

/** The item that hangs in the air during an ominous trial and then falls on whoever is below. */
public class OminousItemSpawner extends Entity {
    private static final DataParameter<ItemStack> ITEM = EntityDataManager.defineId(OminousItemSpawner.class, DataSerializers.ITEM_STACK);
    private static final int WARNING_TICKS = 36;

    private long dropAfter;

    public OminousItemSpawner(EntityType<? extends OminousItemSpawner> type, World level) {
        super(type, level);
        this.noPhysics = true;
    }

    public static OminousItemSpawner create(World level, ItemStack stack) {
        OminousItemSpawner spawner = new OminousItemSpawner(ModEntities.OMINOUS_ITEM_SPAWNER.get(), level);
        spawner.dropAfter = MathHelper.nextInt(level.random, 60, 120);
        spawner.entityData.set(ITEM, stack);
        return spawner;
    }

    @Override
    protected void defineSynchedData() {
        this.entityData.define(ITEM, ItemStack.EMPTY);
    }

    public ItemStack getItem() {
        return this.entityData.get(ITEM);
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level instanceof ServerWorld level) {
            if (this.tickCount == this.dropAfter - WARNING_TICKS) {
                level.playSound(null, this.blockPosition(), ModSounds.TRIAL_SPAWNER_ABOUT_TO_SPAWN_ITEM.get(), SoundCategory.NEUTRAL, 1.0F, 1.0F);
            }
            if (this.tickCount >= this.dropAfter) {
                this.dropItem(level);
                this.kill();
            }
        } else if (this.level.getGameTime() % 5L == 0L) {
            for (int i = 1 + this.random.nextInt(3); i > 0; i--) {
                this.level.addParticle(ModParticles.OMINOUS_SPAWNING.get(), this.getX(), this.getY(), this.getZ(), this.scatter(), this.scatter(), this.scatter());
            }
        }
    }

    private double scatter() {
        return 0.4D * (this.random.nextGaussian() - this.random.nextGaussian());
    }

    private void dropItem(ServerWorld level) {
        ItemStack stack = this.getItem();
        if (stack.isEmpty()) {
            return;
        }
        Entity dropped = this.projectile(level, stack);
        if (dropped == null) {
            dropped = new ItemEntity(level, this.getX(), this.getY(), this.getZ(), stack.copy());
        }
        level.addFreshEntity(dropped);
        TrialEvents.send(level, TrialEvents.SPAWN_ITEM, this.blockPosition(), 1);
        GameEvent.post(level, dropped, GameEvent.ENTITY_PLACE, this.blockPosition());
        this.entityData.set(ITEM, ItemStack.EMPTY);
    }

    /** Potions, arrows and charges come down as a dispenser would shoot them; null for anything else. */
    private ProjectileEntity projectile(ServerWorld level, ItemStack stack) {
        ProjectileEntity projectile;
        float power = 1.1F;
        float uncertainty = 6.0F;
        int sound = 1002;
        if (stack.getItem() instanceof ThrowablePotionItem) {
            PotionEntity potion = new PotionEntity(level, this.getX(), this.getY(), this.getZ());
            potion.setItem(stack);
            projectile = potion;
            power = 1.375F;
            uncertainty = 3.0F;
        } else if (stack.getItem() instanceof ArrowItem) {
            net.minecraft.entity.projectile.ArrowEntity arrow = new net.minecraft.entity.projectile.ArrowEntity(level, this.getX(), this.getY(), this.getZ());
            if (!PotionUtils.getMobEffects(stack).isEmpty()) {
                arrow.setEffectsFromItem(stack);
            }
            arrow.pickup = AbstractArrowEntity.PickupStatus.ALLOWED;
            projectile = arrow;
        } else if (Later.is(stack, Items.FIRE_CHARGE)) {
            projectile = new SmallFireballEntity(level, this.getX(), this.getY(), this.getZ(), 0.0D, -1.0D, 0.0D);
            power = 0.0F;
            sound = 1018;
        } else if (Later.is(stack, ModItems.WIND_CHARGE.get())) {
            projectile = new WindCharge(level, this.getX(), this.getY(), this.getZ());
            projectile.setDeltaMovement(new Vector3d(Later.triangle(this.random, 0.0D, 0.115D), Later.triangle(this.random, -1.0D, 0.115D), Later.triangle(this.random, 0.0D, 0.115D)));
            power = 0.0F;
            sound = 1018;
        } else {
            return null;
        }
        if (power > 0.0F) {
            projectile.shoot(0.0D, -1.0D, 0.0D, power, uncertainty);
        }
        projectile.setOwner(this);
        level.levelEvent(sound, this.blockPosition(), 0);
        return projectile;
    }

    @Override
    protected void readAdditionalSaveData(CompoundNBT tag) {
        this.entityData.set(ITEM, ItemStack.of(tag.getCompound("item")));
        this.dropAfter = tag.getLong("spawn_item_after_ticks");
    }

    @Override
    protected void addAdditionalSaveData(CompoundNBT tag) {
        if (!this.getItem().isEmpty()) {
            tag.put("item", this.getItem().save(new CompoundNBT()));
        }
        tag.putLong("spawn_item_after_ticks", this.dropAfter);
    }

    @Override
    protected boolean canAddPassenger(Entity passenger) {
        return false;
    }

    @Override
    public IPacket<?> getAddEntityPacket() {
        return NetworkHooks.getEntitySpawningPacket(this);
    }

    @Override
    public PushReaction getPistonPushReaction() {
        return PushReaction.IGNORE;
    }

    @Override
    public boolean isIgnoringBlockTriggers() {
        return true;
    }
}
