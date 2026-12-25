package fr.frostbreker.onetwentyone.compat.ai;

import fr.frostbreker.onetwentyone.common.compat.C;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.EntityMoveHelper;
import net.minecraft.util.math.MathHelper;

/** Swims in long curves, like a dolphin. */
public class SmoothSwimmingMoveControl extends EntityMoveHelper {
    private static final float TO_DEGREES = 180.0F / (float) Math.PI;
    private final int maxTurnX;
    private final int maxTurnY;
    private final float inWater;
    private final float outside;
    private final boolean rises;

    public SmoothSwimmingMoveControl(EntityLiving mob, int maxTurnX, int maxTurnY, float inWater, float outside, boolean rises) {
        super(mob);
        this.maxTurnX = maxTurnX;
        this.maxTurnY = maxTurnY;
        this.inWater = inWater;
        this.outside = outside;
        this.rises = rises;
    }

    @Override
    public void onUpdateMoveHelper() {
        if (this.rises && this.entity.isInWater()) {
            C.setDeltaMovement(this.entity, C.getDeltaMovement(this.entity).add(0.0D, 0.005D, 0.0D));
        }
        if (this.action != EntityMoveHelper.Action.MOVE_TO || this.entity.getNavigator().noPath()) {
            this.entity.setAIMoveSpeed(0.0F);
            this.entity.setMoveStrafing(0.0F);
            this.entity.setMoveVertical(0.0F);
            this.entity.setMoveForward(0.0F);
            return;
        }
        double x = this.posX - this.entity.posX;
        double y = this.posY - this.entity.posY;
        double z = this.posZ - this.entity.posZ;
        if (x * x + y * y + z * z < 2.5E-7D) {
            this.entity.setMoveForward(0.0F);
            return;
        }
        this.entity.rotationYaw = this.limitAngle(this.entity.rotationYaw, (float) MathHelper.atan2(z, x) * TO_DEGREES - 90.0F, this.maxTurnY);
        this.entity.renderYawOffset = this.entity.rotationYaw;
        this.entity.rotationYawHead = this.entity.rotationYaw;
        float speed = (float) (this.speed * this.entity.getEntityAttribute(SharedMonsterAttributes.MOVEMENT_SPEED).getAttributeValue());
        if (!this.entity.isInWater()) {
            this.entity.setAIMoveSpeed(speed * this.outside);
            return;
        }
        this.entity.setAIMoveSpeed(speed * this.inWater);
        double flat = Math.sqrt(x * x + z * z);
        if (Math.abs(y) > 1.0E-5D || flat > 1.0E-5D) {
            float down = MathHelper.wrapDegrees(-(float) MathHelper.atan2(y, flat) * TO_DEGREES);
            this.entity.rotationPitch = this.limitAngle(this.entity.rotationPitch, MathHelper.clamp(down, -this.maxTurnX, this.maxTurnX), 5.0F);
        }
        this.entity.moveForward = MathHelper.cos(this.entity.rotationPitch / TO_DEGREES) * speed;
        this.entity.moveVertical = -MathHelper.sin(this.entity.rotationPitch / TO_DEGREES) * speed;
    }
}
