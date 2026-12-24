package fr.frostbreker.onetwentyone.compat.ai;

import com.google.common.collect.ImmutableMap;
import net.minecraft.entity.CreatureEntity;
import net.minecraft.entity.ai.RandomPositionGenerator;
import net.minecraft.entity.ai.brain.memory.MemoryModuleStatus;
import net.minecraft.entity.ai.brain.memory.MemoryModuleType;
import net.minecraft.entity.ai.brain.memory.WalkTarget;
import net.minecraft.entity.ai.brain.task.Task;
import net.minecraft.pathfinding.PathType;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.world.server.ServerWorld;

import javax.annotation.Nullable;

/** Swims to a place of open water, as far as the water goes. */
public class RandomSwim extends Task<CreatureEntity> {
    private static final int[][] STEPS = {{1, 1}, {3, 3}, {5, 5}, {6, 5}, {7, 7}, {10, 7}};
    private static final int TRIES = 10;
    private final float speed;

    public RandomSwim(float speed) {
        super(ImmutableMap.of(MemoryModuleType.WALK_TARGET, MemoryModuleStatus.VALUE_ABSENT));
        this.speed = speed;
    }

    @Override
    protected boolean checkExtraStartConditions(ServerWorld level, CreatureEntity mob) {
        return mob.isInWaterOrBubble();
    }

    @Override
    protected void start(ServerWorld level, CreatureEntity mob, long time) {
        Vector3d place = target(mob);
        if (place != null) {
            mob.getBrain().setMemory(MemoryModuleType.WALK_TARGET, new WalkTarget(place, this.speed, 0));
        }
    }

    @Nullable
    private static Vector3d target(CreatureEntity mob) {
        Vector3d reached = null;
        for (int[] step : STEPS) {
            Vector3d next = reached == null ? swimmable(mob, step[0], step[1])
                    : mob.position().add(mob.position().vectorTo(reached).normalize().multiply(step[0], step[1], step[0]));
            if (next == null || mob.level.getFluidState(new BlockPos(next)).isEmpty()) {
                return reached;
            }
            reached = next;
        }
        return reached;
    }

    @Nullable
    private static Vector3d swimmable(CreatureEntity mob, int wide, int high) {
        Vector3d place = RandomPositionGenerator.getPos(mob, wide, high);
        for (int tries = 0; place != null && tries < TRIES; tries++) {
            BlockPos pos = new BlockPos(place);
            if (mob.level.getBlockState(pos).isPathfindable(mob.level, pos, PathType.WATER)) {
                break;
            }
            place = RandomPositionGenerator.getPos(mob, wide, high);
        }
        return place;
    }
}
