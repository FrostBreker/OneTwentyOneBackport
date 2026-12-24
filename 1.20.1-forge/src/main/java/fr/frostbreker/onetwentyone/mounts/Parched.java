package fr.frostbreker.onetwentyone.mounts;

import fr.frostbreker.onetwentyone.init.ModSounds;
import fr.frostbreker.onetwentyone.mixin.AbstractSkeletonAccessor;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.Difficulty;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.AbstractSkeleton;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.Arrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** The skeleton of the deserts: the sun does not hurt it, and its arrows weaken. */
public class Parched extends AbstractSkeleton {
    public Parched(EntityType<? extends AbstractSkeleton> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return AbstractSkeleton.createAttributes().add(Attributes.MAX_HEALTH, 16.0D);
    }

    @Override
    protected AbstractArrow getArrow(ItemStack ammunition, float power) {
        AbstractArrow arrow = super.getArrow(ammunition, power);
        if (arrow instanceof Arrow tipped) {
            tipped.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 600));
        }
        return arrow;
    }

    /** It waits 70 ticks between two arrows, and 50 in hard. */
    @Override
    public void reassessWeaponGoal() {
        super.reassessWeaponGoal();
        if (this.level() != null && !this.level().isClientSide) {
            ((AbstractSkeletonAccessor) this).getBowGoal().setMinAttackInterval(this.level().getDifficulty() == Difficulty.HARD ? 50 : 70);
        }
    }

    @Override
    public boolean canBeAffected(MobEffectInstance effect) {
        return effect.getEffect() != MobEffects.WEAKNESS && super.canBeAffected(effect);
    }

    @Override
    protected boolean isSunBurnTick() {
        return false;
    }

    @Override
    protected SoundEvent getStepSound() {
        return ModSounds.PARCHED_STEP.get();
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return ModSounds.PARCHED_AMBIENT.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return ModSounds.PARCHED_HURT.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.PARCHED_DEATH.get();
    }
}
