package fr.frostbreker.onetwentyone.mounts;

import fr.frostbreker.onetwentyone.init.ModSounds;
import fr.frostbreker.onetwentyone.mixin.AbstractSkeletonAccessor;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ai.attributes.AttributeModifierMap;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.monster.AbstractSkeletonEntity;
import net.minecraft.entity.projectile.AbstractArrowEntity;
import net.minecraft.entity.projectile.ArrowEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.EffectInstance;
import net.minecraft.potion.Effects;
import net.minecraft.util.DamageSource;
import net.minecraft.util.SoundEvent;
import net.minecraft.world.Difficulty;
import net.minecraft.world.World;

/** The skeleton of the deserts: the sun does not hurt it, and its arrows weaken. */
public class Parched extends AbstractSkeletonEntity {
    public Parched(EntityType<? extends AbstractSkeletonEntity> type, World level) {
        super(type, level);
    }

    public static AttributeModifierMap.MutableAttribute createAttributes() {
        return AbstractSkeletonEntity.createAttributes().add(Attributes.MAX_HEALTH, 16.0D);
    }

    @Override
    protected AbstractArrowEntity getArrow(ItemStack ammunition, float power) {
        AbstractArrowEntity arrow = super.getArrow(ammunition, power);
        if (arrow instanceof ArrowEntity tipped) {
            tipped.addEffect(new EffectInstance(Effects.WEAKNESS, 600));
        }
        return arrow;
    }

    /** It waits 70 ticks between two arrows, and 50 in hard. */
    @Override
    public void reassessWeaponGoal() {
        super.reassessWeaponGoal();
        if (this.level != null && !this.level.isClientSide) {
            ((AbstractSkeletonAccessor) this).getBowGoal().setMinAttackInterval(this.level.getDifficulty() == Difficulty.HARD ? 50 : 70);
        }
    }

    @Override
    public boolean canBeAffected(EffectInstance effect) {
        return effect.getEffect() != Effects.WEAKNESS && super.canBeAffected(effect);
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
