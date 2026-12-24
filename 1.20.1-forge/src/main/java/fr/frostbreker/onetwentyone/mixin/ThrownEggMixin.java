package fr.frostbreker.onetwentyone.mixin;

import fr.frostbreker.onetwentyone.spring.ClimateAnimal;
import fr.frostbreker.onetwentyone.spring.SpringToLife;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.animal.Chicken;
import net.minecraft.world.entity.projectile.ThrownEgg;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

/** The chick has the climate of its egg. */
@Mixin(ThrownEgg.class)
public abstract class ThrownEggMixin {
    @ModifyArg(method = "onHit", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/Level;addFreshEntity(Lnet/minecraft/world/entity/Entity;)Z"))
    private Entity onetwentyone$hatch(Entity chick) {
        if (chick instanceof Chicken chicken) {
            ClimateAnimal.set(chicken, SpringToLife.climateOfEgg(((ThrownEgg) (Object) this).getItem()));
        }
        return chick;
    }
}
