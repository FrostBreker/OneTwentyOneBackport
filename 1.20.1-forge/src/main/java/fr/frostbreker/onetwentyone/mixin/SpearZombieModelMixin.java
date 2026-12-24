package fr.frostbreker.onetwentyone.mixin;

import fr.frostbreker.onetwentyone.mounts.client.SpearClient;
import net.minecraft.client.model.AbstractZombieModel;
import net.minecraft.client.model.AnimationUtils;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.world.entity.monster.Monster;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** A zombie with a spear keeps its arms down. */
@Mixin(AbstractZombieModel.class)
public abstract class SpearZombieModelMixin {
    @Redirect(method = "setupAnim(Lnet/minecraft/world/entity/monster/Monster;FFFFF)V", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/model/AnimationUtils;animateZombieArms(Lnet/minecraft/client/model/geom/ModelPart;Lnet/minecraft/client/model/geom/ModelPart;ZFF)V"))
    private void onetwentyone$holdSpear(ModelPart left, ModelPart right, boolean angry, float attack, float age,
                                        Monster mob, float walk, float speed, float time, float yaw, float pitch) {
        if (SpearClient.isStabbing(mob)) {
            AnimationUtils.bobArms(right, left, age);
        } else {
            AnimationUtils.animateZombieArms(left, right, angry, attack, age);
        }
    }
}
