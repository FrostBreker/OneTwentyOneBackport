package fr.frostbreker.onetwentyone.compat.ai;

import com.google.common.collect.ImmutableMap;
import net.minecraft.entity.CreatureEntity;
import net.minecraft.entity.ai.RandomPositionGenerator;
import net.minecraft.entity.ai.brain.memory.MemoryModuleStatus;
import net.minecraft.entity.ai.brain.memory.MemoryModuleType;
import net.minecraft.entity.ai.brain.memory.WalkTarget;
import net.minecraft.entity.ai.brain.task.Task;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.world.server.ServerWorld;

/** Flees for some seconds after a blow. */
public class AnimalPanic extends Task<CreatureEntity> {
    private final float speed;

    public AnimalPanic(float speed) {
        super(ImmutableMap.of(MemoryModuleType.HURT_BY, MemoryModuleStatus.VALUE_PRESENT), 100, 120);
        this.speed = speed;
    }

    @Override
    protected boolean canStillUse(ServerWorld level, CreatureEntity mob, long time) {
        return true;
    }

    @Override
    protected void start(ServerWorld level, CreatureEntity mob, long time) {
        mob.getBrain().eraseMemory(MemoryModuleType.WALK_TARGET);
    }

    @Override
    protected void tick(ServerWorld level, CreatureEntity mob, long time) {
        if (mob.getNavigation().isDone()) {
            Vector3d place = mob.isInWater() ? RandomPositionGenerator.getPos(mob, 5, 4) : RandomPositionGenerator.getLandPos(mob, 5, 4);
            if (place != null) {
                mob.getBrain().setMemory(MemoryModuleType.WALK_TARGET, new WalkTarget(place, this.speed, 0));
            }
        }
    }
}
