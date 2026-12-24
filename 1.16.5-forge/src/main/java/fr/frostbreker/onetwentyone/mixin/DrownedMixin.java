package fr.frostbreker.onetwentyone.mixin;

import fr.frostbreker.onetwentyone.mounts.JockeyGroup;
import net.minecraft.entity.ILivingEntityData;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.monster.DrownedEntity;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.IServerWorld;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Half of the drowned with a trident ride a zombie nautilus. */
@Mixin(DrownedEntity.class)
public abstract class DrownedMixin {
    @Inject(method = "finalizeSpawn", at = @At("RETURN"))
    private void onetwentyone$mount(IServerWorld level, DifficultyInstance difficulty, SpawnReason reason, ILivingEntityData data, CompoundNBT tag,
                                    CallbackInfoReturnable<ILivingEntityData> info) {
        JockeyGroup.mountDrowned((DrownedEntity) (Object) this, level, difficulty, reason);
    }
}
