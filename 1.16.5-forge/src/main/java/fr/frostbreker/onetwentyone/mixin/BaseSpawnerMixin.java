package fr.frostbreker.onetwentyone.mixin;

import fr.frostbreker.onetwentyone.rule.WorldRules;
import net.minecraft.world.World;
import net.minecraft.world.server.ServerWorld;
import net.minecraft.world.spawner.AbstractSpawner;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AbstractSpawner.class)
public abstract class BaseSpawnerMixin {
    @Shadow
    public abstract World getLevel();

    @Inject(method = "tick", at = @At("HEAD"), cancellable = true)
    private void onetwentyone$spawnerRule(CallbackInfo info) {
        if (this.getLevel() instanceof ServerWorld level && !WorldRules.allows(level, WorldRules.SPAWNERS)) {
            info.cancel();
        }
    }
}
