package fr.frostbreker.onetwentyone.mixin;

import fr.frostbreker.onetwentyone.OneTwentyOneMod;
import fr.frostbreker.onetwentyone.map.TrialMaps;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.level.saveddata.maps.MapDecoration;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.Redirect;

/** Draws the mark of the trial chambers from a texture of its own. */
@Mixin(targets = "net.minecraft.client.gui.MapRenderer$MapInstance")
public abstract class MapInstanceMixin {
    @Unique
    private static final RenderType ONETWENTYONE_MARKS = RenderType.text(OneTwentyOneMod.id("textures/map/trial_chambers.png"));

    @Unique
    private boolean onetwentyone$isTrialMark;

    /** The turn that marks it must not be seen. */
    @Redirect(method = "draw", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/saveddata/maps/MapDecoration;getRot()B"))
    private byte onetwentyone$straighten(MapDecoration mark) {
        return TrialMaps.isTrialMark(mark) ? 8 : mark.getRot();
    }

    @Redirect(method = "draw", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/saveddata/maps/MapDecoration;getImage()B"))
    private byte onetwentyone$pickImage(MapDecoration mark) {
        this.onetwentyone$isTrialMark = TrialMaps.isTrialMark(mark);
        return this.onetwentyone$isTrialMark ? 0 : mark.getImage();
    }

    @ModifyArg(method = "draw", at = @At(value = "INVOKE", ordinal = 1,
            target = "Lnet/minecraft/client/renderer/MultiBufferSource;getBuffer(Lnet/minecraft/client/renderer/RenderType;)Lcom/mojang/blaze3d/vertex/VertexConsumer;"))
    private RenderType onetwentyone$pickTexture(RenderType vanilla) {
        return this.onetwentyone$isTrialMark ? ONETWENTYONE_MARKS : vanilla;
    }
}
