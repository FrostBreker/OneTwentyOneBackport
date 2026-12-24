package fr.frostbreker.onetwentyone.compat.ai;

import com.google.common.collect.ImmutableMap;
import fr.frostbreker.onetwentyone.mounts.MountsOfMayhem;
import net.minecraft.entity.CreatureEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.brain.Brain;
import net.minecraft.entity.ai.brain.memory.MemoryModuleStatus;
import net.minecraft.entity.ai.brain.memory.MemoryModuleType;
import net.minecraft.entity.ai.brain.memory.WalkTarget;
import net.minecraft.entity.ai.brain.task.Task;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.EntityPosWrapper;
import net.minecraft.world.server.ServerWorld;

import java.util.function.Function;

/** Follows the player with the food. */
public class FollowTemptation extends Task<CreatureEntity> {
    private static final int PAUSE = 100;
    private static final double CLOSE = 2.5D;
    private final Function<LivingEntity, Float> speed;

    public FollowTemptation(Function<LivingEntity, Float> speed) {
        super(ImmutableMap.of(MountsOfMayhem.TEMPTATION_PAUSE.get(), MemoryModuleStatus.VALUE_ABSENT, MountsOfMayhem.TEMPTING_PLAYER.get(), MemoryModuleStatus.VALUE_PRESENT,
                MemoryModuleType.BREED_TARGET, MemoryModuleStatus.VALUE_ABSENT, MemoryModuleType.LOOK_TARGET, MemoryModuleStatus.REGISTERED,
                MemoryModuleType.WALK_TARGET, MemoryModuleStatus.REGISTERED));
        this.speed = speed;
    }

    @Override
    protected boolean timedOut(long time) {
        return false;
    }

    @Override
    protected boolean canStillUse(ServerWorld level, CreatureEntity mob, long time) {
        return mob.getBrain().hasMemoryValue(MountsOfMayhem.TEMPTING_PLAYER.get()) && !mob.getBrain().hasMemoryValue(MemoryModuleType.BREED_TARGET);
    }

    @Override
    protected void stop(ServerWorld level, CreatureEntity mob, long time) {
        Brain<?> brain = mob.getBrain();
        brain.setMemory(MountsOfMayhem.TEMPTATION_PAUSE.get(), PAUSE);
        brain.eraseMemory(MemoryModuleType.WALK_TARGET);
        brain.eraseMemory(MemoryModuleType.LOOK_TARGET);
    }

    @Override
    protected void tick(ServerWorld level, CreatureEntity mob, long time) {
        Brain<?> brain = mob.getBrain();
        PlayerEntity player = brain.getMemory(MountsOfMayhem.TEMPTING_PLAYER.get()).orElse(null);
        if (player == null) {
            return;
        }
        brain.setMemory(MemoryModuleType.LOOK_TARGET, new EntityPosWrapper(player, true));
        if (mob.distanceToSqr(player) < CLOSE * CLOSE) {
            brain.eraseMemory(MemoryModuleType.WALK_TARGET);
        } else {
            brain.setMemory(MemoryModuleType.WALK_TARGET, new WalkTarget(new EntityPosWrapper(player, false), this.speed.apply(mob), 2));
        }
    }
}
