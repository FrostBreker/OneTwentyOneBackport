package fr.frostbreker.onetwentyone.compat.ai;

import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.ai.EntityLookHelper;
import net.minecraft.util.math.MathHelper;

/** The head of a swimmer turns only a little: the body follows. The game would also level the swimmer at each tick. */
public class SwimmingLook extends EntityLookHelper {
    private static final float BODY_TURN = 4.0F;
    private final EntityLiving mob;
    private final int maxTurn;

    public SwimmingLook(EntityLiving mob, int maxTurn) {
        super(mob);
        this.mob = mob;
        this.maxTurn = maxTurn;
    }

    @Override
    public void onUpdateLook() {
        float pitch = this.mob.rotationPitch;
        boolean looking = this.getIsLooking();
        super.onUpdateLook();
        if (!looking) {
            this.mob.rotationPitch = this.mob.getNavigator().noPath() ? pitch - MathHelper.clamp(pitch, -5.0F, 5.0F) : pitch;
        }
        float turn = MathHelper.wrapDegrees(this.mob.rotationYawHead - this.mob.renderYawOffset);
        if (turn < -this.maxTurn) {
            this.mob.renderYawOffset -= BODY_TURN;
        } else if (turn > this.maxTurn) {
            this.mob.renderYawOffset += BODY_TURN;
        }
    }
}
