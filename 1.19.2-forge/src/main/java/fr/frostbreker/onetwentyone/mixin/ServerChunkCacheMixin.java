package fr.frostbreker.onetwentyone.mixin;

import fr.frostbreker.onetwentyone.rule.WorldRules;
import net.minecraft.server.level.ServerChunkCache;
import net.minecraft.server.level.ServerLevel;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(ServerChunkCache.class)
public abstract class ServerChunkCacheMixin {
    @Shadow
    @Final
    ServerLevel level;
    @Shadow
    private boolean spawnEnemies;

    @Redirect(method = "tickChunks", at = @At(value = "FIELD", target = "Lnet/minecraft/server/level/ServerChunkCache;spawnEnemies:Z"))
    private boolean onetwentyone$monsterRule(ServerChunkCache cache) {
        return this.spawnEnemies && WorldRules.allows(this.level, WorldRules.SPAWN_MONSTERS);
    }
}
