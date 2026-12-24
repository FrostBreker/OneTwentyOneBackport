package fr.frostbreker.onetwentyone.mixin;

import fr.frostbreker.onetwentyone.mounts.client.SpearAnimation;
import fr.frostbreker.onetwentyone.mounts.client.SpearClient;
import fr.frostbreker.onetwentyone.mounts.spear.SpearItem;
import fr.frostbreker.onetwentyone.util.Later;
import net.minecraft.client.renderer.entity.model.BipedModel;
import net.minecraft.client.renderer.entity.model.EntityModel;
import net.minecraft.client.renderer.model.ModelRenderer;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.Hand;
import net.minecraft.util.HandSide;
import net.minecraft.util.math.MathHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Monsters hold their spears like players, and every spear thrusts instead of hitting from above. */
@Mixin(BipedModel.class)
public abstract class SpearModelMixin<T extends LivingEntity> extends EntityModel<T> {
    @Shadow
    public ModelRenderer body;
    @Shadow
    public ModelRenderer rightArm;
    @Shadow
    public ModelRenderer leftArm;
    @Inject(method = "poseRightArm", at = @At("TAIL"))
    private void onetwentyone$holdRight(T entity, CallbackInfo info) {
        this.onetwentyone$hold(entity, HandSide.RIGHT);
    }

    @Inject(method = "poseLeftArm", at = @At("TAIL"))
    private void onetwentyone$holdLeft(T entity, CallbackInfo info) {
        this.onetwentyone$hold(entity, HandSide.LEFT);
    }

    @Unique
    private void onetwentyone$hold(LivingEntity entity, HandSide side) {
        if (SpearClient.itemOn(entity, side).getItem() instanceof SpearItem) {
            SpearAnimation.poseArm((BipedModel<?>) (Object) this, entity, side);
        }
    }

    @Inject(method = "setupAttackAnimation", at = @At("HEAD"), cancellable = true)
    private void onetwentyone$stab(T entity, float age, CallbackInfo info) {
        if (this.attackTime > 0.0F && SpearClient.isStabbing(entity)) {
            HandSide side = entity.swingingArm == Hand.MAIN_HAND ? entity.getMainArm() : entity.getMainArm().getOpposite();
            this.body.yRot = MathHelper.sin(MathHelper.sqrt(this.attackTime) * Later.TWO_PI) * (side == HandSide.LEFT ? -0.2F : 0.2F);
            this.rightArm.z = MathHelper.sin(this.body.yRot) * 5.0F;
            this.rightArm.x = -MathHelper.cos(this.body.yRot) * 5.0F;
            this.leftArm.z = -MathHelper.sin(this.body.yRot) * 5.0F;
            this.leftArm.x = MathHelper.cos(this.body.yRot) * 5.0F;
            SpearAnimation.stabArm((BipedModel<?>) (Object) this, side, this.attackTime);
            info.cancel();
        }
    }
}
