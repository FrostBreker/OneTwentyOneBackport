package fr.frostbreker.onetwentyone.compat.ai;

import net.minecraft.entity.MobEntity;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.ai.controller.MovementController;
import net.minecraft.util.math.MathHelper;

/** Swims in long curves, like a dolphin. */
public class SmoothSwimmingMoveControl extends MovementController {
    private static final float TO_DEGREES = 180.0F / (float) Math.PI;
    private final int maxTurnX;
    private final int maxTurnY;
    private final float inWater;
    private final float outside;
    private final boolean rises;

    public SmoothSwimmingMoveControl(MobEntity mob, int maxTurnX, int maxTurnY, float inWater, float outside, boolean rises) {
        super(mob);
        this.maxTurnX = maxTurnX;
        this.maxTurnY = maxTurnY;
        this.inWater = inWater;
        this.outside = outside;
        this.rises = rises;
    }

    @Override
    public void tick() {
        if (this.rises && this.mob.isInWater()) {
            this.mob.setDeltaMovement(this.mob.getDeltaMovement().add(0.0D, 0.005D, 0.0D));
        }
        if (this.operation != MovementController.Action.MOVE_TO || this.mob.getNavigation().isDone()) {
            this.mob.setSpeed(0.0F);
            this.mob.setXxa(0.0F);
            this.mob.setYya(0.0F);
            this.mob.setZza(0.0F);
            return;
        }
        double x = this.wantedX - this.mob.getX();
        double y = this.wantedY - this.mob.getY();
        double z = this.wantedZ - this.mob.getZ();
        if (x * x + y * y + z * z < 2.5E-7D) {
            this.mob.setZza(0.0F);
            return;
        }
        this.mob.yRot = this.rotlerp(this.mob.yRot, (float) MathHelper.atan2(z, x) * TO_DEGREES - 90.0F, this.maxTurnY);
        this.mob.yBodyRot = this.mob.yRot;
        this.mob.yHeadRot = this.mob.yRot;
        float speed = (float) (this.speedModifier * this.mob.getAttributeValue(Attributes.MOVEMENT_SPEED));
        if (!this.mob.isInWater()) {
            this.mob.setSpeed(speed * this.outside);
            return;
        }
        this.mob.setSpeed(speed * this.inWater);
        double flat = Math.sqrt(x * x + z * z);
        if (Math.abs(y) > 1.0E-5D || flat > 1.0E-5D) {
            float down = MathHelper.wrapDegrees(-(float) MathHelper.atan2(y, flat) * TO_DEGREES);
            this.mob.xRot = this.rotlerp(this.mob.xRot, MathHelper.clamp(down, -this.maxTurnX, this.maxTurnX), 5.0F);
        }
        this.mob.zza = MathHelper.cos(this.mob.xRot / TO_DEGREES) * speed;
        this.mob.yya = -MathHelper.sin(this.mob.xRot / TO_DEGREES) * speed;
    }
}
