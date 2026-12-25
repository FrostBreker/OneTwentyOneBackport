package fr.frostbreker.onetwentyone.mounts;

import fr.frostbreker.onetwentyone.common.compat.C;
import net.minecraft.entity.EntityCreature;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.entity.ai.RandomPositionGenerator;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.math.Vec3d;

import java.util.ArrayList;
import java.util.List;

/**
 * What an animal does when nothing else happens: one activity after another, drawn at random by weight, like the
 * idle part of the brains of 1.20.
 */
public class IdleGoal extends EntityAIBase {
    protected final EntityCreature mob;
    private final double speed;
    private final List<Activity> activities = new ArrayList<>();
    private Activity current;
    private int ticksLeft;
    private EntityPlayer lookTarget;
    private Vec3d lookSide;
    private int lookTicks;

    public IdleGoal(EntityCreature mob, double speed) {
        this.mob = mob;
        this.speed = speed;
        this.setMutexBits(3);
    }

    /** Adds an activity that can be drawn {@code weight} times as often as one of weight 1. */
    public IdleGoal add(int weight, Activity activity) {
        for (int i = 0; i < weight; i++) {
            this.activities.add(activity);
        }
        return this;
    }

    public IdleGoal addStroll(int weight) {
        return this.add(weight, new Activity(0, 0) {
            @Override
            public boolean startExecuting() {
                Vec3d pos = IdleGoal.this.isWalking() || !IdleGoal.this.canWalk() ? null : RandomPositionGenerator.findRandomTarget(IdleGoal.this.mob, 10, 7);
                return pos != null && IdleGoal.this.mob.getNavigator().tryMoveToXYZ(pos.x, pos.y, pos.z, IdleGoal.this.speed);
            }
        });
    }

    public IdleGoal addWalkToLookTarget(int weight) {
        return this.add(weight, new Activity(0, 0) {
            @Override
            public boolean startExecuting() {
                EntityPlayer target = IdleGoal.this.lookTarget;
                return target != null && !IdleGoal.this.isWalking() && IdleGoal.this.canWalk() && IdleGoal.this.mob.getDistanceSq(target) > 9.0D
                        && IdleGoal.this.mob.getNavigator().tryMoveToEntityLiving(target, IdleGoal.this.speed);
            }
        });
    }

    public IdleGoal addLookAtPlayer(int weight) {
        return this.add(weight, new Activity(0, 0) {
            @Override
            public boolean startExecuting() {
                IdleGoal.this.lookAtPlayer();
                return IdleGoal.this.lookTarget != null;
            }
        });
    }

    /** Turns the head to a random side. */
    public IdleGoal addLookAround(int weight) {
        return this.add(weight, new Activity(0, 0) {
            @Override
            public boolean startExecuting() {
                if (IdleGoal.this.lookTicks > 0) {
                    return false;
                }
                double angle = IdleGoal.this.mob.getRNG().nextDouble() * Math.PI * 2.0D;
                IdleGoal.this.lookSide = new Vec3d(Math.cos(angle), 0.0D, Math.sin(angle));
                IdleGoal.this.lookTicks = 45 + IdleGoal.this.mob.getRNG().nextInt(46);
                return true;
            }
        });
    }

    public IdleGoal addNothing(int weight, int minTicks, int maxTicks) {
        return this.add(weight, new Activity(minTicks, maxTicks) {
            @Override
            public boolean startExecuting() {
                return true;
            }
        });
    }

    public boolean isWalking() {
        return !this.mob.getNavigator().noPath();
    }

    protected boolean canWalk() {
        return true;
    }

    private void lookAtPlayer() {
        EntityPlayer player = this.mob.world.getClosestPlayerToEntity(this.mob, 6.0D);
        if (player != null && this.lookTarget == null) {
            this.lookSide = null;
            this.lookTarget = player;
            this.lookTicks = 45 + this.mob.getRNG().nextInt(46);
        }
    }

    @Override
    public boolean shouldExecute() {
        return true;
    }

    @Override
    public void resetTask() {
        if (this.current != null) {
            this.current.stop(false);
            this.current = null;
        }
        this.lookTarget = null;
        this.lookSide = null;
        this.lookTicks = 0;
        this.mob.getNavigator().clearPath();
    }

    @Override
    public void updateTask() {
        if (this.lookTicks > 0) {
            this.lookTicks--;
        }
        if (this.lookTicks <= 0 || this.lookTarget != null && (!this.lookTarget.isEntityAlive() || this.mob.getDistanceSq(this.lookTarget) > 100.0D)) {
            this.lookTarget = null;
            this.lookSide = null;
        } else if (this.lookTarget != null) {
            this.mob.getLookHelper().setLookPositionWithEntity(this.lookTarget, this.mob.getHorizontalFaceSpeed(), this.mob.getVerticalFaceSpeed());
        } else if (this.lookSide != null) {
            this.mob.getLookHelper().setLookPosition(this.mob.posX + this.lookSide.x, C.getEyeY(this.mob), this.mob.posZ + this.lookSide.z, this.mob.getHorizontalFaceSpeed(), this.mob.getVerticalFaceSpeed());
        }
        if (this.current != null) {
            if (!this.current.canContinue()) {
                this.end(false);
            } else if (--this.ticksLeft <= 0) {
                this.end(true);
            }
            return;
        }
        List<Activity> left = new ArrayList<>(this.activities);
        while (!left.isEmpty()) {
            Activity next = left.get(this.mob.getRNG().nextInt(left.size()));
            if (next.startExecuting()) {
                if (next.maxTicks > 0) {
                    this.current = next;
                    this.ticksLeft = next.minTicks + this.mob.getRNG().nextInt(next.maxTicks - next.minTicks + 1);
                }
                return;
            }
            left.removeIf(activity -> activity == next);
        }
    }

    private void end(boolean finished) {
        Activity ended = this.current;
        this.current = null;
        ended.stop(finished);
    }

    /** One thing to do. With no duration it only starts something, such as a walk. */
    public abstract static class Activity {
        private final int minTicks;
        private final int maxTicks;

        protected Activity(int minTicks, int maxTicks) {
            this.minTicks = minTicks;
            this.maxTicks = maxTicks;
        }

        /** Returns false when the animal cannot do that now. */
        public abstract boolean startExecuting();

        public boolean canContinue() {
            return true;
        }

        /** @param finished true when the activity lasted its whole time */
        public void stop(boolean finished) {
        }
    }
}
