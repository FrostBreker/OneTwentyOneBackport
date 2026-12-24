package fr.frostbreker.onetwentyone.mounts.nautilus;

import com.google.common.collect.ImmutableMap;
import fr.frostbreker.onetwentyone.mounts.MountsOfMayhem;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.behavior.Behavior;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.MemoryStatus;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.phys.Vec3;

import java.util.List;

/** Goes straight through its target, then waits four seconds. */
class NautilusCharge extends Behavior<AbstractNautilus> {
    private static final int PAUSE = 80;
    private static final double MAX_WAY = 12.0D;
    private static final double MAX_DISTANCE = 11.0D;
    private static final float KNOCKBACK = 2.0F;
    private static final TargetingConditions TARGETS = TargetingConditions.forCombat().selector(entity ->
            (entity.getType() != EntityType.ARMOR_STAND || entity.level.getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING))
                    && entity.level.getWorldBorder().isWithinBounds(entity.getBoundingBox()));

    private final float speed;
    private Vec3 way = Vec3.ZERO;
    private Vec3 start = Vec3.ZERO;

    NautilusCharge(float speed) {
        super(ImmutableMap.of(MountsOfMayhem.CHARGE_PAUSE.get(), MemoryStatus.VALUE_ABSENT, MemoryModuleType.ATTACK_TARGET, MemoryStatus.VALUE_PRESENT));
        this.speed = speed;
    }

    private static LivingEntity target(AbstractNautilus nautilus) {
        return nautilus.getBrain().getMemory(MemoryModuleType.ATTACK_TARGET).orElse(null);
    }

    @Override
    protected boolean canStillUse(ServerLevel level, AbstractNautilus nautilus, long time) {
        LivingEntity target = target(nautilus);
        return target != null && !nautilus.isTame() && nautilus.position().distanceToSqr(this.start) < MAX_WAY * MAX_WAY && nautilus.distanceToSqr(target) < MAX_DISTANCE * MAX_DISTANCE
                && nautilus.hasLineOfSight(target) && !nautilus.getBrain().hasMemoryValue(MountsOfMayhem.CHARGE_PAUSE.get());
    }

    @Override
    protected void start(ServerLevel level, AbstractNautilus nautilus, long time) {
        this.start = nautilus.position();
        this.way = target(nautilus).position().subtract(this.start).normalize().scale(this.speed);
        if (this.canStillUse(level, nautilus, time)) {
            nautilus.playSound(nautilus.getDashSound(), 1.0F, 1.0F);
        }
    }

    @Override
    protected void tick(ServerLevel level, AbstractNautilus nautilus, long time) {
        nautilus.lookAt(target(nautilus), 360.0F, 360.0F);
        nautilus.setDeltaMovement(this.way);
        List<LivingEntity> touched = level.getEntitiesOfClass(LivingEntity.class, nautilus.getBoundingBox(), entity -> entity != nautilus && TARGETS.test(nautilus, entity));
        if (!touched.isEmpty() && !nautilus.hasPassenger(touched.get(0))) {
            LivingEntity hit = touched.get(0);
            if (hit.hurt(DamageSource.mobAttack(nautilus), (float) nautilus.getAttributeValue(Attributes.ATTACK_DAMAGE))) {
                nautilus.doEnchantDamageEffects(nautilus, hit);
            }
            float bonus = 0.25F * (levels(nautilus, MobEffects.MOVEMENT_SPEED) - levels(nautilus, MobEffects.MOVEMENT_SLOWDOWN));
            float power = (Mth.clamp(this.speed * (float) nautilus.getAttributeValue(Attributes.MOVEMENT_SPEED), 0.2F, 2.0F) + bonus) * KNOCKBACK;
            hit.knockback(power, Mth.sin(nautilus.getYRot() * Mth.DEG_TO_RAD), -Mth.cos(nautilus.getYRot() * Mth.DEG_TO_RAD));
            nautilus.setDeltaMovement(nautilus.getDeltaMovement().multiply(0.6D, 1.0D, 0.6D));
            this.doStop(level, nautilus, time);
        }
    }

    private static int levels(LivingEntity entity, MobEffect effect) {
        return entity.hasEffect(effect) ? entity.getEffect(effect).getAmplifier() + 1 : 0;
    }

    @Override
    protected void stop(ServerLevel level, AbstractNautilus nautilus, long time) {
        nautilus.getBrain().setMemory(MountsOfMayhem.CHARGE_PAUSE.get(), PAUSE);
        nautilus.getBrain().eraseMemory(MemoryModuleType.ATTACK_TARGET);
    }
}
