package fr.frostbreker.onetwentyone.mounts.nautilus;

import fr.frostbreker.onetwentyone.common.compat.C;
import fr.frostbreker.onetwentyone.util.Later;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.entity.item.EntityArmorStand;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.MobEffects;
import net.minecraft.potion.Potion;
import net.minecraft.util.DamageSource;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

import java.util.List;

/** Goes straight through its target, then waits four seconds. */
class NautilusCharge extends EntityAIBase {
    private static final int PAUSE = 80;
    private static final double MAX_WAY = 12.0D;
    private static final double MAX_DISTANCE = 11.0D;
    private static final float KNOCKBACK = 2.0F;
    private final AbstractNautilus nautilus;
    private final float speed;
    private Vec3d way = Vec3d.ZERO;
    private Vec3d start = Vec3d.ZERO;
    private boolean hasHit;

    NautilusCharge(AbstractNautilus nautilus, float speed) {
        this.nautilus = nautilus;
        this.speed = speed;
        this.setMutexBits(3);
    }

    private static boolean canHit(EntityLivingBase entity) {
        return entity.isEntityAlive() && !(entity instanceof EntityPlayer player && (player.isSpectator() || player.isCreative()))
                && (!(entity instanceof EntityArmorStand) || entity.world.getGameRules().getBoolean("mobGriefing")) && entity.world.getWorldBorder().contains(entity.getEntityBoundingBox());
    }

    @Override
    public boolean shouldExecute() {
        return this.nautilus.chargePause == 0 && this.nautilus.getAttackTarget() != null;
    }

    @Override
    public boolean shouldContinueExecuting() {
        EntityLivingBase target = this.nautilus.getAttackTarget();
        return !this.hasHit && target != null && target.isEntityAlive() && !this.nautilus.isTamed() && C.distanceToSqr(this.nautilus, this.start) < MAX_WAY * MAX_WAY
                && this.nautilus.getDistanceSq(target) < MAX_DISTANCE * MAX_DISTANCE && this.nautilus.canEntityBeSeen(target);
    }

    @Override
    public void startExecuting() {
        this.hasHit = false;
        this.start = this.nautilus.getPositionVector();
        this.way = this.nautilus.getAttackTarget().getPositionVector().subtract(this.start).normalize().scale(this.speed);
        if (this.shouldContinueExecuting()) {
            this.nautilus.playSound(this.nautilus.getDashSound(), 1.0F, 1.0F);
        }
    }

    @Override
    public void updateTask() {
        this.nautilus.faceEntity(this.nautilus.getAttackTarget(), 360.0F, 360.0F);
        C.setDeltaMovement(this.nautilus, this.way);
        List<EntityLivingBase> touched = this.nautilus.world.getEntitiesWithinAABB(EntityLivingBase.class, this.nautilus.getEntityBoundingBox().grow(0.1D),
                entity -> entity != this.nautilus && canHit(entity));
        if (touched.isEmpty() || this.nautilus.isPassenger(touched.get(0))) {
            return;
        }
        EntityLivingBase hit = touched.get(0);
        hit.attackEntityFrom(DamageSource.causeMobDamage(this.nautilus), (float) this.nautilus.getEntityAttribute(SharedMonsterAttributes.ATTACK_DAMAGE).getAttributeValue());
        float bonus = 0.25F * (levels(this.nautilus, MobEffects.SPEED) - levels(this.nautilus, MobEffects.SLOWNESS));
        float power = (MathHelper.clamp(this.speed * (float) this.nautilus.getEntityAttribute(SharedMonsterAttributes.MOVEMENT_SPEED).getAttributeValue(), 0.2F, 2.0F) + bonus) * KNOCKBACK;
        float yaw = this.nautilus.rotationYaw * Later.DEG_TO_RAD;
        C.knockback(hit, power, MathHelper.sin(yaw), -MathHelper.cos(yaw));
        C.setDeltaMovement(this.nautilus, C.multiply(C.getDeltaMovement(this.nautilus), 0.6D, 1.0D, 0.6D));
        this.hasHit = true;
    }

    private static int levels(EntityLivingBase entity, Potion effect) {
        return entity.isPotionActive(effect) ? entity.getActivePotionEffect(effect).getAmplifier() + 1 : 0;
    }

    @Override
    public void resetTask() {
        this.nautilus.chargePause = PAUSE;
        this.nautilus.setAttackTarget(null);
    }
}
