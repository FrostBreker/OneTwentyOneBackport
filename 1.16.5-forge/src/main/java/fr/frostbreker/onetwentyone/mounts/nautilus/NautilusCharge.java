package fr.frostbreker.onetwentyone.mounts.nautilus;

import com.google.common.collect.ImmutableMap;
import fr.frostbreker.onetwentyone.mounts.MountsOfMayhem;
import fr.frostbreker.onetwentyone.util.Later;
import net.minecraft.entity.EntityPredicate;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.ai.brain.memory.MemoryModuleStatus;
import net.minecraft.entity.ai.brain.memory.MemoryModuleType;
import net.minecraft.entity.ai.brain.task.Task;
import net.minecraft.potion.Effect;
import net.minecraft.potion.Effects;
import net.minecraft.util.DamageSource;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.world.GameRules;
import net.minecraft.world.server.ServerWorld;

import java.util.List;

/** Goes straight through its target, then waits four seconds. */
class NautilusCharge extends Task<AbstractNautilus> {
    private static final int PAUSE = 80;
    private static final double MAX_WAY = 12.0D;
    private static final double MAX_DISTANCE = 11.0D;
    private static final float KNOCKBACK = 2.0F;
    private static final EntityPredicate TARGETS = new EntityPredicate().selector(entity ->
            (entity.getType() != EntityType.ARMOR_STAND || entity.level.getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING))
                    && entity.level.getWorldBorder().isWithinBounds(entity.getBoundingBox()));

    private final float speed;
    private Vector3d way = Vector3d.ZERO;
    private Vector3d start = Vector3d.ZERO;

    NautilusCharge(float speed) {
        super(ImmutableMap.of(MountsOfMayhem.CHARGE_PAUSE.get(), MemoryModuleStatus.VALUE_ABSENT, MemoryModuleType.ATTACK_TARGET, MemoryModuleStatus.VALUE_PRESENT));
        this.speed = speed;
    }

    private static LivingEntity target(AbstractNautilus nautilus) {
        return nautilus.getBrain().getMemory(MemoryModuleType.ATTACK_TARGET).orElse(null);
    }

    @Override
    protected boolean canStillUse(ServerWorld level, AbstractNautilus nautilus, long time) {
        LivingEntity target = target(nautilus);
        return target != null && !nautilus.isTame() && nautilus.position().distanceToSqr(this.start) < MAX_WAY * MAX_WAY && nautilus.distanceToSqr(target) < MAX_DISTANCE * MAX_DISTANCE
                && nautilus.canSee(target) && !nautilus.getBrain().hasMemoryValue(MountsOfMayhem.CHARGE_PAUSE.get());
    }

    @Override
    protected void start(ServerWorld level, AbstractNautilus nautilus, long time) {
        this.start = nautilus.position();
        this.way = target(nautilus).position().subtract(this.start).normalize().scale(this.speed);
        if (this.canStillUse(level, nautilus, time)) {
            nautilus.playSound(nautilus.getDashSound(), 1.0F, 1.0F);
        }
    }

    @Override
    protected void tick(ServerWorld level, AbstractNautilus nautilus, long time) {
        nautilus.lookAt(target(nautilus), 360.0F, 360.0F);
        nautilus.setDeltaMovement(this.way);
        List<LivingEntity> touched = level.getEntitiesOfClass(LivingEntity.class, nautilus.getBoundingBox(), entity -> entity != nautilus && TARGETS.test(nautilus, entity));
        if (!touched.isEmpty() && !nautilus.hasPassenger(touched.get(0))) {
            LivingEntity hit = touched.get(0);
            if (hit.hurt(DamageSource.mobAttack(nautilus), (float) nautilus.getAttributeValue(Attributes.ATTACK_DAMAGE))) {
                nautilus.doEnchantDamageEffects(nautilus, hit);
            }
            float bonus = 0.25F * (levels(nautilus, Effects.MOVEMENT_SPEED) - levels(nautilus, Effects.MOVEMENT_SLOWDOWN));
            float power = (MathHelper.clamp(this.speed * (float) nautilus.getAttributeValue(Attributes.MOVEMENT_SPEED), 0.2F, 2.0F) + bonus) * KNOCKBACK;
            hit.knockback(power, MathHelper.sin(nautilus.yRot * Later.DEG_TO_RAD), -MathHelper.cos(nautilus.yRot * Later.DEG_TO_RAD));
            nautilus.setDeltaMovement(nautilus.getDeltaMovement().multiply(0.6D, 1.0D, 0.6D));
            this.doStop(level, nautilus, time);
        }
    }

    private static int levels(LivingEntity entity, Effect effect) {
        return entity.hasEffect(effect) ? entity.getEffect(effect).getAmplifier() + 1 : 0;
    }

    @Override
    protected void stop(ServerWorld level, AbstractNautilus nautilus, long time) {
        nautilus.getBrain().setMemory(MountsOfMayhem.CHARGE_PAUSE.get(), PAUSE);
        nautilus.getBrain().eraseMemory(MemoryModuleType.ATTACK_TARGET);
    }
}
