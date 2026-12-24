package fr.frostbreker.onetwentyone.ghast;

import fr.frostbreker.onetwentyone.util.Later;
import net.minecraft.entity.EntityPredicate;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.Direction;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.world.World;
import net.minecraft.world.gen.Heightmap;

import java.util.EnumSet;
import java.util.Random;

/** What a grown happy ghast does. */
final class GhastFlightGoals {
    private GhastFlightGoals() {
    }

    /** Comes to a player who holds a snowball, or a harness when it wears none. */
    static class Tempt extends Goal {
        private static final int PAUSE = 100;
        private static final double CLOSE = 7.0D;
        private final HappyGhast ghast;
        private final EntityPredicate conditions;
        private PlayerEntity player;
        private int pause;

        Tempt(HappyGhast ghast) {
            this.ghast = ghast;
            this.conditions = new EntityPredicate().allowInvulnerable().allowSameTeam().allowNonAttackable().range(16.0D).allowUnseeable().selector(player -> player.isHolding(stack ->
                    stack.is(ghast.hasHarness() ? ChaseTheSkies.GHAST_FOOD : ChaseTheSkies.GHAST_TEMPT_ITEMS)));
            this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            if (this.pause > 0) {
                this.pause--;
                return false;
            }
            this.player = this.ghast.level.getNearestPlayer(this.conditions, this.ghast);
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
            this.pause = Later.halfTicks(PAUSE);
        }

        @Override
        public void tick() {
            this.ghast.getLookControl().setLookAt(this.player, this.ghast.getMaxHeadYRot() + 20, this.ghast.getMaxHeadXRot());
            if (this.ghast.distanceToSqr(this.player) < CLOSE * CLOSE) {
                ((GhastMoveControl) this.ghast.getMoveControl()).halt();
            } else {
                Vector3d goal = this.player.getEyePosition(1.0F).subtract(this.ghast.position()).scale(this.ghast.getRandom().nextDouble()).add(this.ghast.position());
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
            Vector3d goal = this.pick();
            this.ghast.getMoveControl().setWantedPosition(goal.x, goal.y, goal.z, 1.0D);
        }

        private Vector3d pick() {
            World level = this.ghast.level;
            Vector3d goal = null;
            for (int i = 0; i < ATTEMPTS; i++) {
                Vector3d next = this.random();
                goal = this.ghast.hasRestriction() && !this.ghast.isWithinRestriction(new BlockPos(next)) ? null : next;
                if (goal != null && isNearBlocks(level, new BlockPos(goal))) {
                    return goal;
                }
            }
            if (goal == null) {
                goal = this.random();
            }
            BlockPos pos = new BlockPos(goal);
            int ground = level.getHeight(Heightmap.Type.MOTION_BLOCKING, pos.getX(), pos.getZ());
            return ground < pos.getY() && ground > 0 ? new Vector3d(goal.x, this.ghast.getY() - Math.abs(this.ghast.getY() - goal.y), goal.z) : goal;
        }

        private Vector3d random() {
            Random random = this.ghast.getRandom();
            return this.ghast.position().add((random.nextFloat() * 2.0F - 1.0F) * 16.0F, (random.nextFloat() * 2.0F - 1.0F) * 16.0F, (random.nextFloat() * 2.0F - 1.0F) * 16.0F);
        }

        private static boolean isNearBlocks(World level, BlockPos pos) {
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
