package fr.frostbreker.onetwentyone.entity;

import fr.frostbreker.onetwentyone.init.ModItems;
import fr.frostbreker.onetwentyone.init.ModSounds;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.RangedAttackGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.monster.RangedAttackMob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * Minecraft 1.21 Breeze: agile wind elemental mob that leaps around, deflects projectiles,
 * fires Wind Charges, and drops Breeze Rods.
 */
public class BreezeEntity extends Monster implements RangedAttackMob {
    private int jumpCooldown = 40;

    public BreezeEntity(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        this.xpReward = 10;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 30.0)
                .add(Attributes.MOVEMENT_SPEED, 0.34)
                .add(Attributes.FOLLOW_RANGE, 24.0)
                .add(Attributes.ATTACK_DAMAGE, 3.0);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(1, new FloatGoal(this));
        this.goalSelector.addGoal(2, new RangedAttackGoal(this, 1.0, 35, 16.0F));
        this.goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 0.9));
        this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 12.0F));
        this.goalSelector.addGoal(7, new RandomLookAroundGoal(this));

        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (!this.level().isClientSide && this.getTarget() != null && this.onGround()) {
            if (--jumpCooldown <= 0) {
                jumpCooldown = 40 + this.random.nextInt(30);
                Vec3 toTarget = this.getTarget().position().subtract(this.position()).normalize();
                double strafe = (this.random.nextBoolean() ? 1 : -1) * 0.45;
                this.setDeltaMovement(toTarget.x * 0.4 - toTarget.z * strafe, 0.65, toTarget.z * 0.4 + toTarget.x * strafe);
                this.playSound(ModSounds.BREEZE_JUMP.get(), 0.9F, 1.0F);
            }
        }
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        // Breeze deflects arrows and non-wind projectiles
        if (source.getDirectEntity() instanceof Projectile proj && !(proj instanceof WindChargeProjectile)) {
            proj.setDeltaMovement(proj.getDeltaMovement().scale(-1.0));
            this.playSound(ModSounds.BREEZE_DEFLECT.get(), 1.0F, 1.0F);
            return false;
        }
        return super.hurt(source, amount);
    }

    @Override
    public boolean causeFallDamage(float fallDistance, float multiplier, DamageSource source) {
        return false; // Immune to fall damage
    }

    @Override
    public void performRangedAttack(LivingEntity target, float velocity) {
        WindChargeProjectile projectile = new WindChargeProjectile(this.level(), this);
        double dx = target.getX() - this.getX();
        double dy = target.getY(0.4) - projectile.getY();
        double dz = target.getZ() - this.getZ();
        projectile.shoot(dx, dy, dz, 1.1F, 4.0F);
        this.playSound(ModSounds.BREEZE_SHOOT.get(), 1.0F, 1.0F);
        this.level().addFreshEntity(projectile);
    }

    @Override
    protected void dropCustomDeathLoot(DamageSource source, int looting, boolean recentlyHit) {
        super.dropCustomDeathLoot(source, looting, recentlyHit);
        int count = 1 + this.random.nextInt(2 + looting);
        this.spawnAtLocation(ModItems.BREEZE_ROD.get(), count);
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return ModSounds.BREEZE_IDLE.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return ModSounds.BREEZE_HURT.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.BREEZE_DEATH.get();
    }
}
