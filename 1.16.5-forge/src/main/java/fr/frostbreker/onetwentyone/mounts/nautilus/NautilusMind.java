package fr.frostbreker.onetwentyone.mounts.nautilus;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;
import com.google.common.collect.ImmutableSet;
import com.mojang.datafixers.util.Pair;
import fr.frostbreker.onetwentyone.compat.ai.AnimalPanic;
import fr.frostbreker.onetwentyone.compat.ai.CountDownCooldownTicks;
import fr.frostbreker.onetwentyone.compat.ai.FollowTemptation;
import fr.frostbreker.onetwentyone.compat.ai.RandomSwim;
import fr.frostbreker.onetwentyone.mounts.MountsOfMayhem;
import fr.frostbreker.onetwentyone.util.J8;
import fr.frostbreker.onetwentyone.util.Later;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.brain.Brain;
import net.minecraft.entity.ai.brain.BrainUtil;
import net.minecraft.entity.ai.brain.memory.MemoryModuleStatus;
import net.minecraft.entity.ai.brain.memory.MemoryModuleType;
import net.minecraft.entity.ai.brain.schedule.Activity;
import net.minecraft.entity.ai.brain.sensor.SensorType;
import net.minecraft.entity.ai.brain.task.AnimalBreedTask;
import net.minecraft.entity.ai.brain.task.ForgetAttackTargetTask;
import net.minecraft.entity.ai.brain.task.LookTask;
import net.minecraft.entity.ai.brain.task.MultiTask;
import net.minecraft.entity.ai.brain.task.Task;
import net.minecraft.entity.ai.brain.task.WalkToTargetTask;
import net.minecraft.entity.ai.brain.task.WalkTowardsLookTargetTask;
import net.minecraft.world.gen.feature.FeatureSpread;

import java.util.Optional;

/** Both nautiluses swim about, follow food, and charge at who hurt them or, now and then, at a pufferfish. */
final class NautilusMind {
    private static final FeatureSpread HUNT_PAUSE = FeatureSpread.of(2400, 3600);
    private static final long ANGER = 400L;

    private NautilusMind() {
    }

    static <E extends AbstractNautilus> Brain.BrainCodec<E> provider() {
        return Brain.provider(J8.listOf(MemoryModuleType.LOOK_TARGET, MemoryModuleType.VISIBLE_LIVING_ENTITIES, MemoryModuleType.WALK_TARGET,
                MemoryModuleType.CANT_REACH_WALK_TARGET_SINCE, MemoryModuleType.PATH, MemoryModuleType.NEAREST_VISIBLE_ADULT, MountsOfMayhem.TEMPTATION_PAUSE.get(),
                MountsOfMayhem.TEMPTING_PLAYER.get(), MemoryModuleType.BREED_TARGET, MemoryModuleType.ATTACK_TARGET,
                MemoryModuleType.HURT_BY, MemoryModuleType.ANGRY_AT, MountsOfMayhem.CHARGE_PAUSE.get(), MountsOfMayhem.HUNT_PAUSE.get()),
                J8.listOf(SensorType.NEAREST_LIVING_ENTITIES, SensorType.NEAREST_ADULT, SensorType.NEAREST_PLAYERS, SensorType.HURT_BY, MountsOfMayhem.NAUTILUS_TEMPTATIONS.get()));
    }

    static <E extends AbstractNautilus> Brain<E> make(Brain<E> brain, boolean living) {
        ImmutableList.Builder<Task<? super E>> core = ImmutableList.builder();
        if (living) {
            core.add(new AnimalPanic(1.6F));
        }
        core.add(new LookTask(45, 90), new WalkToTargetTask(), new CountDownCooldownTicks(MountsOfMayhem.TEMPTATION_PAUSE.get()),
                new CountDownCooldownTicks(MountsOfMayhem.CHARGE_PAUSE.get()), new CountDownCooldownTicks(MountsOfMayhem.HUNT_PAUSE.get()));
        brain.addActivity(Activity.CORE, 0, core.build());

        ImmutableList.Builder<Pair<Integer, ? extends Task<? super E>>> idle = ImmutableList.builder();
        if (living) {
            idle.add(Pair.of(1, new AnimalBreedTask(MountsOfMayhem.NAUTILUS.get(), 0.4F)));
        }
        idle.add(Pair.of(2, new FollowTemptation(entity -> living ? 1.3F : 0.9F)));
        idle.add(Pair.of(3, new ForgetAttackTargetTask<E>(NautilusMind::findTarget)));
        idle.add(Pair.of(4, new MultiTask<E>(ImmutableMap.of(MemoryModuleType.WALK_TARGET, MemoryModuleStatus.VALUE_ABSENT), ImmutableSet.of(), MultiTask.Ordering.ORDERED,
                MultiTask.RunType.TRY_ALL, ImmutableList.of(Pair.of(new RandomSwim(1.0F), 2), Pair.of(new WalkTowardsLookTargetTask(1.0F, 3), 3)))));
        brain.addActivity(Activity.IDLE, idle.build());

        brain.addActivityWithConditions(Activity.FIGHT, ImmutableList.of(Pair.of(0, new NautilusCharge(living ? 0.6F : 0.5F))), ImmutableSet.of(
                Pair.of(MemoryModuleType.ATTACK_TARGET, MemoryModuleStatus.VALUE_PRESENT), Pair.of(MountsOfMayhem.TEMPTING_PLAYER.get(), MemoryModuleStatus.VALUE_ABSENT),
                Pair.of(MemoryModuleType.BREED_TARGET, MemoryModuleStatus.VALUE_ABSENT), Pair.of(MountsOfMayhem.CHARGE_PAUSE.get(), MemoryModuleStatus.VALUE_ABSENT)));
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
        if (Later.canAttackUnseen(nautilus, attacker)) {
            nautilus.getBrain().eraseMemory(MemoryModuleType.CANT_REACH_WALK_TARGET_SINCE);
            nautilus.getBrain().setMemoryWithExpiry(MemoryModuleType.ANGRY_AT, attacker.getUUID(), ANGER);
        }
    }

    private static Optional<? extends LivingEntity> findTarget(AbstractNautilus nautilus) {
        if (nautilus.getBrain().hasMemoryValue(MemoryModuleType.BREED_TARGET) || !nautilus.isInWater() || nautilus.isBaby() || nautilus.isTame()) {
            return Optional.empty();
        }
        Brain<?> brain = nautilus.getBrain();
        Optional<LivingEntity> enemy = BrainUtil.getLivingEntityFromUUIDMemory(nautilus, MemoryModuleType.ANGRY_AT)
                .filter(entity -> entity.isInWater() && Later.canAttackUnseen(nautilus, entity));
        if (enemy.isPresent() || brain.hasMemoryValue(MountsOfMayhem.HUNT_PAUSE.get())) {
            return enemy;
        }
        brain.setMemory(MountsOfMayhem.HUNT_PAUSE.get(), HUNT_PAUSE.sample(nautilus.getRandom()));
        return nautilus.getRandom().nextBoolean() ? Optional.empty() : brain.getMemory(MemoryModuleType.VISIBLE_LIVING_ENTITIES)
                .orElse(J8.listOf()).stream().filter(entity -> entity.isInWater() && entity.getType().is(MountsOfMayhem.NAUTILUS_HOSTILES)).findFirst();
    }
}
