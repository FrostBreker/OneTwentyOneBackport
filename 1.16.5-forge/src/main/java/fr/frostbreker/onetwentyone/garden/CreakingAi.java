package fr.frostbreker.onetwentyone.garden;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableSet;
import com.mojang.datafixers.util.Pair;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.MobEntity;
import net.minecraft.entity.ai.brain.Brain;
import net.minecraft.entity.ai.brain.BrainUtil;
import net.minecraft.entity.ai.brain.memory.MemoryModuleStatus;
import net.minecraft.entity.ai.brain.memory.MemoryModuleType;
import net.minecraft.entity.ai.brain.schedule.Activity;
import net.minecraft.entity.ai.brain.sensor.Sensor;
import net.minecraft.entity.ai.brain.sensor.SensorType;
import net.minecraft.entity.ai.brain.task.AttackTargetTask;
import net.minecraft.entity.ai.brain.task.DummyTask;
import net.minecraft.entity.ai.brain.task.FindNewAttackTargetTask;
import net.minecraft.entity.ai.brain.task.FirstShuffledTask;
import net.minecraft.entity.ai.brain.task.ForgetAttackTargetTask;
import net.minecraft.entity.ai.brain.task.LookAtEntityTask;
import net.minecraft.entity.ai.brain.task.LookTask;
import net.minecraft.entity.ai.brain.task.MoveToTargetTask;
import net.minecraft.entity.ai.brain.task.RunSometimesTask;
import net.minecraft.entity.ai.brain.task.SupplementedTask;
import net.minecraft.entity.ai.brain.task.SwimTask;
import net.minecraft.entity.ai.brain.task.WalkRandomlyTask;
import net.minecraft.entity.ai.brain.task.WalkToTargetTask;
import net.minecraft.entity.ai.brain.task.WalkTowardsLookTargetTask;
import net.minecraft.util.RangedInteger;
import net.minecraft.world.server.ServerWorld;

final class CreakingAi {
    private static final float IDLE_SPEED = 0.3F;
    private static final ImmutableList<MemoryModuleType<?>> MEMORIES = ImmutableList.of(MemoryModuleType.LIVING_ENTITIES,
            MemoryModuleType.VISIBLE_LIVING_ENTITIES, MemoryModuleType.NEAREST_PLAYERS, MemoryModuleType.NEAREST_VISIBLE_PLAYER,
            MemoryModuleType.NEAREST_VISIBLE_TARGETABLE_PLAYER, MemoryModuleType.LOOK_TARGET, MemoryModuleType.WALK_TARGET,
            MemoryModuleType.CANT_REACH_WALK_TARGET_SINCE, MemoryModuleType.PATH, MemoryModuleType.ATTACK_TARGET, MemoryModuleType.ATTACK_COOLING_DOWN);

    private CreakingAi() {
    }

    static Brain.BrainCodec<Creaking> brainProvider() {
        ImmutableList<SensorType<? extends Sensor<? super Creaking>>> sensors = ImmutableList.of(SensorType.NEAREST_LIVING_ENTITIES, PaleGarden.PLAYERS_IN_FOLLOW_RANGE.get());
        return Brain.provider(MEMORIES, sensors);
    }

    static Brain<Creaking> makeBrain(Creaking creaking, Brain<Creaking> brain) {
        brain.addActivity(Activity.CORE, 0, ImmutableList.of(new SwimTask(0.8F) {
            @Override
            protected boolean checkExtraStartConditions(ServerWorld level, MobEntity mob) {
                return creaking.canMove() && super.checkExtraStartConditions(level, mob);
            }
        }, new LookTask(45, 90), new WalkToTargetTask()));
        brain.addActivity(Activity.IDLE, 10, ImmutableList.of(
                new ForgetAttackTargetTask<Creaking>(Creaking::isActive, mob -> mob.getBrain().getMemory(MemoryModuleType.NEAREST_VISIBLE_TARGETABLE_PLAYER)),
                new RunSometimesTask<>(new LookAtEntityTask(8.0F), RangedInteger.of(30, 60)),
                new FirstShuffledTask<>(ImmutableList.of(Pair.of(new WalkRandomlyTask(IDLE_SPEED), 2), Pair.of(new WalkTowardsLookTargetTask(IDLE_SPEED, 3), 2),
                        Pair.of(new DummyTask(30, 60), 1)))));
        brain.addActivityWithConditions(Activity.FIGHT, ImmutableList.of(
                Pair.of(10, new MoveToTargetTask(1.0F)),
                Pair.of(11, new SupplementedTask<>(Creaking::canMove, new AttackTargetTask(40) {
                    @Override
                    protected boolean checkExtraStartConditions(ServerWorld level, MobEntity mob) {
                        LivingEntity target = mob.getBrain().getMemory(MemoryModuleType.ATTACK_TARGET).orElse(null);
                        return target != null && BrainUtil.canSee(mob, target) && creaking.isWithinMeleeAttackRange(target);
                    }
                })),
                Pair.of(12, new FindNewAttackTargetTask<Creaking>(target -> !PlayersInFollowRangeSensor.canAttack(creaking, target)))),
                ImmutableSet.of(Pair.of(MemoryModuleType.ATTACK_TARGET, MemoryModuleStatus.VALUE_PRESENT)));
        brain.setCoreActivities(ImmutableSet.of(Activity.CORE));
        brain.setDefaultActivity(Activity.IDLE);
        brain.useDefaultActivity();
        return brain;
    }

    static void updateActivity(Creaking creaking) {
        if (creaking.canMove()) {
            creaking.getBrain().setActiveActivityToFirstValid(ImmutableList.of(Activity.FIGHT, Activity.IDLE));
        } else {
            creaking.getBrain().useDefaultActivity();
        }
    }
}
