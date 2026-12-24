package fr.frostbreker.onetwentyone.mixin;

import fr.frostbreker.onetwentyone.spring.ClimateAnimal;
import fr.frostbreker.onetwentyone.spring.SpringToLife;
import net.minecraft.entity.AgeableEntity;
import net.minecraft.entity.passive.ChickenEntity;
import net.minecraft.util.IItemProvider;
import net.minecraft.world.server.ServerWorld;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ChickenEntity.class)
public abstract class ChickenMixin {
    @Inject(method = "getBreedOffspring(Lnet/minecraft/world/server/ServerWorld;Lnet/minecraft/entity/AgeableEntity;)Lnet/minecraft/entity/passive/ChickenEntity;", at = @At("RETURN"))
    private void onetwentyone$inherit(ServerWorld level, AgeableEntity other, CallbackInfoReturnable<ChickenEntity> info) {
        ClimateAnimal.inherit(info.getReturnValue(), (ChickenEntity) (Object) this, other, level.random);
    }

    @ModifyArg(method = "aiStep", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/entity/passive/ChickenEntity;spawnAtLocation(Lnet/minecraft/util/IItemProvider;)Lnet/minecraft/entity/item/ItemEntity;"))
    private IItemProvider onetwentyone$layEgg(IItemProvider egg) {
        return SpringToLife.egg(ClimateAnimal.get((ChickenEntity) (Object) this), egg);
    }
}
