package fr.frostbreker.onetwentyone.mixin;

import fr.frostbreker.onetwentyone.spring.ClimateAnimal;
import fr.frostbreker.onetwentyone.spring.SpringToLife;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.animal.Chicken;
import net.minecraft.world.level.ItemLike;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Chicken.class)
public abstract class ChickenMixin {
    @Inject(method = "getBreedOffspring(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/entity/AgeableMob;)Lnet/minecraft/world/entity/animal/Chicken;", at = @At("RETURN"))
    private void onetwentyone$inherit(ServerLevel level, AgeableMob other, CallbackInfoReturnable<Chicken> info) {
        ClimateAnimal.inherit(info.getReturnValue(), (Chicken) (Object) this, other, level.random);
    }

    @ModifyArg(method = "aiStep", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/entity/animal/Chicken;spawnAtLocation(Lnet/minecraft/world/level/ItemLike;)Lnet/minecraft/world/entity/item/ItemEntity;"))
    private ItemLike onetwentyone$layEgg(ItemLike egg) {
        return SpringToLife.egg(ClimateAnimal.get((Chicken) (Object) this), egg);
    }
}
