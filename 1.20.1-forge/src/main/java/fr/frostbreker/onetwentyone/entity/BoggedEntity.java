package fr.frostbreker.onetwentyone.entity;

import fr.frostbreker.onetwentyone.init.ModSounds;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.AbstractSkeleton;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.Arrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;

/**
 * Minecraft 1.21 Bogged: mossy swamp/Trial Chamber skeleton variant with 16 HP,
 * Poison arrows, and shearable mushrooms.
 */
public class BoggedEntity extends AbstractSkeleton {
    private static final EntityDataAccessor<Boolean> SHEARED =
            SynchedEntityData.defineId(BoggedEntity.class, EntityDataSerializers.BOOLEAN);

    public BoggedEntity(EntityType<? extends AbstractSkeleton> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return AbstractSkeleton.createAttributes()
                .add(Attributes.MAX_HEALTH, 16.0);
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(SHEARED, false);
    }

    public boolean isSheared() {
        return this.entityData.get(SHEARED);
    }

    public void setSheared(boolean sheared) {
        this.entityData.set(SHEARED, sheared);
    }

    @Override
    protected InteractionResult mobInteract(Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (stack.is(Items.SHEARS) && !this.isSheared()) {
            if (!this.level().isClientSide) {
                this.setSheared(true);
                this.playSound(SoundEvents.SHEEP_SHEAR, 1.0F, 1.0F);
                this.spawnAtLocation(Items.RED_MUSHROOM);
                this.spawnAtLocation(Items.BROWN_MUSHROOM);
                stack.hurtAndBreak(1, player, p -> p.broadcastBreakEvent(hand));
            }
            return InteractionResult.sidedSuccess(this.level().isClientSide);
        }
        return super.mobInteract(player, hand);
    }

    @Override
    protected AbstractArrow getArrow(ItemStack arrowStack, float distanceFactor) {
        AbstractArrow arrow = super.getArrow(arrowStack, distanceFactor);
        if (arrow instanceof Arrow tipped) {
            tipped.addEffect(new MobEffectInstance(MobEffects.POISON, 100, 0));
        }
        return arrow;
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putBoolean("sheared", this.isSheared());
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.setSheared(tag.getBoolean("sheared"));
    }

    @Override
    protected SoundEvent getStepSound() {
        return ModSounds.BOGGED_STEP.get();
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return ModSounds.BOGGED_AMBIENT.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return ModSounds.BOGGED_HURT.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.BOGGED_DEATH.get();
    }

    /** Vanilla 1.21: the bogged shoots slower than a skeleton (50 ticks on hard, 70 otherwise). */
    @Override
    public void reassessWeaponGoal() {
        super.reassessWeaponGoal();
        if (this.level() == null || this.level().isClientSide) return;
        try {
            for (java.lang.reflect.Field f : net.minecraft.world.entity.monster.AbstractSkeleton.class.getDeclaredFields()) {
                if (net.minecraft.world.entity.ai.goal.RangedBowAttackGoal.class.isAssignableFrom(f.getType())) {
                    f.setAccessible(true);
                    Object g = f.get(this);
                    if (g != null) {
                        ((net.minecraft.world.entity.ai.goal.RangedBowAttackGoal<?>) g).setMinAttackInterval(this.level().getDifficulty() == net.minecraft.world.Difficulty.HARD ? 50 : 70);
                    }
                    return;
                }
            }
        } catch (ReflectiveOperationException ignored) {
            // keep the skeleton fire rate if the field cannot be read
        }
    }
}
