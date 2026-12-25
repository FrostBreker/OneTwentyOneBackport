package fr.frostbreker.onetwentyone.mounts;

import fr.frostbreker.onetwentyone.OneTwentyOneMod;
import fr.frostbreker.onetwentyone.common.compat.AttributeModifierMap;
import fr.frostbreker.onetwentyone.init.ModSounds;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.EntityAIAttackRangedBow;
import net.minecraft.entity.monster.AbstractSkeleton;
import net.minecraft.entity.projectile.EntityArrow;
import net.minecraft.entity.projectile.EntityTippedArrow;
import net.minecraft.init.MobEffects;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.DamageSource;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.EnumDifficulty;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.ReflectionHelper;

/** The skeleton of the deserts: the sun does not hurt it, and its arrows weaken. */
public class Parched extends AbstractSkeleton {
    private boolean isShaded;

    public Parched(World level) {
        super(level);
        this.setSize(0.6F, 1.99F);
    }

    public static AttributeModifierMap.MutableAttribute createAttributes() {
        return new AttributeModifierMap.MutableAttribute().add(SharedMonsterAttributes.MAX_HEALTH, 16.0D);
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        createAttributes().apply(this);
    }

    @Override
    protected EntityArrow getArrow(float power) {
        EntityArrow arrow = super.getArrow(power);
        if (arrow instanceof EntityTippedArrow tipped) {
            tipped.addEffect(new PotionEffect(MobEffects.WEAKNESS, 600));
        }
        return arrow;
    }

    /** It waits 70 ticks between two arrows, and 50 in hard. */
    @Override
    public void setCombatTask() {
        super.setCombatTask();
        if (this.world != null && !this.world.isRemote) {
            EntityAIAttackRangedBow<AbstractSkeleton> bow = ReflectionHelper.getPrivateValue(AbstractSkeleton.class, this, "aiArrowAttack", "field_85037_d");
            if (bow != null) {
                bow.setAttackCooldown(this.world.getDifficulty() == EnumDifficulty.HARD ? 50 : 70);
            }
        }
    }

    @Override
    public boolean isPotionApplicable(PotionEffect effect) {
        return effect.getPotion() != MobEffects.WEAKNESS && super.isPotionApplicable(effect);
    }

    /** The game asks for the light only to burn the skeletons of the day. */
    @Override
    public void onLivingUpdate() {
        this.isShaded = true;
        super.onLivingUpdate();
        this.isShaded = false;
    }

    @Override
    public float getBrightness() {
        return this.isShaded ? 0.0F : super.getBrightness();
    }

    @Override
    public boolean getCanSpawnHere() {
        return super.getCanSpawnHere() && this.world.canSeeSky(new BlockPos(this));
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

    @Override
    protected ResourceLocation getLootTable() {
        return OneTwentyOneMod.id("entities/parched");
    }
}
