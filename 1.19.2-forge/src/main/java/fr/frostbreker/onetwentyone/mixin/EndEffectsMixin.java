package fr.frostbreker.onetwentyone.mixin;

import com.mojang.math.Vector3f;
import fr.frostbreker.onetwentyone.copper.client.EndFlash;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.DimensionSpecialEffects;
import org.spongepowered.asm.mixin.Mixin;

/** A flash lights up the land of the End. */
@Mixin(DimensionSpecialEffects.EndEffects.class)
public abstract class EndEffectsMixin extends DimensionSpecialEffects {
    protected EndEffectsMixin(float cloudLevel, boolean hasGround, SkyType skyType, boolean forceBrightLightmap, boolean constantAmbientLight) {
        super(cloudLevel, hasGround, skyType, forceBrightLightmap, constantAmbientLight);
    }

    @Override
    public void adjustLightmapColors(ClientLevel level, float partialTicks, float skyDarken, float skyLight, float blockLight, int pixelX, int pixelY, Vector3f colors) {
        EndFlash.brighten(partialTicks, colors);
    }
}
