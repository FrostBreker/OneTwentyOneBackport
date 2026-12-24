package fr.frostbreker.onetwentyone.mixin;

import fr.frostbreker.onetwentyone.ghast.HappyGhast;
import net.minecraft.client.renderer.ActiveRenderInfo;
import net.minecraft.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

/** The camera goes further back from a player on a happy ghast. */
@Mixin(ActiveRenderInfo.class)
public abstract class CameraMixin {
    private static final double ONETWENTYONE_GHAST_DISTANCE = 8.0D;

    @Shadow
    private Entity entity;

    @ModifyArg(method = "setup", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/ActiveRenderInfo;getMaxZoom(D)D"))
    private double onetwentyone$seeTheGhast(double distance) {
        return this.entity.getVehicle() instanceof HappyGhast ? Math.max(distance, ONETWENTYONE_GHAST_DISTANCE) : distance;
    }
}
