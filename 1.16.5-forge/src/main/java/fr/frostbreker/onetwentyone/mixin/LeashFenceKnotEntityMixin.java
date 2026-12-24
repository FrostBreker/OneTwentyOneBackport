package fr.frostbreker.onetwentyone.mixin;

import fr.frostbreker.onetwentyone.init.ModSounds;
import net.minecraft.entity.item.LeashKnotEntity;
import net.minecraft.util.SoundEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(LeashKnotEntity.class)
public abstract class LeashFenceKnotEntityMixin {
    @ModifyArg(method = "dropItem", at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/item/LeashKnotEntity;playSound(Lnet/minecraft/util/SoundEvent;FF)V"))
    private SoundEvent onetwentyone$untied(SoundEvent sound) {
        return ModSounds.LEAD_UNTIED.get();
    }

    @ModifyArg(method = "playPlacementSound", at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/item/LeashKnotEntity;playSound(Lnet/minecraft/util/SoundEvent;FF)V"))
    private SoundEvent onetwentyone$tied(SoundEvent sound) {
        return ModSounds.LEAD_TIED.get();
    }
}
