package fr.frostbreker.onetwentyone.compat;

import fr.frostbreker.onetwentyone.common.compat.EntityType;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.EntityLiving;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.WorldServer;

import javax.annotation.Nullable;
import java.util.Optional;

/** Looks for a place around a block where a mob can appear. */
public final class SpawnUtil {
    @FunctionalInterface
    public interface Strategy {
        boolean canSpawnOn(WorldServer level, BlockPos below, IBlockState ground, BlockPos above, IBlockState space);
    }

    private SpawnUtil() {
    }

    public static <T extends EntityLiving> Optional<T> trySpawnMob(EntityType<T> type, SpawnReason reason, WorldServer level, BlockPos center,
                                                                   int tries, int radius, int height, Strategy strategy) {
        for (int i = 0; i < tries; i++) {
            BlockPos column = center.add(MathHelper.getInt(level.rand, -radius, radius), 0, MathHelper.getInt(level.rand, -radius, radius));
            BlockPos pos = level.getWorldBorder().contains(column) ? findPlace(level, column, height, strategy) : null;
            T mob = pos == null ? null : type.create(level);
            if (mob == null) {
                continue;
            }
            mob.setLocationAndAngles(pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D, level.rand.nextFloat() * 360.0F, 0.0F);
            if (level.checkNoEntityCollision(mob.getEntityBoundingBox(), mob) && level.getCollisionBoxes(mob, mob.getEntityBoundingBox()).isEmpty()) {
                mob.onInitialSpawn(level.getDifficultyForLocation(pos), null);
                level.spawnEntity(mob);
                return Optional.of(mob);
            }
            mob.setDead();
        }
        return Optional.empty();
    }

    private static @Nullable BlockPos findPlace(WorldServer level, BlockPos column, int height, Strategy strategy) {
        for (int y = height - 1; y >= -height - 1; y--) {
            BlockPos below = column.up(y);
            BlockPos above = below.up();
            if (strategy.canSpawnOn(level, below, level.getBlockState(below), above, level.getBlockState(above))) {
                return above;
            }
        }
        return null;
    }
}
