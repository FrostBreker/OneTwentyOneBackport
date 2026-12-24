package fr.frostbreker.onetwentyone.mixin;

import fr.frostbreker.onetwentyone.init.ModSounds;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.decoration.LeashFenceKnotEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(LeashFenceKnotEntity.class)
public abstract class LeashFenceKnotEntityMixin {
    @ModifyArg(method = "dropItem", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/decoration/LeashFenceKnotEntity;playSound(Lnet/minecraft/sounds/SoundEvent;FF)V"))
    private SoundEvent onetwentyone$untied(SoundEvent sound) {
        return ModSounds.LEAD_UNTIED.get();
    }

    @ModifyArg(method = "playPlacementSound", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/decoration/LeashFenceKnotEntity;playSound(Lnet/minecraft/sounds/SoundEvent;FF)V"))
    private SoundEvent onetwentyone$tied(SoundEvent sound) {
        return ModSounds.LEAD_TIED.get();
    }
}
