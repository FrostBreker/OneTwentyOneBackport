package fr.frostbreker.onetwentyone.mixin;

import fr.frostbreker.onetwentyone.spring.ClimateAnimal;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.animal.Pig;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Pig.class)
public abstract class PigMixin {
    @Inject(method = "getBreedOffspring(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/entity/AgeableMob;)Lnet/minecraft/world/entity/animal/Pig;", at = @At("RETURN"))
    private void onetwentyone$inherit(ServerLevel level, AgeableMob other, CallbackInfoReturnable<Pig> info) {
        ClimateAnimal.inherit(info.getReturnValue(), (Pig) (Object) this, other, level.random);
    }
}
