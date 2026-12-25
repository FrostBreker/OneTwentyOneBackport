package fr.frostbreker.onetwentyone.garden;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.util.EnumHand;

/** Walks to the prey as long as nobody looks, and hits it every two seconds. */
class CreakingAttack extends EntityAIBase {
    private static final int REST = 40;
    private final Creaking creaking;
    private int nextPath;
    private int nextHit;

    CreakingAttack(Creaking creaking) {
        this.creaking = creaking;
        this.setMutexBits(3);
    }

    @Override
    public boolean shouldExecute() {
        return this.creaking.canMove() && this.creaking.getAttackTarget() != null;
    }

    @Override
    public void startExecuting() {
        this.nextPath = 0;
    }

    @Override
    public void resetTask() {
        this.creaking.getNavigator().clearPath();
    }

    @Override
    public void updateTask() {
        EntityLivingBase target = this.creaking.getAttackTarget();
        this.creaking.getLookHelper().setLookPositionWithEntity(target, 30.0F, 30.0F);
        if (--this.nextPath <= 0) {
            this.nextPath = 4 + this.creaking.getRNG().nextInt(7);
            this.creaking.getNavigator().tryMoveToEntityLiving(target, 1.0D);
        }
        int now = this.creaking.ticksExisted;
        if (now >= this.nextHit && this.creaking.isWithinMeleeAttackRange(target) && this.creaking.getEntitySenses().canSee(target)) {
            this.nextHit = now + REST;
            this.creaking.swingArm(EnumHand.MAIN_HAND);
            this.creaking.attackEntityAsMob(target);
        }
    }
}
