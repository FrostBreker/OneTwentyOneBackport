package fr.frostbreker.onetwentyone.mixin;

import fr.frostbreker.onetwentyone.garden.PaleGarden;
import fr.frostbreker.onetwentyone.worldgen.BuiltInRegistriesGuard;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.OverworldBiomeBuilder;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** The pale garden takes the place of the dark forest on the high, inland and humid land, as in 1.21.4. */
@Mixin(OverworldBiomeBuilder.class)
public abstract class OverworldBiomeBuilderMixin {
    @Shadow
    @Final
    private ResourceKey<Biome>[][] PLATEAU_BIOMES;

    @Inject(method = "<init>", at = @At("RETURN"))
    private void onetwentyone$addPaleGarden(CallbackInfo ci) {
        if (!BuiltInRegistriesGuard.isActive()) {
            this.PLATEAU_BIOMES[2][4] = PaleGarden.BIOME;
        }
    }
}
