package fr.frostbreker.onetwentyone.mixin;

import com.mojang.blaze3d.matrix.MatrixStack;
import fr.frostbreker.onetwentyone.mounts.client.SpearAnimation;
import fr.frostbreker.onetwentyone.mounts.client.SpearClient;
import fr.frostbreker.onetwentyone.mounts.spear.SpearItem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.IRenderTypeBuffer;
import net.minecraft.client.renderer.entity.layers.HeldItemLayer;
import net.minecraft.client.renderer.model.ItemCameraTransforms;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.HandSide;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** The spear itself moves in the hand. */
@Mixin(HeldItemLayer.class)
public abstract class SpearInHandLayerMixin {
    @Inject(method = "renderArmWithItem", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/FirstPersonRenderer;renderItem(Lnet/minecraft/entity/LivingEntity;Lnet/minecraft/item/ItemStack;Lnet/minecraft/client/renderer/model/ItemCameraTransforms$TransformType;ZLcom/mojang/blaze3d/matrix/MatrixStack;Lnet/minecraft/client/renderer/IRenderTypeBuffer;I)V"))
    private void onetwentyone$moveSpear(LivingEntity entity, ItemStack item, ItemCameraTransforms.TransformType context, HandSide side, MatrixStack stack, IRenderTypeBuffer buffers, int light, CallbackInfo info) {
        float attack = entity.getAttackAnim(Minecraft.getInstance().getFrameTime());
        if (attack > 0.0F && entity.getMainArm() == side && SpearClient.isStabbing(entity)) {
            SpearAnimation.moveStabbingItem(stack, attack);
        }
        if (item.getItem() instanceof SpearItem spear && SpearClient.isCharging(entity, side)) {
            SpearAnimation.moveChargingItem(stack, entity, spear, side, attack);
        }
    }
}
