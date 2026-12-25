package fr.frostbreker.onetwentyone.ghast;

import fr.frostbreker.onetwentyone.common.compat.C;
import fr.frostbreker.onetwentyone.common.compat.EntityPredicate;
import fr.frostbreker.onetwentyone.util.Later;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.entity.player.EntityPlayer;

import java.util.Comparator;

/** What a little ghast does. */
final class GhastlingGoals {
    private static final double SIGHT = 16.0D;

    private GhastlingGoals() {
    }

    /** Flies to a player who holds a snowball. */
    static class Tempt extends EntityAIBase {
        private static final double SPEED = 1.25D;
        private static final double CLOSE = 3.0D;
        private static final int PAUSE = 100;
        private final HappyGhast ghast;
        private final EntityPredicate conditions = new EntityPredicate().allowInvulnerable().allowSameTeam().allowNonAttackable().range(SIGHT).allowUnseeable()
                .selector(player -> C.isHolding(player, ChaseTheSkies.GHAST_FOOD));
        private EntityPlayer player;
        private int pause;

        Tempt(HappyGhast ghast) {
            this.ghast = ghast;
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
            this.ghast.getNavigator().clearPath();
            this.pause = Later.halfTicks(PAUSE);
        }

        @Override
        public void updateTask() {
            this.ghast.getLookHelper().setLookPositionWithEntity(this.player, 30.0F, 30.0F);
            if (this.ghast.getDistanceSq(this.player) < CLOSE * CLOSE) {
                this.ghast.getNavigator().clearPath();
            } else {
                this.ghast.getNavigator().tryMoveToXYZ(this.player.posX, C.getEyeY(this.player), this.player.posZ, SPEED);
            }
        }
    }

    /** Stays close to a player, or else to a grown animal. */
    static class Follow extends EntityAIBase {
        private static final double SPEED = 1.1D;
        private static final double CLOSE = 3.0D;
        private final HappyGhast ghast;
        private EntityLivingBase leader;
        private int recount;

        Follow(HappyGhast ghast) {
            this.ghast = ghast;
            this.setMutexBits(1);
        }

        @Override
        public boolean shouldExecute() {
            this.leader = new EntityPredicate().allowInvulnerable().allowSameTeam().allowNonAttackable().range(SIGHT).selector(entity -> !(entity instanceof EntityPlayer player && player.isSpectator())).nearestPlayer(this.ghast);
            if (this.leader == null) {
                this.leader = this.ghast.world.getEntitiesWithinAABB(EntityLivingBase.class, this.ghast.getEntityBoundingBox().grow(SIGHT),
                                entity -> !entity.isChild() && C.is(entity, ChaseTheSkies.FOLLOWABLE) && this.ghast.canEntityBeSeen(entity)).stream()
                        .min(Comparator.comparingDouble(this.ghast::getDistanceSq)).orElse(null);
            }
            return this.leader != null && this.ghast.getDistanceSq(this.leader) > CLOSE * CLOSE;
        }

        @Override
        public boolean shouldContinueExecuting() {
            double distance = this.ghast.getDistanceSq(this.leader);
            return this.leader.isEntityAlive() && distance > CLOSE * CLOSE && distance <= SIGHT * SIGHT;
        }

        @Override
        public void startExecuting() {
            this.recount = 0;
        }

        @Override
        public void resetTask() {
            this.leader = null;
            this.ghast.getNavigator().clearPath();
        }

        @Override
        public void updateTask() {
            this.ghast.getLookHelper().setLookPositionWithEntity(this.leader, 30.0F, 30.0F);
            if (--this.recount <= 0) {
                this.recount = 10;
                this.ghast.getNavigator().tryMoveToXYZ(this.leader.posX, C.getEyeY(this.leader), this.leader.posZ, SPEED);
            }
        }
    }
}
