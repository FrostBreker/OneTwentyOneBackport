package fr.frostbreker.onetwentyone.mixin;

import fr.frostbreker.onetwentyone.mounts.client.SpearAnimation;
import fr.frostbreker.onetwentyone.mounts.client.SpearClient;
import fr.frostbreker.onetwentyone.mounts.spear.SpearItem;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Monsters hold their spears like players, and every spear thrusts instead of hitting from above. */
@Mixin(HumanoidModel.class)
public abstract class SpearModelMixin<T extends LivingEntity> extends EntityModel<T> {
    @Shadow
    @Final
    public ModelPart body;
    @Shadow
    @Final
    public ModelPart rightArm;
    @Shadow
    @Final
    public ModelPart leftArm;
    @Shadow
    public HumanoidModel.ArmPose leftArmPose;
    @Shadow
    public HumanoidModel.ArmPose rightArmPose;

    @Inject(method = "setupAnim(Lnet/minecraft/world/entity/LivingEntity;FFFFF)V", at = @At("HEAD"))
    private void onetwentyone$holdSpear(T entity, float walk, float speed, float age, float yaw, float pitch, CallbackInfo info) {
        if (entity instanceof Mob) {
            this.rightArmPose = onetwentyone$pose(entity, HumanoidArm.RIGHT, this.rightArmPose);
            this.leftArmPose = onetwentyone$pose(entity, HumanoidArm.LEFT, this.leftArmPose);
        }
    }

    @Unique
    private static HumanoidModel.ArmPose onetwentyone$pose(LivingEntity entity, HumanoidArm side, HumanoidModel.ArmPose now) {
        if (SpearClient.itemOn(entity, side).getItem() instanceof SpearItem) {
            return SpearClient.POSE;
        }
        return now == SpearClient.POSE ? HumanoidModel.ArmPose.EMPTY : now;
    }

    @Inject(method = "setupAttackAnimation", at = @At("HEAD"), cancellable = true)
    private void onetwentyone$stab(T entity, float age, CallbackInfo info) {
        if (this.attackTime > 0.0F && SpearClient.isStabbing(entity)) {
            HumanoidArm side = entity.swingingArm == InteractionHand.MAIN_HAND ? entity.getMainArm() : entity.getMainArm().getOpposite();
            this.body.yRot = Mth.sin(Mth.sqrt(this.attackTime) * Mth.TWO_PI) * (side == HumanoidArm.LEFT ? -0.2F : 0.2F);
            this.rightArm.z = Mth.sin(this.body.yRot) * 5.0F;
            this.rightArm.x = -Mth.cos(this.body.yRot) * 5.0F;
            this.leftArm.z = -Mth.sin(this.body.yRot) * 5.0F;
            this.leftArm.x = Mth.cos(this.body.yRot) * 5.0F;
            SpearAnimation.stabArm((HumanoidModel<?>) (Object) this, side, this.attackTime);
            info.cancel();
        }
    }
}
