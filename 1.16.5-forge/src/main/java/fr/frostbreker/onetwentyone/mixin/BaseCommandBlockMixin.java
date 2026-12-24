package fr.frostbreker.onetwentyone.mixin;

import fr.frostbreker.onetwentyone.rule.WorldRules;
import net.minecraft.server.MinecraftServer;
import net.minecraft.tileentity.CommandBlockLogic;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(CommandBlockLogic.class)
public abstract class BaseCommandBlockMixin {
    @Redirect(method = "performCommand", at = @At(value = "INVOKE", target = "Lnet/minecraft/server/MinecraftServer;isCommandBlockEnabled()Z"))
    private boolean onetwentyone$commandBlockRule(MinecraftServer server, World level) {
        return server.isCommandBlockEnabled() && WorldRules.allows(level, WorldRules.COMMAND_BLOCKS);
    }
}
