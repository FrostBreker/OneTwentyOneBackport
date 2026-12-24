package fr.frostbreker.onetwentyone.mixin;

import fr.frostbreker.onetwentyone.mounts.client.SpearClient;
import net.minecraft.client.renderer.entity.model.AbstractZombieModel;
import net.minecraft.client.renderer.model.ModelHelper;
import net.minecraft.client.renderer.model.ModelRenderer;
import net.minecraft.entity.monster.MonsterEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** A zombie with a spear keeps its arms down. */
@Mixin(AbstractZombieModel.class)
public abstract class SpearZombieModelMixin {
    @Redirect(method = "setupAnim(Lnet/minecraft/entity/monster/MonsterEntity;FFFFF)V", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/renderer/model/ModelHelper;animateZombieArms(Lnet/minecraft/client/renderer/model/ModelRenderer;Lnet/minecraft/client/renderer/model/ModelRenderer;ZFF)V"))
    private void onetwentyone$holdSpear(ModelRenderer left, ModelRenderer right, boolean angry, float attack, float age,
                                        MonsterEntity mob, float walk, float speed, float time, float yaw, float pitch) {
        if (SpearClient.isStabbing(mob)) {
            ModelHelper.bobArms(right, left, age);
        } else {
            ModelHelper.animateZombieArms(left, right, angry, attack, age);
        }
    }
}
