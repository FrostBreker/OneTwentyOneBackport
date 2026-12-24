package fr.frostbreker.onetwentyone.mixin;

import fr.frostbreker.onetwentyone.spring.Climate;
import fr.frostbreker.onetwentyone.spring.ClimateAnimal;
import net.minecraft.entity.Entity;
import net.minecraft.entity.passive.AnimalEntity;
import net.minecraft.nbt.CompoundNBT;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Keeps the climate of the farm animals. */
@Mixin(AnimalEntity.class)
public abstract class AnimalMixin implements ClimateAnimal {
    @Unique
    private Climate onetwentyone$climate;

    @Override
    public Climate onetwentyone$getClimate() {
        return this.onetwentyone$climate;
    }

    @Override
    public void onetwentyone$setClimate(Climate climate) {
        this.onetwentyone$climate = climate;
    }

    @Inject(method = "addAdditionalSaveData", at = @At("TAIL"))
    private void onetwentyone$saveClimate(CompoundNBT tag, CallbackInfo info) {
        if (ClimateAnimal.isFarmAnimal((Entity) (Object) this)) {
            tag.putString("variant", "minecraft:" + ClimateAnimal.get((Entity) (Object) this).id());
        }
    }

    @Inject(method = "readAdditionalSaveData", at = @At("TAIL"))
    private void onetwentyone$loadClimate(CompoundNBT tag, CallbackInfo info) {
        if (ClimateAnimal.isFarmAnimal((Entity) (Object) this)) {
            ClimateAnimal.set((AnimalEntity) (Object) this, Climate.byName(tag.getString("variant")));
        }
    }
}
