package fr.frostbreker.onetwentyone.mounts.spear;

import net.minecraft.entity.EntityCreature;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.entity.monster.EntityZombie;

/** A monster with a spear runs at its target, goes through, turns and comes again. */
public class SpearGoal extends EntityAIBase {
    private final EntityCreature mob;
    private SpearTactics tactics;

    public SpearGoal(EntityCreature mob) {
        this.mob = mob;
        this.setMutexBits(3);
    }

    private void raise(boolean up) {
        if (this.mob instanceof EntityZombie zombie) {
            zombie.setArmsRaised(up);
        }
    }

    private boolean isArmed() {
        return this.mob.getAttackTarget() != null && this.mob.getHeldItemMainhand().getItem() instanceof SpearItem;
    }

    @Override
    public boolean shouldExecute() {
        return this.isArmed() && !this.mob.isHandActive();
    }

    @Override
    public boolean shouldContinueExecuting() {
        return this.tactics != null && !this.tactics.isDone() && this.isArmed();
    }

    @Override
    public void startExecuting() {
        this.raise(true);
        this.tactics = new SpearTactics();
    }

    @Override
    public void resetTask() {
        this.mob.getNavigator().clearPath();
        this.raise(false);
        this.mob.resetActiveHand();
        this.tactics = null;
    }

    @Override
    public void updateTask() {
        if (this.tactics != null && this.mob.getAttackTarget() != null) {
            this.mob.faceEntity(this.mob.getAttackTarget(), 30.0F, 30.0F);
            this.mob.getLookHelper().setLookPositionWithEntity(this.mob.getAttackTarget(), 30.0F, 30.0F);
            this.tactics.tick(this.mob, this.mob.getAttackTarget());
        }
    }
}
