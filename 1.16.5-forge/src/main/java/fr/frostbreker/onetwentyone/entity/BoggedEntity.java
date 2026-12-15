package fr.frostbreker.onetwentyone.entity;

import fr.frostbreker.onetwentyone.init.ModSounds;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ai.attributes.AttributeModifierMap;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.monster.AbstractSkeletonEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.projectile.AbstractArrowEntity;
import net.minecraft.entity.projectile.ArrowEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.potion.EffectInstance;
import net.minecraft.potion.Effects;
import net.minecraft.util.ActionResultType;
import net.minecraft.util.DamageSource;
import net.minecraft.util.Hand;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.SoundEvents;
import net.minecraft.world.World;

public class BoggedEntity extends AbstractSkeletonEntity {
    private static final DataParameter<Boolean> SHEARED =
            EntityDataManager.defineId(BoggedEntity.class, DataSerializers.BOOLEAN);

    public BoggedEntity(EntityType<? extends AbstractSkeletonEntity> type, World level) {
        super(type, level);
    }

    public static AttributeModifierMap.MutableAttribute createAttributes() {
        return AbstractSkeletonEntity.createAttributes().add(Attributes.MAX_HEALTH, 16.0);
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(SHEARED, false);
    }

    public boolean isSheared() { return this.entityData.get(SHEARED); }
    public void setSheared(boolean sheared) { this.entityData.set(SHEARED, sheared); }

    @Override
    protected ActionResultType mobInteract(PlayerEntity player, Hand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (stack.getItem() == Items.SHEARS && !this.isSheared()) {
            if (!this.level.isClientSide) {
                this.setSheared(true);
                this.playSound(SoundEvents.SHEEP_SHEAR, 1.0F, 1.0F);
                this.spawnAtLocation(Items.RED_MUSHROOM);
                this.spawnAtLocation(Items.BROWN_MUSHROOM);
                stack.hurtAndBreak(1, player, p -> p.broadcastBreakEvent(hand));
            }
            return ActionResultType.sidedSuccess(this.level.isClientSide);
        }
        return super.mobInteract(player, hand);
    }

    @Override
    protected AbstractArrowEntity getArrow(ItemStack arrowStack, float distanceFactor) {
        AbstractArrowEntity arrow = super.getArrow(arrowStack, distanceFactor);
        if (arrow instanceof ArrowEntity) {
            ((ArrowEntity) arrow).addEffect(new EffectInstance(Effects.POISON, 100, 0));
        }
        return arrow;
    }

    @Override
    public void addAdditionalSaveData(CompoundNBT tag) {
        super.addAdditionalSaveData(tag);
        tag.putBoolean("sheared", this.isSheared());
    }

    @Override
    public void readAdditionalSaveData(CompoundNBT tag) {
        super.readAdditionalSaveData(tag);
        this.setSheared(tag.getBoolean("sheared"));
    }

    @Override
    protected SoundEvent getStepSound() { return ModSounds.BOGGED_STEP.get(); }
    @Override
    protected SoundEvent getAmbientSound() { return ModSounds.BOGGED_AMBIENT.get(); }
    @Override
    protected SoundEvent getHurtSound(DamageSource source) { return ModSounds.BOGGED_HURT.get(); }
    @Override
    protected SoundEvent getDeathSound() { return ModSounds.BOGGED_DEATH.get(); }

    /** Vanilla 1.21: the bogged shoots slower than a skeleton (50 ticks on hard, 70 otherwise). */
    @Override
    public void reassessWeaponGoal() {
        super.reassessWeaponGoal();
        if (this.level == null || this.level.isClientSide) return;
        try {
            for (java.lang.reflect.Field f : net.minecraft.entity.monster.AbstractSkeletonEntity.class.getDeclaredFields()) {
                if (net.minecraft.entity.ai.goal.RangedBowAttackGoal.class.isAssignableFrom(f.getType())) {
                    f.setAccessible(true);
                    Object g = f.get(this);
                    if (g != null) {
                        ((net.minecraft.entity.ai.goal.RangedBowAttackGoal<?>) g).setMinAttackInterval(this.level.getDifficulty() == net.minecraft.world.Difficulty.HARD ? 50 : 70);
                    }
                    return;
                }
            }
        } catch (ReflectiveOperationException ignored) {
            // keep the skeleton fire rate if the field cannot be read
        }
    }
}
