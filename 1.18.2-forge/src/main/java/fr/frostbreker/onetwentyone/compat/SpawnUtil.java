package fr.frostbreker.onetwentyone.compat;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.ForgeHooks;

import java.util.Optional;

/** Looks for a place around a block where a mob can appear. */
public final class SpawnUtil {
    @FunctionalInterface
    public interface Strategy {
        boolean canSpawnOn(ServerLevel level, BlockPos below, BlockState ground, BlockPos above, BlockState space);
    }

    private SpawnUtil() {
    }

    public static <T extends Mob> Optional<T> trySpawnMob(EntityType<T> type, MobSpawnType reason, ServerLevel level, BlockPos center,
                                                          int tries, int radius, int height, Strategy strategy) {
        for (int i = 0; i < tries; i++) {
            BlockPos column = center.offset(Mth.randomBetweenInclusive(level.random, -radius, radius), 0, Mth.randomBetweenInclusive(level.random, -radius, radius));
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
            mob.discard();
        }
        return Optional.empty();
    }

    private static BlockPos findPlace(ServerLevel level, BlockPos column, int height, Strategy strategy) {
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
