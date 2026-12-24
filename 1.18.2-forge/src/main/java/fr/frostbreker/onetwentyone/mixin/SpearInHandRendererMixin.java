package fr.frostbreker.onetwentyone.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import fr.frostbreker.onetwentyone.mounts.client.SpearAnimation;
import fr.frostbreker.onetwentyone.mounts.client.SpearClient;
import fr.frostbreker.onetwentyone.mounts.spear.SpearItem;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.ItemInHandRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.block.model.ItemTransforms;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** A spear stays up after a blow. */
@Mixin(ItemInHandRenderer.class)
public abstract class SpearInHandRendererMixin {
    @Redirect(method = "tick", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/LocalPlayer;getAttackStrengthScale(F)F"))
    private float onetwentyone$keepUp(LocalPlayer player, float partialTick) {
        return player.getMainHandItem().getItem() instanceof SpearItem ? SpearClient.swapScale(player) : player.getAttackStrengthScale(partialTick);
    }

    @Shadow
    public abstract void renderItem(LivingEntity entity, ItemStack stack, ItemTransforms.TransformType type, boolean left, PoseStack pose, MultiBufferSource buffers, int light);

    @Inject(method = "renderArmWithItem", at = @At("HEAD"), cancellable = true)
    private void onetwentyone$holdSpear(AbstractClientPlayer player, float partialTick, float pitch, InteractionHand hand, float swing, ItemStack stack, float equip,
                                        PoseStack pose, MultiBufferSource buffers, int light, CallbackInfo info) {
        if (!(stack.getItem() instanceof SpearItem) || player.isScoping()) {
            return;
        }
        info.cancel();
        HumanoidArm arm = hand == InteractionHand.MAIN_HAND ? player.getMainArm() : player.getMainArm().getOpposite();
        boolean right = arm == HumanoidArm.RIGHT;
        boolean charging = SpearClient.isCharging(player, arm);
        pose.pushPose();
        pose.translate(right ? 0.56D : -0.56D, charging ? -0.52D : -0.52D - equip * 0.6D, -0.72D);
        if (charging) {
            SpearAnimation.charge(pose, player, stack, arm);
        } else {
            SpearAnimation.stab(pose, arm, swing);
        }
        this.renderItem(player, stack, right ? ItemTransforms.TransformType.FIRST_PERSON_RIGHT_HAND : ItemTransforms.TransformType.FIRST_PERSON_LEFT_HAND, !right, pose, buffers, light);
        pose.popPose();
    }
}
