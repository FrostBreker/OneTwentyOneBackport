package fr.frostbreker.onetwentyone.ghast;

import fr.frostbreker.onetwentyone.util.Later;
import net.minecraft.entity.EntityPredicate;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.entity.player.PlayerEntity;

import java.util.Comparator;
import java.util.EnumSet;

/** What a little ghast does. */
final class GhastlingGoals {
    private static final double SIGHT = 16.0D;

    private GhastlingGoals() {
    }

    /** Flies to a player who holds a snowball. */
    static class Tempt extends Goal {
        private static final double SPEED = 1.25D;
        private static final double CLOSE = 3.0D;
        private static final int PAUSE = 100;
        private final HappyGhast ghast;
        private final EntityPredicate conditions = new EntityPredicate().allowInvulnerable().allowSameTeam().allowNonAttackable().range(SIGHT).allowUnseeable()
                .selector(player -> player.isHolding(stack -> stack.is(ChaseTheSkies.GHAST_FOOD)));
        private PlayerEntity player;
        private int pause;

        Tempt(HappyGhast ghast) {
            this.ghast = ghast;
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
            this.ghast.getNavigation().stop();
            this.pause = Later.halfTicks(PAUSE);
        }

        @Override
        public void tick() {
            this.ghast.getLookControl().setLookAt(this.player, 30.0F, 30.0F);
            if (this.ghast.distanceToSqr(this.player) < CLOSE * CLOSE) {
                this.ghast.getNavigation().stop();
            } else {
                this.ghast.getNavigation().moveTo(this.player.getX(), this.player.getEyeY(), this.player.getZ(), SPEED);
            }
        }
    }

    /** Stays close to a player, or else to a grown animal. */
    static class Follow extends Goal {
        private static final double SPEED = 1.1D;
        private static final double CLOSE = 3.0D;
        private final HappyGhast ghast;
        private LivingEntity leader;
        private int recount;

        Follow(HappyGhast ghast) {
            this.ghast = ghast;
            this.setFlags(EnumSet.of(Flag.MOVE));
        }

        @Override
        public boolean canUse() {
            this.leader = this.ghast.level.getNearestPlayer(new EntityPredicate().allowInvulnerable().allowSameTeam().allowNonAttackable().range(SIGHT).selector(player -> !player.isSpectator()), this.ghast);
            if (this.leader == null) {
                this.leader = this.ghast.level.getEntitiesOfClass(LivingEntity.class, this.ghast.getBoundingBox().inflate(SIGHT),
                                entity -> !entity.isBaby() && entity.getType().is(ChaseTheSkies.FOLLOWABLE) && this.ghast.canSee(entity)).stream()
                        .min(Comparator.comparingDouble(this.ghast::distanceToSqr)).orElse(null);
            }
            return this.leader != null && this.ghast.distanceToSqr(this.leader) > CLOSE * CLOSE;
        }

        @Override
        public boolean canContinueToUse() {
            double distance = this.ghast.distanceToSqr(this.leader);
            return this.leader.isAlive() && distance > CLOSE * CLOSE && distance <= SIGHT * SIGHT;
        }

        @Override
        public void start() {
            this.recount = 0;
        }

        @Override
        public void stop() {
            this.leader = null;
            this.ghast.getNavigation().stop();
        }

        @Override
        public void tick() {
            this.ghast.getLookControl().setLookAt(this.leader, 30.0F, 30.0F);
            if (--this.recount <= 0) {
                this.recount = 10;
                this.ghast.getNavigation().moveTo(this.leader.getX(), this.leader.getEyeY(), this.leader.getZ(), SPEED);
            }
        }
    }
}
