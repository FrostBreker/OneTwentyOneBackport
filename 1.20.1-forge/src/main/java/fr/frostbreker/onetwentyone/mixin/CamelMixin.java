package fr.frostbreker.onetwentyone.mixin;

import fr.frostbreker.onetwentyone.init.ModSounds;
import fr.frostbreker.onetwentyone.mounts.CamelHusk;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.animal.camel.Camel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** The camel husk has its own sound when it can dash again. */
@Mixin(Camel.class)
public abstract class CamelMixin {
    @Redirect(method = "tick", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/level/Level;playSound(Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/core/BlockPos;Lnet/minecraft/sounds/SoundEvent;Lnet/minecraft/sounds/SoundSource;FF)V"))
    private void onetwentyone$dashReady(Level level, Player except, BlockPos pos, SoundEvent sound, SoundSource source, float volume, float pitch) {
        level.playSound(except, pos, (Object) this instanceof CamelHusk ? ModSounds.CAMEL_HUSK_DASH_READY.get() : sound, source, volume, pitch);
    }
}
