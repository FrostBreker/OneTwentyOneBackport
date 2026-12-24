package fr.frostbreker.onetwentyone.mixin;

import fr.frostbreker.onetwentyone.rule.WorldRules;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.BaseCommandBlock;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(BaseCommandBlock.class)
public abstract class BaseCommandBlockMixin {
    @Redirect(method = "performCommand", at = @At(value = "INVOKE", target = "Lnet/minecraft/server/MinecraftServer;isCommandBlockEnabled()Z"))
    private boolean onetwentyone$commandBlockRule(MinecraftServer server, Level level) {
        return server.isCommandBlockEnabled() && WorldRules.allows(level, WorldRules.COMMAND_BLOCKS);
    }
}
