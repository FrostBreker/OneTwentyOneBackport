package fr.frostbreker.onetwentyone.mounts.spear;

import com.google.common.collect.ImmutableMap;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.brain.memory.MemoryModuleStatus;
import net.minecraft.entity.ai.brain.memory.MemoryModuleType;
import net.minecraft.entity.ai.brain.task.Task;
import net.minecraft.entity.monster.piglin.PiglinEntity;
import net.minecraft.util.math.EntityPosWrapper;
import net.minecraft.world.server.ServerWorld;

/** The same fight as {@link SpearGoal} for the piglins, who think with a brain. */
public class SpearBehavior extends Task<PiglinEntity> {
    private SpearTactics tactics = new SpearTactics();

    public SpearBehavior() {
        super(ImmutableMap.of(MemoryModuleType.ATTACK_TARGET, MemoryModuleStatus.VALUE_PRESENT));
    }

    private static boolean isArmed(PiglinEntity piglin) {
        return piglin.getBrain().hasMemoryValue(MemoryModuleType.ATTACK_TARGET) && piglin.getMainHandItem().getItem() instanceof SpearItem;
    }

    @Override
    protected boolean checkExtraStartConditions(ServerWorld level, PiglinEntity piglin) {
        return isArmed(piglin) && !piglin.isUsingItem();
    }

    @Override
    protected boolean canStillUse(ServerWorld level, PiglinEntity piglin, long time) {
        return isArmed(piglin) && !this.tactics.isDone();
    }

    @Override
    protected boolean timedOut(long time) {
        return false;
    }

    @Override
    protected void start(ServerWorld level, PiglinEntity piglin, long time) {
        piglin.setAggressive(true);
        this.tactics = new SpearTactics();
    }

    @Override
    protected void tick(ServerWorld level, PiglinEntity piglin, long time) {
        LivingEntity target = piglin.getBrain().getMemory(MemoryModuleType.ATTACK_TARGET).orElse(null);
        if (target != null) {
            piglin.getBrain().setMemory(MemoryModuleType.LOOK_TARGET, new EntityPosWrapper(target, true));
            this.tactics.tick(piglin, target);
        }
    }

    @Override
    protected void stop(ServerWorld level, PiglinEntity piglin, long time) {
        piglin.getNavigation().stop();
        piglin.setAggressive(false);
        piglin.stopUsingItem();
    }
}
