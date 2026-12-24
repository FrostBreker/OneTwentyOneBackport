package fr.frostbreker.onetwentyone.mixin;

import fr.frostbreker.onetwentyone.spring.ClimateAnimal;
import net.minecraft.entity.AgeableEntity;
import net.minecraft.entity.passive.PigEntity;
import net.minecraft.world.server.ServerWorld;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(PigEntity.class)
public abstract class PigMixin {
    @Inject(method = "getBreedOffspring(Lnet/minecraft/world/server/ServerWorld;Lnet/minecraft/entity/AgeableEntity;)Lnet/minecraft/entity/passive/PigEntity;", at = @At("RETURN"))
    private void onetwentyone$inherit(ServerWorld level, AgeableEntity other, CallbackInfoReturnable<PigEntity> info) {
        ClimateAnimal.inherit(info.getReturnValue(), (PigEntity) (Object) this, other, level.random);
    }
}
