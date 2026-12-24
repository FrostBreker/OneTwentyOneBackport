package fr.frostbreker.onetwentyone.entity;

import fr.frostbreker.onetwentyone.init.ModEntities;
import fr.frostbreker.onetwentyone.init.ModItems;
import fr.frostbreker.onetwentyone.init.ModParticles;
import fr.frostbreker.onetwentyone.init.ModSounds;
import fr.frostbreker.onetwentyone.trial.TrialEvents;
import fr.frostbreker.onetwentyone.util.Later;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundAddEntityPacket;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.SmallFireball;
import net.minecraft.world.entity.projectile.ThrownPotion;
import net.minecraft.world.item.ArrowItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ThrowablePotionItem;
import net.minecraft.world.item.alchemy.PotionUtils;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.phys.Vec3;

/** The item that hangs in the air during an ominous trial and then falls on whoever is below. */
public class OminousItemSpawner extends Entity {
    private static final EntityDataAccessor<ItemStack> ITEM = SynchedEntityData.defineId(OminousItemSpawner.class, EntityDataSerializers.ITEM_STACK);
    private static final int WARNING_TICKS = 36;

    private long dropAfter;

    public OminousItemSpawner(EntityType<? extends OminousItemSpawner> type, Level level) {
        super(type, level);
        this.noPhysics = true;
    }

    public static OminousItemSpawner create(Level level, ItemStack stack) {
        OminousItemSpawner spawner = new OminousItemSpawner(ModEntities.OMINOUS_ITEM_SPAWNER.get(), level);
        spawner.dropAfter = Mth.nextInt(level.random, 60, 120);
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
        if (this.level instanceof ServerLevel level) {
            if (this.tickCount == this.dropAfter - WARNING_TICKS) {
                level.playSound(null, this.blockPosition(), ModSounds.TRIAL_SPAWNER_ABOUT_TO_SPAWN_ITEM.get(), SoundSource.NEUTRAL, 1.0F, 1.0F);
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

    private void dropItem(ServerLevel level) {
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
        level.gameEvent(dropped, GameEvent.ENTITY_PLACE, this.blockPosition());
        this.entityData.set(ITEM, ItemStack.EMPTY);
    }

    /** Potions, arrows and charges come down as a dispenser would shoot them; null for anything else. */
    private Projectile projectile(ServerLevel level, ItemStack stack) {
        Projectile projectile;
        float power = 1.1F;
        float uncertainty = 6.0F;
        int sound = 1002;
        if (stack.getItem() instanceof ThrowablePotionItem) {
            ThrownPotion potion = new ThrownPotion(level, this.getX(), this.getY(), this.getZ());
            potion.setItem(stack);
            projectile = potion;
            power = 1.375F;
            uncertainty = 3.0F;
        } else if (stack.getItem() instanceof ArrowItem) {
            net.minecraft.world.entity.projectile.Arrow arrow = new net.minecraft.world.entity.projectile.Arrow(level, this.getX(), this.getY(), this.getZ());
            if (!PotionUtils.getMobEffects(stack).isEmpty()) {
                arrow.setEffectsFromItem(stack);
            }
            arrow.pickup = AbstractArrow.Pickup.ALLOWED;
            projectile = arrow;
        } else if (stack.is(Items.FIRE_CHARGE)) {
            projectile = new SmallFireball(level, this.getX(), this.getY(), this.getZ(), 0.0D, -1.0D, 0.0D);
            power = 0.0F;
            sound = 1018;
        } else if (stack.is(ModItems.WIND_CHARGE.get())) {
            projectile = new WindCharge(level, this.getX(), this.getY(), this.getZ());
            projectile.setDeltaMovement(new Vec3(Later.triangle(this.random, 0.0D, 0.115D), Later.triangle(this.random, -1.0D, 0.115D), Later.triangle(this.random, 0.0D, 0.115D)));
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
    protected void readAdditionalSaveData(CompoundTag tag) {
        this.entityData.set(ITEM, ItemStack.of(tag.getCompound("item")));
        this.dropAfter = tag.getLong("spawn_item_after_ticks");
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        if (!this.getItem().isEmpty()) {
            tag.put("item", this.getItem().save(new CompoundTag()));
        }
        tag.putLong("spawn_item_after_ticks", this.dropAfter);
    }

    @Override
    protected boolean canAddPassenger(Entity passenger) {
        return false;
    }

    @Override
    public Packet<?> getAddEntityPacket() {
        return new ClientboundAddEntityPacket(this);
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
