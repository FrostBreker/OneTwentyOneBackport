package fr.frostbreker.onetwentyone.entity;

import fr.frostbreker.onetwentyone.init.ModItems;
import fr.frostbreker.onetwentyone.init.ModSounds;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.IRangedAttackMob;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.attributes.AttributeModifierMap;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.ai.goal.HurtByTargetGoal;
import net.minecraft.entity.ai.goal.LookAtGoal;
import net.minecraft.entity.ai.goal.LookRandomlyGoal;
import net.minecraft.entity.ai.goal.NearestAttackableTargetGoal;
import net.minecraft.entity.ai.goal.RangedAttackGoal;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.ai.goal.WaterAvoidingRandomWalkingGoal;
import net.minecraft.entity.monster.MonsterEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.projectile.ProjectileEntity;
import net.minecraft.util.DamageSource;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.world.World;

public class BreezeEntity extends MonsterEntity implements IRangedAttackMob {
    private int jumpCooldown = 40;

    public BreezeEntity(EntityType<? extends MonsterEntity> type, World level) {
        super(type, level);
        this.xpReward = 10;
    }

    public static AttributeModifierMap.MutableAttribute createAttributes() {
        return MonsterEntity.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 30.0)
                .add(Attributes.MOVEMENT_SPEED, 0.34)
                .add(Attributes.FOLLOW_RANGE, 24.0)
                .add(Attributes.ATTACK_DAMAGE, 3.0);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(1, new SwimGoal(this));
        this.goalSelector.addGoal(2, new RangedAttackGoal(this, 1.0, 35, 16.0F));
        this.goalSelector.addGoal(5, new WaterAvoidingRandomWalkingGoal(this, 0.9));
        this.goalSelector.addGoal(6, new LookAtGoal(this, PlayerEntity.class, 12.0F));
        this.goalSelector.addGoal(7, new LookRandomlyGoal(this));

        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, PlayerEntity.class, true));
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (!this.level.isClientSide && this.getTarget() != null && this.onGround) {
            if (--jumpCooldown <= 0) {
                jumpCooldown = 40 + this.random.nextInt(30);
                Vector3d toTarget = this.getTarget().position().subtract(this.position()).normalize();
                double strafe = (this.random.nextBoolean() ? 1 : -1) * 0.45;
                this.setDeltaMovement(toTarget.x * 0.4 - toTarget.z * strafe, 0.65, toTarget.z * 0.4 + toTarget.x * strafe);
                this.playSound(ModSounds.BREEZE_JUMP.get(), 0.9F, 1.0F);
            }
        }
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (source.getDirectEntity() instanceof ProjectileEntity && !(source.getDirectEntity() instanceof WindChargeProjectile)) {
            ProjectileEntity proj = (ProjectileEntity) source.getDirectEntity();
            proj.setDeltaMovement(proj.getDeltaMovement().scale(-1.0));
            this.playSound(ModSounds.BREEZE_DEFLECT.get(), 1.0F, 1.0F);
            return false;
        }
        return super.hurt(source, amount);
    }

    @Override
    public boolean causeFallDamage(float fallDistance, float multiplier) {
        return false;
    }

    @Override
    public void performRangedAttack(LivingEntity target, float velocity) {
        WindChargeProjectile projectile = new WindChargeProjectile(this.level, this);
        double dx = target.getX() - this.getX();
        double dy = target.getY(0.4) - projectile.getY();
        double dz = target.getZ() - this.getZ();
        projectile.shoot(dx, dy, dz, 1.1F, 4.0F);
        this.playSound(ModSounds.BREEZE_SHOOT.get(), 1.0F, 1.0F);
        this.level.addFreshEntity(projectile);
    }

    @Override
    protected void dropCustomDeathLoot(DamageSource source, int looting, boolean recentlyHit) {
        super.dropCustomDeathLoot(source, looting, recentlyHit);
        int count = 1 + this.random.nextInt(2 + looting);
        this.spawnAtLocation(ModItems.BREEZE_ROD.get(), count);
    }

    @Override
    protected SoundEvent getAmbientSound() { return ModSounds.BREEZE_IDLE.get(); }
    @Override
    protected SoundEvent getHurtSound(DamageSource source) { return ModSounds.BREEZE_HURT.get(); }
    @Override
    protected SoundEvent getDeathSound() { return ModSounds.BREEZE_DEATH.get(); }
}
