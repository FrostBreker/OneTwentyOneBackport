package fr.frostbreker.onetwentyone.compat.ai;

import com.google.common.collect.ImmutableMap;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.brain.memory.MemoryModuleStatus;
import net.minecraft.entity.ai.brain.memory.MemoryModuleType;
import net.minecraft.entity.ai.brain.task.Task;
import net.minecraft.world.server.ServerWorld;

/** Counts a memory down and forgets it at zero. */
public class CountDownCooldownTicks extends Task<LivingEntity> {
    private final MemoryModuleType<Integer> memory;

    public CountDownCooldownTicks(MemoryModuleType<Integer> memory) {
        super(ImmutableMap.of(memory, MemoryModuleStatus.VALUE_PRESENT));
        this.memory = memory;
    }

    @Override
    protected boolean timedOut(long time) {
        return false;
    }

    @Override
    protected boolean canStillUse(ServerWorld level, LivingEntity mob, long time) {
        return mob.getBrain().getMemory(this.memory).orElse(0) > 0;
    }

    @Override
    protected void tick(ServerWorld level, LivingEntity mob, long time) {
        mob.getBrain().setMemory(this.memory, mob.getBrain().getMemory(this.memory).orElse(1) - 1);
    }

    @Override
    protected void stop(ServerWorld level, LivingEntity mob, long time) {
        mob.getBrain().eraseMemory(this.memory);
    }
}
