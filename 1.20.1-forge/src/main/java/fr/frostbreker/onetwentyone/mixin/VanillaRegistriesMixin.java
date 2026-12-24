package fr.frostbreker.onetwentyone.mixin;

import fr.frostbreker.onetwentyone.worldgen.BuiltInRegistriesGuard;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.registries.VanillaRegistries;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** The registries made by the code of the game know no biome of a mod: nothing may be added while they are built. */
@Mixin(VanillaRegistries.class)
public abstract class VanillaRegistriesMixin {
    @Inject(method = "createLookup", at = @At("HEAD"))
    private static void onetwentyone$enter(CallbackInfoReturnable<HolderLookup.Provider> cir) {
        BuiltInRegistriesGuard.set(true);
    }

    @Inject(method = "createLookup", at = @At("RETURN"))
    private static void onetwentyone$leave(CallbackInfoReturnable<HolderLookup.Provider> cir) {
        BuiltInRegistriesGuard.set(false);
    }
}
