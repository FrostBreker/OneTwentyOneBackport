package fr.frostbreker.onetwentyone.mounts.client;

import com.github.bsideup.jabel.Desugar;
import com.mojang.blaze3d.matrix.MatrixStack;
import fr.frostbreker.onetwentyone.client.Poses;
import fr.frostbreker.onetwentyone.mounts.spear.SpearItem;
import fr.frostbreker.onetwentyone.util.Later;
import net.minecraft.client.renderer.entity.model.BipedModel;
import net.minecraft.client.renderer.model.ModelRenderer;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.HandSide;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.vector.Vector3f;

/** The moves of an arm that holds a spear, seen by its owner and by the others. */
public final class SpearAnimation {
    private SpearAnimation() {
    }

    /** The place of the spear in a charge: it goes down, shakes when it gets tired, then goes back up. */
    @Desugar
    private record Pose(float raise, float raiseStart, float raiseMiddle, float raiseEnd, float sway, float lower, float raiseBack, float shake, float slow, float fast) {
        private static Pose of(SpearItem.Charge charge, float time) {
            int delay = charge.delay();
            int dismount = charge.dismount().ticks() + delay;
            int knockback = charge.knockback().ticks() + delay;
            int damage = charge.damage().ticks() + delay;
            float raise = progress(time, 0.0F, delay);
            float sway = progress(time, dismount - 20, knockback - 40);
            float lower = outCubic(inOutElastic(progress(time - 20.0F, knockback - 40, knockback)));
            float raiseBack = progress(time, damage - 5, damage);
            float shake = 2.0F * MathHelper.sqrt(1.0F - Later.square(sway - 1.0F)) - 2.0F * (1.0F - MathHelper.sqrt(1.0F - raiseBack * raiseBack));
            return new Pose(raise, progress(raise, 0.0F, 0.5F), progress(raise, 0.5F, 0.8F), progress(raise, 0.8F, 1.0F), sway, lower, raiseBack, shake,
                    MathHelper.sin(time * 19.0F * Later.DEG_TO_RAD) * shake, MathHelper.sin(time * 30.0F * Later.DEG_TO_RAD) * shake);
        }
    }

    // ---- others ----

    public static void poseArm(BipedModel<?> model, LivingEntity entity, HandSide side) {
        boolean right = side == HandSide.RIGHT;
        ModelRenderer arm = right ? model.rightArm : model.leftArm;
        int way = right ? 1 : -1;
        arm.yRot = -0.1F * way + model.head.yRot;
        arm.xRot = -Later.HALF_PI + model.head.xRot + 0.8F;
        if (entity.isFallFlying() || model.swimAmount > 0.0F) {
            arm.xRot -= 0.9599311F;
        }
        arm.yRot = MathHelper.clamp(arm.yRot, -60.0F * Later.DEG_TO_RAD, 60.0F * Later.DEG_TO_RAD);
        arm.xRot = MathHelper.clamp(arm.xRot, -120.0F * Later.DEG_TO_RAD, 30.0F * Later.DEG_TO_RAD);
        if (SpearClient.isCharging(entity, side) && entity.getUseItem().getItem() instanceof SpearItem spear) {
            Pose pose = Pose.of(spear.getCharge(), SpearClient.chargeTime(entity));
            arm.yRot -= way * pose.fast * Later.DEG_TO_RAD * pose.shake;
            arm.zRot -= way * pose.slow * Later.DEG_TO_RAD * pose.shake * 0.5F;
            arm.xRot += Later.DEG_TO_RAD * (-40.0F * pose.raiseStart + 30.0F * pose.raiseMiddle - 20.0F * pose.raiseEnd + 20.0F * pose.lower + 10.0F * pose.raiseBack
                    + 0.6F * pose.slow * pose.shake);
        }
    }

    public static void stabArm(BipedModel<?> model, HandSide side, float attack) {
        ModelRenderer arm = side == HandSide.RIGHT ? model.rightArm : model.leftArm;
        float ready = inOutSine(progress(attack, 0.0F, 0.05F));
        float thrust = Later.square(progress(attack, 0.05F, 0.2F));
        float back = inOutExpo(progress(attack, 0.4F, 1.0F));
        arm.xRot += (90.0F * ready - 120.0F * thrust + 30.0F * back) * Later.DEG_TO_RAD;
    }

    public static void moveStabbingItem(MatrixStack stack, float attack) {
        float thrust = Later.square(progress(attack, 0.05F, 0.2F));
        float back = inOutExpo(progress(attack, 0.4F, 1.0F));
        Poses.rotateAround(stack, Vector3f.XN.rotationDegrees(70.0F * (thrust - back)), 0.0F, -0.125F, 0.125F);
        stack.translate(0.0F, SpearItem.FORWARD_MOVEMENT * (thrust - back), 0.0F);
    }

    public static void moveChargingItem(MatrixStack stack, LivingEntity entity, SpearItem spear, HandSide side, float attack) {
        float thrust = Later.square(progress(attack, 0.05F, 0.2F));
        float back = inOutExpo(progress(attack, 0.4F, 1.0F));
        Pose pose = Pose.of(spear.getCharge(), SpearClient.chargeTime(entity));
        int way = side == HandSide.RIGHT ? 1 : -1;
        float raised = 1.0F - outBack(1.0F - pose.raise);
        float shock = shock(SpearClient.ticksSinceHit(entity));
        stack.translate(0.0D, -shock * 0.4D, -SpearItem.FORWARD_MOVEMENT * (raised - pose.raiseBack) + shock);
        Poses.rotateAround(stack, Vector3f.XN.rotationDegrees(70.0F * (pose.raise - pose.raiseBack) - 40.0F * (thrust - back)), 0.0F, -0.03125F, 0.125F);
        Poses.rotateAround(stack, Vector3f.YP.rotationDegrees(way * 90 * (pose.raise - pose.sway + 3.0F * back + thrust)), 0.0F, 0.0F, 0.125F);
    }

    // ---- first person ----

    public static void charge(MatrixStack stack, LivingEntity entity, ItemStack item, HandSide side) {
        if (!(item.getItem() instanceof SpearItem spear)) {
            return;
        }
        Pose pose = Pose.of(spear.getCharge(), SpearClient.chargeTime(entity));
        int way = side == HandSide.RIGHT ? 1 : -1;
        stack.translate(way * (pose.raise * 0.15F + pose.raiseEnd * -0.05F + pose.sway * -0.1F + pose.slow * 0.005F),
                pose.raise * -0.075F + pose.raiseMiddle * 0.075F + pose.fast * 0.01F,
                pose.raiseStart * 0.05F + pose.raiseEnd * -0.05F + pose.slow * 0.005F);
        Poses.rotateAround(stack, Vector3f.XP.rotationDegrees(-65.0F * inOutBack(pose.raise) - 35.0F * pose.lower + 100.0F * pose.raiseBack - 0.5F * pose.fast), 0.0F, 0.1F, 0.0F);
        Poses.rotateAround(stack, Vector3f.YN.rotationDegrees(way * (-90.0F * progress(pose.raise, 0.5F, 0.55F) + 90.0F * pose.sway + 2.0F * pose.slow)), way * 0.15F, 0.0F, 0.0F);
        stack.translate(0.0F, -shock(SpearClient.ticksSinceHit(entity)), 0.0F);
    }

    public static void stab(MatrixStack stack, HandSide side, float attack) {
        int way = side == HandSide.RIGHT ? 1 : -1;
        float ready = inOutSine(progress(attack, 0.0F, 0.05F));
        float thrust = outBack(progress(attack, 0.05F, 0.2F));
        float back = inOutExpo(progress(attack, 0.4F, 1.0F));
        stack.translate(way * 0.1F * (ready - thrust), -0.075F * (ready - back), 0.65F * (ready - thrust));
        stack.mulPose(Vector3f.XP.rotationDegrees(-70.0F * (ready - back)));
        stack.translate(0.0F, 0.0F, -0.25F * (back - thrust));
    }

    // ---- curves ----

    private static float progress(float value, float from, float to) {
        return MathHelper.clamp((float) MathHelper.inverseLerp(value, from, to), 0.0F, 1.0F);
    }

    private static float shock(float ticks) {
        float back = progress(ticks, 1.0F, 3.0F);
        return 0.4F * (1.0F - Later.square(Later.square(1.0F - back)) - inOutSine(progress(ticks, 3.0F, 10.0F)));
    }

    private static float inOutSine(float x) {
        return -(MathHelper.cos((float) Math.PI * x) - 1.0F) / 2.0F;
    }

    private static float inOutExpo(float x) {
        if (x <= 0.0F || x >= 1.0F) {
            return x <= 0.0F ? 0.0F : 1.0F;
        }
        return (float) (x < 0.5F ? Math.pow(2.0D, 20.0D * x - 10.0D) / 2.0D : (2.0D - Math.pow(2.0D, -20.0D * x + 10.0D)) / 2.0D);
    }

    private static float inOutElastic(float x) {
        if (x <= 0.0F || x >= 1.0F) {
            return x <= 0.0F ? 0.0F : 1.0F;
        }
        double wave = Math.sin((20.0D * x - 11.125D) * Math.PI * 4.0D / 9.0D);
        return (float) (x < 0.5F ? -(Math.pow(2.0D, 20.0D * x - 10.0D) * wave) / 2.0D : Math.pow(2.0D, -20.0D * x + 10.0D) * wave / 2.0D + 1.0D);
    }

    private static float inOutBack(float x) {
        float over = 2.5949094F;
        if (x < 0.5F) {
            return 4.0F * x * x * ((over + 1.0F) * 2.0F * x - over) / 2.0F;
        }
        float y = 2.0F * x - 2.0F;
        return (y * y * ((over + 1.0F) * y + over) + 2.0F) / 2.0F;
    }

    private static float outBack(float x) {
        return 1.0F + 2.70158F * (x - 1.0F) * (x - 1.0F) * (x - 1.0F) + 1.70158F * Later.square(x - 1.0F);
    }

    private static float outCubic(float x) {
        return 1.0F - (1.0F - x) * (1.0F - x) * (1.0F - x);
    }
}
