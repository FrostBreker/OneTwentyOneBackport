package fr.frostbreker.onetwentyone.mixin;

import fr.frostbreker.onetwentyone.spring.ClimateAnimal;
import net.minecraft.entity.AgeableEntity;
import net.minecraft.entity.passive.CowEntity;
import net.minecraft.world.server.ServerWorld;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(CowEntity.class)
public abstract class CowMixin {
    @Inject(method = "getBreedOffspring(Lnet/minecraft/world/server/ServerWorld;Lnet/minecraft/entity/AgeableEntity;)Lnet/minecraft/entity/passive/CowEntity;", at = @At("RETURN"))
    private void onetwentyone$inherit(ServerWorld level, AgeableEntity other, CallbackInfoReturnable<CowEntity> info) {
        ClimateAnimal.inherit(info.getReturnValue(), (CowEntity) (Object) this, other, level.random);
    }
}
