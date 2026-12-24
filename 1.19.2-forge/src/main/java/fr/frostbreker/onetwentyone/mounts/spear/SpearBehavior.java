package fr.frostbreker.onetwentyone.mounts.spear;

import com.google.common.collect.ImmutableMap;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.behavior.Behavior;
import net.minecraft.world.entity.ai.behavior.EntityTracker;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.MemoryStatus;
import net.minecraft.world.entity.monster.piglin.Piglin;

/** The same fight as {@link SpearGoal} for the piglins, who think with a brain. */
public class SpearBehavior extends Behavior<Piglin> {
    private SpearTactics tactics = new SpearTactics();

    public SpearBehavior() {
        super(ImmutableMap.of(MemoryModuleType.ATTACK_TARGET, MemoryStatus.VALUE_PRESENT));
    }

    private static boolean isArmed(Piglin piglin) {
        return piglin.getBrain().hasMemoryValue(MemoryModuleType.ATTACK_TARGET) && piglin.getMainHandItem().getItem() instanceof SpearItem;
    }

    @Override
    protected boolean checkExtraStartConditions(ServerLevel level, Piglin piglin) {
        return isArmed(piglin) && !piglin.isUsingItem();
    }

    @Override
    protected boolean canStillUse(ServerLevel level, Piglin piglin, long time) {
        return isArmed(piglin) && !this.tactics.isDone();
    }

    @Override
    protected boolean timedOut(long time) {
        return false;
    }

    @Override
    protected void start(ServerLevel level, Piglin piglin, long time) {
        piglin.setAggressive(true);
        this.tactics = new SpearTactics();
    }

    @Override
    protected void tick(ServerLevel level, Piglin piglin, long time) {
        LivingEntity target = piglin.getBrain().getMemory(MemoryModuleType.ATTACK_TARGET).orElse(null);
        if (target != null) {
            piglin.getBrain().setMemory(MemoryModuleType.LOOK_TARGET, new EntityTracker(target, true));
            this.tactics.tick(piglin, target);
        }
    }

    @Override
    protected void stop(ServerLevel level, Piglin piglin, long time) {
        piglin.getNavigation().stop();
        piglin.setAggressive(false);
        piglin.stopUsingItem();
    }
}
