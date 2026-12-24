package fr.frostbreker.onetwentyone.garden;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableSet;
import com.mojang.datafixers.util.Pair;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.ai.behavior.BehaviorUtils;
import net.minecraft.world.entity.ai.behavior.DoNothing;
import net.minecraft.world.entity.ai.behavior.LookAtTargetSink;
import net.minecraft.world.entity.ai.behavior.MeleeAttack;
import net.minecraft.world.entity.ai.behavior.MoveToTargetSink;
import net.minecraft.world.entity.ai.behavior.RandomStroll;
import net.minecraft.world.entity.ai.behavior.RunIf;
import net.minecraft.world.entity.ai.behavior.RunOne;
import net.minecraft.world.entity.ai.behavior.RunSometimes;
import net.minecraft.world.entity.ai.behavior.SetEntityLookTarget;
import net.minecraft.world.entity.ai.behavior.SetWalkTargetFromAttackTargetIfTargetOutOfReach;
import net.minecraft.world.entity.ai.behavior.SetWalkTargetFromLookTarget;
import net.minecraft.world.entity.ai.behavior.StartAttacking;
import net.minecraft.world.entity.ai.behavior.StopAttackingIfTargetInvalid;
import net.minecraft.world.entity.ai.behavior.Swim;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.MemoryStatus;
import net.minecraft.world.entity.ai.sensing.Sensor;
import net.minecraft.world.entity.ai.sensing.SensorType;
import net.minecraft.world.entity.schedule.Activity;

final class CreakingAi {
    private static final float IDLE_SPEED = 0.3F;
    private static final ImmutableList<MemoryModuleType<?>> MEMORIES = ImmutableList.of(MemoryModuleType.NEAREST_LIVING_ENTITIES,
            MemoryModuleType.NEAREST_VISIBLE_LIVING_ENTITIES, MemoryModuleType.NEAREST_PLAYERS, MemoryModuleType.NEAREST_VISIBLE_PLAYER,
            MemoryModuleType.NEAREST_VISIBLE_ATTACKABLE_PLAYER, MemoryModuleType.LOOK_TARGET, MemoryModuleType.WALK_TARGET,
            MemoryModuleType.CANT_REACH_WALK_TARGET_SINCE, MemoryModuleType.PATH, MemoryModuleType.ATTACK_TARGET, MemoryModuleType.ATTACK_COOLING_DOWN);

    private CreakingAi() {
    }

    static Brain.Provider<Creaking> brainProvider() {
        ImmutableList<SensorType<? extends Sensor<? super Creaking>>> sensors = ImmutableList.of(SensorType.NEAREST_LIVING_ENTITIES, PaleGarden.PLAYERS_IN_FOLLOW_RANGE.get());
        return Brain.provider(MEMORIES, sensors);
    }

    static Brain<Creaking> makeBrain(Creaking creaking, Brain<Creaking> brain) {
        brain.addActivity(Activity.CORE, 0, ImmutableList.of(new Swim(0.8F) {
            @Override
            protected boolean checkExtraStartConditions(ServerLevel level, Mob mob) {
                return creaking.canMove() && super.checkExtraStartConditions(level, mob);
            }
        }, new LookAtTargetSink(45, 90), new MoveToTargetSink()));
        brain.addActivity(Activity.IDLE, 10, ImmutableList.of(
                new StartAttacking<Creaking>(Creaking::isActive, mob -> mob.getBrain().getMemory(MemoryModuleType.NEAREST_VISIBLE_ATTACKABLE_PLAYER)),
                new RunSometimes<>(new SetEntityLookTarget(8.0F), UniformInt.of(30, 60)),
                new RunOne<>(ImmutableList.of(Pair.of(new RandomStroll(IDLE_SPEED), 2), Pair.of(new SetWalkTargetFromLookTarget(IDLE_SPEED, 3), 2),
                        Pair.of(new DoNothing(30, 60), 1)))));
        brain.addActivityWithConditions(Activity.FIGHT, ImmutableList.of(
                Pair.of(10, new SetWalkTargetFromAttackTargetIfTargetOutOfReach(1.0F)),
                Pair.of(11, new RunIf<>(Creaking::canMove, new MeleeAttack(40) {
                    @Override
                    protected boolean checkExtraStartConditions(ServerLevel level, Mob mob) {
                        LivingEntity target = mob.getBrain().getMemory(MemoryModuleType.ATTACK_TARGET).orElse(null);
                        return target != null && BehaviorUtils.canSee(mob, target) && creaking.isWithinMeleeAttackRange(target);
                    }
                })),
                Pair.of(12, new StopAttackingIfTargetInvalid<Creaking>(target -> !PlayersInFollowRangeSensor.canAttack(creaking, target)))),
                ImmutableSet.of(Pair.of(MemoryModuleType.ATTACK_TARGET, MemoryStatus.VALUE_PRESENT)));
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
