package fr.frostbreker.onetwentyone.entity;

import fr.frostbreker.onetwentyone.init.ModItems;
import fr.frostbreker.onetwentyone.init.ModSounds;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.IRangedAttackMob;
import net.minecraft.entity.IProjectile;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.EntityAIAttackRanged;
import net.minecraft.entity.ai.EntityAIHurtByTarget;
import net.minecraft.entity.ai.EntityAILookIdle;
import net.minecraft.entity.ai.EntityAINearestAttackableTarget;
import net.minecraft.entity.ai.EntityAISwimming;
import net.minecraft.entity.ai.EntityAIWanderAvoidWater;
import net.minecraft.entity.ai.EntityAIWatchClosest;
import net.minecraft.entity.monster.EntityMob;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.DamageSource;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

public class EntityBreeze extends EntityMob implements IRangedAttackMob {
    private int jumpCooldown = 40;

    public EntityBreeze(World worldIn) {
        super(worldIn);
        this.setSize(0.6F, 1.77F);
        this.experienceValue = 10;
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        this.getEntityAttribute(SharedMonsterAttributes.MAX_HEALTH).setBaseValue(30.0);
        this.getEntityAttribute(SharedMonsterAttributes.MOVEMENT_SPEED).setBaseValue(0.63);
        this.getEntityAttribute(SharedMonsterAttributes.FOLLOW_RANGE).setBaseValue(24.0);
    }

    @Override
    protected void initEntityAI() {
        this.tasks.addTask(1, new EntityAISwimming(this));
        this.tasks.addTask(2, new EntityAIAttackRanged(this, 0.6, 35, 16.0F));
        this.tasks.addTask(5, new EntityAIWanderAvoidWater(this, 0.6));
        this.tasks.addTask(6, new EntityAIWatchClosest(this, EntityPlayer.class, 12.0F));
        this.tasks.addTask(7, new EntityAILookIdle(this));
        this.targetTasks.addTask(1, new EntityAIHurtByTarget(this, false));
        this.targetTasks.addTask(2, new EntityAINearestAttackableTarget<>(this, EntityPlayer.class, true));
    }

    @Override
    public void onLivingUpdate() {
        super.onLivingUpdate();
        if (!this.world.isRemote && this.getAttackTarget() != null && this.onGround) {
            if (--jumpCooldown <= 0) {
                jumpCooldown = 40 + this.rand.nextInt(30);
                EntityLivingBase t = this.getAttackTarget();
                Vec3d dir = new Vec3d(t.posX - posX, 0, t.posZ - posZ).normalize();
                double strafe = (this.rand.nextBoolean() ? 1 : -1) * 0.45;
                this.motionX = dir.x * 0.4 - dir.z * strafe;
                this.motionY = 0.65;
                this.motionZ = dir.z * 0.4 + dir.x * strafe;
                this.playSound(ModSounds.BREEZE_JUMP, 0.9F, 1.0F);
            }
        }
    }

    @Override
    public boolean attackEntityFrom(DamageSource source, float amount) {
        if (source.getImmediateSource() instanceof IProjectile && !(source.getImmediateSource() instanceof EntityWindCharge)) {
            source.getImmediateSource().motionX *= -1.0;
            source.getImmediateSource().motionZ *= -1.0;
            this.playSound(ModSounds.BREEZE_DEFLECT, 1.0F, 1.0F);
            return false;
        }
        return super.attackEntityFrom(source, amount);
    }

    @Override public void fall(float distance, float damageMultiplier) {}

    @Override
    public void attackEntityWithRangedAttack(EntityLivingBase target, float distanceFactor) {
        EntityWindCharge proj = new EntityWindCharge(this.world, this);
        proj.shoot(target.posX - posX, (target.posY + target.height * 0.4) - proj.posY, target.posZ - posZ, 1.1F, 4.0F);
        this.playSound(ModSounds.BREEZE_SHOOT, 1.0F, 1.0F);
        this.world.spawnEntity(proj);
    }

    @Override public void setSwingingArms(boolean swingingArms) {}

    /** Vanilla drops: 1-2 breeze rods (+1-2 per Looting level), only when killed by a player. */
    @Override
    @javax.annotation.Nullable
    protected net.minecraft.util.ResourceLocation getLootTable() {
        return new net.minecraft.util.ResourceLocation(fr.frostbreker.onetwentyone.OneTwentyOneMod.MOD_ID, "entities/breeze");
    }

    @Override protected SoundEvent getAmbientSound() { return ModSounds.BREEZE_IDLE; }
    @Override protected SoundEvent getHurtSound(DamageSource source) { return ModSounds.BREEZE_HURT; }
    @Override protected SoundEvent getDeathSound() { return ModSounds.BREEZE_DEATH; }
}
