package fr.frostbreker.onetwentyone.compat;

import net.minecraft.block.BlockState;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.MobEntity;
import net.minecraft.entity.SpawnReason;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.server.ServerWorld;
import net.minecraftforge.common.ForgeHooks;

import java.util.Optional;

/** Looks for a place around a block where a mob can appear. */
public final class SpawnUtil {
    @FunctionalInterface
    public interface Strategy {
        boolean canSpawnOn(ServerWorld level, BlockPos below, BlockState ground, BlockPos above, BlockState space);
    }

    private SpawnUtil() {
    }

    public static <T extends MobEntity> Optional<T> trySpawnMob(EntityType<T> type, SpawnReason reason, ServerWorld level, BlockPos center,
                                                          int tries, int radius, int height, Strategy strategy) {
        for (int i = 0; i < tries; i++) {
            BlockPos column = center.offset(MathHelper.nextInt(level.random, -radius, radius), 0, MathHelper.nextInt(level.random, -radius, radius));
            BlockPos pos = level.getWorldBorder().isWithinBounds(column) ? findPlace(level, column, height, strategy) : null;
            T mob = pos == null ? null : type.create(level, null, null, null, pos, reason, false, false);
            if (mob == null) {
                continue;
            }
            int allowed = ForgeHooks.canEntitySpawn(mob, level, mob.getX(), mob.getY(), mob.getZ(), null, reason);
            if (allowed == 1 || allowed == 0 && mob.checkSpawnRules(level, reason) && mob.checkSpawnObstruction(level)) {
                level.addFreshEntityWithPassengers(mob);
                return Optional.of(mob);
            }
            mob.remove();
        }
        return Optional.empty();
    }

    private static BlockPos findPlace(ServerWorld level, BlockPos column, int height, Strategy strategy) {
        for (int y = height - 1; y >= -height - 1; y--) {
            BlockPos below = column.above(y);
            BlockPos above = below.above();
            if (strategy.canSpawnOn(level, below, level.getBlockState(below), above, level.getBlockState(above))) {
                return above;
            }
        }
        return null;
    }
}
