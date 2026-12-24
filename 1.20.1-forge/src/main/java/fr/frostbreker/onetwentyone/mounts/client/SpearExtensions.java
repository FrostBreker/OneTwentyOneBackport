package fr.frostbreker.onetwentyone.mounts.client;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;

/** How the hands hold a spear. */
public class SpearExtensions implements IClientItemExtensions {
    @Override
    public HumanoidModel.ArmPose getArmPose(LivingEntity entity, InteractionHand hand, ItemStack stack) {
        return SpearClient.POSE;
    }

    @Override
    public boolean applyForgeHandTransform(PoseStack pose, LocalPlayer player, HumanoidArm arm, ItemStack stack, float partialTick, float equip, float swing) {
        int way = arm == HumanoidArm.RIGHT ? 1 : -1;
        if (SpearClient.isCharging(player, arm)) {
            pose.translate(way * 0.56F, -0.52F, -0.72F);
            SpearAnimation.charge(pose, player, stack, arm);
        } else {
            pose.translate(way * 0.56F, -0.52F + equip * -0.6F, -0.72F);
            SpearAnimation.stab(pose, arm, swing);
        }
        return true;
    }
}
