package fr.frostbreker.onetwentyone.mixin;

import fr.frostbreker.onetwentyone.mounts.JockeyGroup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.monster.Drowned;
import net.minecraft.world.level.ServerLevelAccessor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Half of the drowned with a trident ride a zombie nautilus. */
@Mixin(Drowned.class)
public abstract class DrownedMixin {
    @Inject(method = "finalizeSpawn", at = @At("RETURN"))
    private void onetwentyone$mount(ServerLevelAccessor level, DifficultyInstance difficulty, MobSpawnType reason, SpawnGroupData data, CompoundTag tag,
                                    CallbackInfoReturnable<SpawnGroupData> info) {
        JockeyGroup.mountDrowned((Drowned) (Object) this, level, difficulty, reason);
    }
}
