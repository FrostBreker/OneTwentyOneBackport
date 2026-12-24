package fr.frostbreker.onetwentyone.mixin;

import fr.frostbreker.onetwentyone.rule.WorldRules;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.BaseSpawner;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(BaseSpawner.class)
public abstract class BaseSpawnerMixin {
    @Inject(method = "serverTick", at = @At("HEAD"), cancellable = true)
    private void onetwentyone$spawnerRule(ServerLevel level, BlockPos pos, CallbackInfo info) {
        if (!WorldRules.allows(level, WorldRules.SPAWNERS)) {
            info.cancel();
        }
    }
}
