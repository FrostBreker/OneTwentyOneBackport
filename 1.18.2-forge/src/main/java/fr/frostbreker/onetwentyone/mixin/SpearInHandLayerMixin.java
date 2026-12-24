package fr.frostbreker.onetwentyone.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import fr.frostbreker.onetwentyone.mounts.client.SpearAnimation;
import fr.frostbreker.onetwentyone.mounts.client.SpearClient;
import fr.frostbreker.onetwentyone.mounts.spear.SpearItem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.block.model.ItemTransforms;
import net.minecraft.client.renderer.entity.layers.ItemInHandLayer;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** The spear itself moves in the hand. */
@Mixin(ItemInHandLayer.class)
public abstract class SpearInHandLayerMixin {
    @Inject(method = "renderArmWithItem", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/ItemInHandRenderer;renderItem(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/client/renderer/block/model/ItemTransforms$TransformType;ZLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V"))
    private void onetwentyone$moveSpear(LivingEntity entity, ItemStack item, ItemTransforms.TransformType context, HumanoidArm side, PoseStack stack, MultiBufferSource buffers, int light, CallbackInfo info) {
        float attack = entity.getAttackAnim(Minecraft.getInstance().getFrameTime());
        if (attack > 0.0F && entity.getMainArm() == side && SpearClient.isStabbing(entity)) {
            SpearAnimation.moveStabbingItem(stack, attack);
        }
        if (item.getItem() instanceof SpearItem spear && SpearClient.isCharging(entity, side)) {
            SpearAnimation.moveChargingItem(stack, entity, spear, side, attack);
        }
    }
}
