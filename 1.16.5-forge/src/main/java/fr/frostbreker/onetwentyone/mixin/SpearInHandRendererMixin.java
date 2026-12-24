package fr.frostbreker.onetwentyone.mixin;

import com.mojang.blaze3d.matrix.MatrixStack;
import fr.frostbreker.onetwentyone.mounts.client.SpearAnimation;
import fr.frostbreker.onetwentyone.mounts.client.SpearClient;
import fr.frostbreker.onetwentyone.mounts.spear.SpearItem;
import net.minecraft.client.entity.player.AbstractClientPlayerEntity;
import net.minecraft.client.entity.player.ClientPlayerEntity;
import net.minecraft.client.renderer.FirstPersonRenderer;
import net.minecraft.client.renderer.IRenderTypeBuffer;
import net.minecraft.client.renderer.model.ItemCameraTransforms;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Hand;
import net.minecraft.util.HandSide;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** A spear stays up after a blow. */
@Mixin(FirstPersonRenderer.class)
public abstract class SpearInHandRendererMixin {
    @Redirect(method = "tick", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/entity/player/ClientPlayerEntity;getAttackStrengthScale(F)F"))
    private float onetwentyone$keepUp(ClientPlayerEntity player, float partialTick) {
        return player.getMainHandItem().getItem() instanceof SpearItem ? SpearClient.swapScale(player) : player.getAttackStrengthScale(partialTick);
    }

    @Shadow
    public abstract void renderItem(LivingEntity entity, ItemStack stack, ItemCameraTransforms.TransformType type, boolean left, MatrixStack pose, IRenderTypeBuffer buffers, int light);

    @Inject(method = "renderArmWithItem", at = @At("HEAD"), cancellable = true)
    private void onetwentyone$holdSpear(AbstractClientPlayerEntity player, float partialTick, float pitch, Hand hand, float swing, ItemStack stack, float equip,
                                        MatrixStack pose, IRenderTypeBuffer buffers, int light, CallbackInfo info) {
        if (!(stack.getItem() instanceof SpearItem) || false) {
            return;
        }
        info.cancel();
        HandSide arm = hand == Hand.MAIN_HAND ? player.getMainArm() : player.getMainArm().getOpposite();
        boolean right = arm == HandSide.RIGHT;
        boolean charging = SpearClient.isCharging(player, arm);
        pose.pushPose();
        pose.translate(right ? 0.56D : -0.56D, charging ? -0.52D : -0.52D - equip * 0.6D, -0.72D);
        if (charging) {
            SpearAnimation.charge(pose, player, stack, arm);
        } else {
            SpearAnimation.stab(pose, arm, swing);
        }
        this.renderItem(player, stack, right ? ItemCameraTransforms.TransformType.FIRST_PERSON_RIGHT_HAND : ItemCameraTransforms.TransformType.FIRST_PERSON_LEFT_HAND, !right, pose, buffers, light);
        pose.popPose();
    }
}
