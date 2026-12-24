package fr.frostbreker.onetwentyone.mixin;

import fr.frostbreker.onetwentyone.rule.WorldRules;
import net.minecraft.world.server.ServerChunkProvider;
import net.minecraft.world.server.ServerWorld;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerChunkProvider.class)
public abstract class ServerChunkCacheMixin {
    @Shadow
    @Final
    ServerWorld level;
    @Shadow
    private boolean spawnEnemies;

    @Unique
    private boolean onetwentyone$usual;

    /** The chunks are ticked in a lambda, so the field itself changes for the time of the call. */
    @Inject(method = "tickChunks", at = @At("HEAD"))
    private void onetwentyone$startMonsterRule(CallbackInfo callback) {
        this.onetwentyone$usual = this.spawnEnemies;
        this.spawnEnemies &= WorldRules.allows(this.level, WorldRules.SPAWN_MONSTERS);
    }

    @Inject(method = "tickChunks", at = @At("RETURN"))
    private void onetwentyone$endMonsterRule(CallbackInfo callback) {
        this.spawnEnemies = this.onetwentyone$usual;
    }
}
