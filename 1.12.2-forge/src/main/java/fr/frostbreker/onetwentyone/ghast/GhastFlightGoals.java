package fr.frostbreker.onetwentyone.ghast;

import fr.frostbreker.onetwentyone.common.compat.C;
import fr.frostbreker.onetwentyone.common.compat.EntityPredicate;
import fr.frostbreker.onetwentyone.common.gen.Heightmap;
import fr.frostbreker.onetwentyone.util.Later;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

import java.util.Random;

/** What a grown happy ghast does. */
final class GhastFlightGoals {
    private GhastFlightGoals() {
    }

    /** Comes to a player who holds a snowball, or a harness when it wears none. */
    static class Tempt extends EntityAIBase {
        private static final int PAUSE = 100;
        private static final double CLOSE = 7.0D;
        private final HappyGhast ghast;
        private final EntityPredicate conditions;
        private EntityPlayer player;
        private int pause;

        Tempt(HappyGhast ghast) {
            this.ghast = ghast;
            this.conditions = new EntityPredicate().allowInvulnerable().allowSameTeam().allowNonAttackable().range(16.0D).allowUnseeable()
                    .selector(player -> C.isHolding(player, ghast.hasHarness() ? ChaseTheSkies.GHAST_FOOD : ChaseTheSkies.GHAST_TEMPT_ITEMS));
            this.setMutexBits(3);
        }

        @Override
        public boolean shouldExecute() {
            if (this.pause > 0) {
                this.pause--;
                return false;
            }
            this.player = this.conditions.nearestPlayer(this.ghast);
            return this.player != null;
        }

        @Override
        public boolean shouldContinueExecuting() {
            return this.shouldExecute();
        }

        @Override
        public void resetTask() {
            this.player = null;
            ((GhastMoveControl) this.ghast.getMoveHelper()).halt();
            this.pause = Later.halfTicks(PAUSE);
        }

        @Override
        public void updateTask() {
            this.ghast.getLookHelper().setLookPositionWithEntity(this.player, this.ghast.getHorizontalFaceSpeed() + 20, this.ghast.getVerticalFaceSpeed());
            if (this.ghast.getDistanceSq(this.player) < CLOSE * CLOSE) {
                ((GhastMoveControl) this.ghast.getMoveHelper()).halt();
            } else {
                Vec3d goal = this.player.getPositionEyes(1.0F).subtract(this.ghast.getPositionVector()).scale(this.ghast.getRNG().nextDouble()).add(this.ghast.getPositionVector());
                this.ghast.getMoveHelper().setMoveTo(goal.x, goal.y, goal.z, 1.0D);
            }
        }
    }

    /** Floats from place to place, never far from the ground. */
    static class Wander extends EntityAIBase {
        private static final int ATTEMPTS = 64;
        private static final int BLOCK_DISTANCE = 16;
        private final HappyGhast ghast;

        Wander(HappyGhast ghast) {
            this.ghast = ghast;
            this.setMutexBits(1);
        }

        @Override
        public boolean shouldExecute() {
            if (!this.ghast.getMoveHelper().isUpdating()) {
                return true;
            }
            double distance = this.ghast.getDistanceSq(this.ghast.getMoveHelper().getX(), this.ghast.getMoveHelper().getY(), this.ghast.getMoveHelper().getZ());
            return distance < 1.0D || distance > 3600.0D;
        }

        @Override
        public boolean shouldContinueExecuting() {
            return false;
        }

        @Override
        public void startExecuting() {
            Vec3d goal = this.pick();
            this.ghast.getMoveHelper().setMoveTo(goal.x, goal.y, goal.z, 1.0D);
        }

        private Vec3d pick() {
            World level = this.ghast.world;
            Vec3d goal = null;
            for (int i = 0; i < ATTEMPTS; i++) {
                Vec3d next = this.random();
                goal = this.ghast.hasHome() && !this.ghast.isWithinHomeDistanceFromPosition(new BlockPos(next)) ? null : next;
                if (goal != null && isNearBlocks(level, new BlockPos(goal))) {
                    return goal;
                }
            }
            if (goal == null) {
                goal = this.random();
            }
            BlockPos pos = new BlockPos(goal);
            int ground = Heightmap.MOTION_BLOCKING.height(level, pos.getX(), pos.getZ());
            return ground < pos.getY() && ground > 0 ? new Vec3d(goal.x, this.ghast.posY - Math.abs(this.ghast.posY - goal.y), goal.z) : goal;
        }

        private Vec3d random() {
            Random random = this.ghast.getRNG();
            return this.ghast.getPositionVector().add((random.nextFloat() * 2.0F - 1.0F) * 16.0F, (random.nextFloat() * 2.0F - 1.0F) * 16.0F, (random.nextFloat() * 2.0F - 1.0F) * 16.0F);
        }

        private static boolean isNearBlocks(World level, BlockPos pos) {
            if (level.isAirBlock(pos)) {
                for (EnumFacing direction : EnumFacing.values()) {
                    for (int i = 1; i < BLOCK_DISTANCE; i++) {
                        if (!level.isAirBlock(pos.offset(direction, i))) {
                            return true;
                        }
                    }
                }
            }
            return false;
        }
    }
}
