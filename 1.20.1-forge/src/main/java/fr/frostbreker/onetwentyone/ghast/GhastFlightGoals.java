package fr.frostbreker.onetwentyone.ghast;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;

import java.util.EnumSet;

/** What a grown happy ghast does. */
final class GhastFlightGoals {
    private GhastFlightGoals() {
    }

    /** Comes to a player who holds a snowball, or a harness when it wears none. */
    static class Tempt extends Goal {
        private static final int PAUSE = 100;
        private static final double CLOSE = 7.0D;
        private final HappyGhast ghast;
        private final TargetingConditions conditions;
        private Player player;
        private int pause;

        Tempt(HappyGhast ghast) {
            this.ghast = ghast;
            this.conditions = TargetingConditions.forNonCombat().range(16.0D).ignoreLineOfSight().selector(player -> player.isHolding(stack ->
                    stack.is(ghast.hasHarness() ? ChaseTheSkies.GHAST_FOOD : ChaseTheSkies.GHAST_TEMPT_ITEMS)));
            this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            if (this.pause > 0) {
                this.pause--;
                return false;
            }
            this.player = this.ghast.level().getNearestPlayer(this.conditions, this.ghast);
            return this.player != null;
        }

        @Override
        public boolean canContinueToUse() {
            return this.canUse();
        }

        @Override
        public void stop() {
            this.player = null;
            ((GhastMoveControl) this.ghast.getMoveControl()).halt();
            this.pause = reducedTickDelay(PAUSE);
        }

        @Override
        public void tick() {
            this.ghast.getLookControl().setLookAt(this.player, this.ghast.getMaxHeadYRot() + 20, this.ghast.getMaxHeadXRot());
            if (this.ghast.distanceToSqr(this.player) < CLOSE * CLOSE) {
                ((GhastMoveControl) this.ghast.getMoveControl()).halt();
            } else {
                Vec3 goal = this.player.getEyePosition().subtract(this.ghast.position()).scale(this.ghast.getRandom().nextDouble()).add(this.ghast.position());
                this.ghast.getMoveControl().setWantedPosition(goal.x, goal.y, goal.z, 1.0D);
            }
        }
    }

    /** Floats from place to place, never far from the ground. */
    static class Wander extends Goal {
        private static final int ATTEMPTS = 64;
        private static final int BLOCK_DISTANCE = 16;
        private final HappyGhast ghast;

        Wander(HappyGhast ghast) {
            this.ghast = ghast;
            this.setFlags(EnumSet.of(Flag.MOVE));
        }

        @Override
        public boolean canUse() {
            if (!this.ghast.getMoveControl().hasWanted()) {
                return true;
            }
            double distance = this.ghast.distanceToSqr(this.ghast.getMoveControl().getWantedX(), this.ghast.getMoveControl().getWantedY(), this.ghast.getMoveControl().getWantedZ());
            return distance < 1.0D || distance > 3600.0D;
        }

        @Override
        public boolean canContinueToUse() {
            return false;
        }

        @Override
        public void start() {
            Vec3 goal = this.pick();
            this.ghast.getMoveControl().setWantedPosition(goal.x, goal.y, goal.z, 1.0D);
        }

        private Vec3 pick() {
            Level level = this.ghast.level();
            Vec3 goal = null;
            for (int i = 0; i < ATTEMPTS; i++) {
                Vec3 next = this.random();
                goal = this.ghast.hasRestriction() && !this.ghast.isWithinRestriction(BlockPos.containing(next)) ? null : next;
                if (goal != null && isNearBlocks(level, BlockPos.containing(goal))) {
                    return goal;
                }
            }
            if (goal == null) {
                goal = this.random();
            }
            BlockPos pos = BlockPos.containing(goal);
            int ground = level.getHeight(Heightmap.Types.MOTION_BLOCKING, pos.getX(), pos.getZ());
            return ground < pos.getY() && ground > level.getMinBuildHeight() ? new Vec3(goal.x, this.ghast.getY() - Math.abs(this.ghast.getY() - goal.y), goal.z) : goal;
        }

        private Vec3 random() {
            RandomSource random = this.ghast.getRandom();
            return this.ghast.position().add((random.nextFloat() * 2.0F - 1.0F) * 16.0F, (random.nextFloat() * 2.0F - 1.0F) * 16.0F, (random.nextFloat() * 2.0F - 1.0F) * 16.0F);
        }

        private static boolean isNearBlocks(Level level, BlockPos pos) {
            if (level.isEmptyBlock(pos)) {
                for (Direction direction : Direction.values()) {
                    for (int i = 1; i < BLOCK_DISTANCE; i++) {
                        if (!level.isEmptyBlock(pos.relative(direction, i))) {
                            return true;
                        }
                    }
                }
            }
            return false;
        }
    }
}
