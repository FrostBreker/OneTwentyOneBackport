package fr.frostbreker.onetwentyone.mounts.nautilus;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;
import com.google.common.collect.ImmutableSet;
import com.mojang.datafixers.util.Pair;
import fr.frostbreker.onetwentyone.mounts.MountsOfMayhem;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.ai.behavior.AnimalMakeLove;
import net.minecraft.world.entity.ai.behavior.AnimalPanic;
import net.minecraft.world.entity.ai.behavior.BehaviorControl;
import net.minecraft.world.entity.ai.behavior.BehaviorUtils;
import net.minecraft.world.entity.ai.behavior.CountDownCooldownTicks;
import net.minecraft.world.entity.ai.behavior.FollowTemptation;
import net.minecraft.world.entity.ai.behavior.GateBehavior;
import net.minecraft.world.entity.ai.behavior.LookAtTargetSink;
import net.minecraft.world.entity.ai.behavior.MoveToTargetSink;
import net.minecraft.world.entity.ai.behavior.RandomStroll;
import net.minecraft.world.entity.ai.behavior.SetWalkTargetFromLookTarget;
import net.minecraft.world.entity.ai.behavior.StartAttacking;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.MemoryStatus;
import net.minecraft.world.entity.ai.memory.NearestVisibleLivingEntities;
import net.minecraft.world.entity.ai.sensing.Sensor;
import net.minecraft.world.entity.ai.sensing.SensorType;
import net.minecraft.world.entity.schedule.Activity;

import java.util.List;
import java.util.Optional;

/** Both nautiluses swim about, follow food, and charge at who hurt them or, now and then, at a pufferfish. */
final class NautilusMind {
    private static final UniformInt HUNT_PAUSE = UniformInt.of(2400, 3600);
    private static final long ANGER = 400L;

    private NautilusMind() {
    }

    static <E extends AbstractNautilus> Brain.Provider<E> provider() {
        return Brain.provider(List.of(MemoryModuleType.LOOK_TARGET, MemoryModuleType.NEAREST_VISIBLE_LIVING_ENTITIES, MemoryModuleType.WALK_TARGET,
                MemoryModuleType.CANT_REACH_WALK_TARGET_SINCE, MemoryModuleType.PATH, MemoryModuleType.NEAREST_VISIBLE_ADULT, MemoryModuleType.TEMPTATION_COOLDOWN_TICKS,
                MemoryModuleType.IS_TEMPTED, MemoryModuleType.TEMPTING_PLAYER, MemoryModuleType.BREED_TARGET, MemoryModuleType.IS_PANICKING, MemoryModuleType.ATTACK_TARGET,
                MemoryModuleType.HURT_BY, MemoryModuleType.ANGRY_AT, MountsOfMayhem.CHARGE_PAUSE.get(), MountsOfMayhem.HUNT_PAUSE.get()),
                List.of(SensorType.NEAREST_LIVING_ENTITIES, SensorType.NEAREST_ADULT, SensorType.NEAREST_PLAYERS, SensorType.HURT_BY, MountsOfMayhem.NAUTILUS_TEMPTATIONS.get()));
    }

    static <E extends AbstractNautilus> Brain<E> make(Brain<E> brain, boolean living) {
        ImmutableList.Builder<BehaviorControl<? super E>> core = ImmutableList.builder();
        if (living) {
            core.add(new AnimalPanic(1.6F));
        }
        core.add(new LookAtTargetSink(45, 90), new MoveToTargetSink(), new CountDownCooldownTicks(MemoryModuleType.TEMPTATION_COOLDOWN_TICKS),
                new CountDownCooldownTicks(MountsOfMayhem.CHARGE_PAUSE.get()), new CountDownCooldownTicks(MountsOfMayhem.HUNT_PAUSE.get()));
        brain.addActivity(Activity.CORE, 0, core.build());

        ImmutableList.Builder<Pair<Integer, ? extends BehaviorControl<? super E>>> idle = ImmutableList.builder();
        if (living) {
            idle.add(Pair.of(1, new AnimalMakeLove(MountsOfMayhem.NAUTILUS.get(), 0.4F)));
        }
        idle.add(Pair.of(2, new FollowTemptation(entity -> living ? 1.3F : 0.9F)));
        idle.add(Pair.of(3, StartAttacking.<E>create(NautilusMind::findTarget)));
        idle.add(Pair.of(4, new GateBehavior<E>(ImmutableMap.of(MemoryModuleType.WALK_TARGET, MemoryStatus.VALUE_ABSENT), ImmutableSet.of(), GateBehavior.OrderPolicy.ORDERED,
                GateBehavior.RunningPolicy.TRY_ALL, ImmutableList.of(Pair.of(RandomStroll.swim(1.0F), 2), Pair.of(SetWalkTargetFromLookTarget.create(1.0F, 3), 3)))));
        brain.addActivity(Activity.IDLE, idle.build());

        brain.addActivityWithConditions(Activity.FIGHT, ImmutableList.of(Pair.of(0, new NautilusCharge(living ? 0.6F : 0.5F))), ImmutableSet.of(
                Pair.of(MemoryModuleType.ATTACK_TARGET, MemoryStatus.VALUE_PRESENT), Pair.of(MemoryModuleType.TEMPTING_PLAYER, MemoryStatus.VALUE_ABSENT),
                Pair.of(MemoryModuleType.BREED_TARGET, MemoryStatus.VALUE_ABSENT), Pair.of(MountsOfMayhem.CHARGE_PAUSE.get(), MemoryStatus.VALUE_ABSENT)));
        brain.setCoreActivities(ImmutableSet.of(Activity.CORE));
        brain.setDefaultActivity(Activity.IDLE);
        brain.useDefaultActivity();
        return brain;
    }

    static void chooseActivity(Brain<?> brain) {
        brain.setActiveActivityToFirstValid(ImmutableList.of(Activity.FIGHT, Activity.IDLE));
    }

    static void start(AbstractNautilus nautilus) {
        nautilus.getBrain().setMemory(MountsOfMayhem.HUNT_PAUSE.get(), HUNT_PAUSE.sample(nautilus.getRandom()));
    }

    static void getAngryAt(AbstractNautilus nautilus, LivingEntity attacker) {
        if (Sensor.isEntityAttackableIgnoringLineOfSight(nautilus, attacker)) {
            nautilus.getBrain().eraseMemory(MemoryModuleType.CANT_REACH_WALK_TARGET_SINCE);
            nautilus.getBrain().setMemoryWithExpiry(MemoryModuleType.ANGRY_AT, attacker.getUUID(), ANGER);
        }
    }

    private static Optional<? extends LivingEntity> findTarget(AbstractNautilus nautilus) {
        if (BehaviorUtils.isBreeding(nautilus) || !nautilus.isInWater() || nautilus.isBaby() || nautilus.isTame()) {
            return Optional.empty();
        }
        Brain<?> brain = nautilus.getBrain();
        Optional<LivingEntity> enemy = BehaviorUtils.getLivingEntityFromUUIDMemory(nautilus, MemoryModuleType.ANGRY_AT)
                .filter(entity -> entity.isInWater() && Sensor.isEntityAttackableIgnoringLineOfSight(nautilus, entity));
        if (enemy.isPresent() || brain.hasMemoryValue(MountsOfMayhem.HUNT_PAUSE.get())) {
            return enemy;
        }
        brain.setMemory(MountsOfMayhem.HUNT_PAUSE.get(), HUNT_PAUSE.sample(nautilus.getRandom()));
        return nautilus.getRandom().nextBoolean() ? Optional.empty() : brain.getMemory(MemoryModuleType.NEAREST_VISIBLE_LIVING_ENTITIES)
                .orElse(NearestVisibleLivingEntities.empty()).findClosest(entity -> entity.isInWater() && entity.getType().is(MountsOfMayhem.NAUTILUS_HOSTILES));
    }
}
