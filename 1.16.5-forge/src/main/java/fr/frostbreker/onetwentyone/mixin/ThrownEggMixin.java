package fr.frostbreker.onetwentyone.mixin;

import fr.frostbreker.onetwentyone.spring.ClimateAnimal;
import fr.frostbreker.onetwentyone.spring.SpringToLife;
import net.minecraft.entity.Entity;
import net.minecraft.entity.passive.ChickenEntity;
import net.minecraft.entity.projectile.EggEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

/** The chick has the climate of its egg. */
@Mixin(EggEntity.class)
public abstract class ThrownEggMixin {
    @ModifyArg(method = "onHit", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/World;addFreshEntity(Lnet/minecraft/entity/Entity;)Z"))
    private Entity onetwentyone$hatch(Entity chick) {
        if (chick instanceof ChickenEntity chicken) {
            ClimateAnimal.set(chicken, SpringToLife.climateOfEgg(((EggEntity) (Object) this).getItem()));
        }
        return chick;
    }
}
