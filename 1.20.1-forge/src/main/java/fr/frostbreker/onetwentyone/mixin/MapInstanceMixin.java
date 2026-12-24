package fr.frostbreker.onetwentyone.mixin;

import fr.frostbreker.onetwentyone.map.ExplorerMaps;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.level.saveddata.maps.MapDecoration;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.Redirect;

/** Draws the marks of the new explorer maps from textures of their own. */
@Mixin(targets = "net.minecraft.client.gui.MapRenderer$MapInstance")
public abstract class MapInstanceMixin {
    @Unique
    private ExplorerMaps onetwentyone$map;

    /** The turn that marks it must not be seen. */
    @Redirect(method = "draw", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/saveddata/maps/MapDecoration;getRot()B"))
    private byte onetwentyone$straighten(MapDecoration mark) {
        return ExplorerMaps.byMark(mark) != null ? 8 : mark.getRot();
    }

    @Redirect(method = "draw", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/saveddata/maps/MapDecoration;getImage()B"))
    private byte onetwentyone$pickImage(MapDecoration mark) {
        this.onetwentyone$map = ExplorerMaps.byMark(mark);
        return this.onetwentyone$map != null ? 0 : mark.getImage();
    }

    @ModifyArg(method = "draw", at = @At(value = "INVOKE", ordinal = 1,
            target = "Lnet/minecraft/client/renderer/MultiBufferSource;getBuffer(Lnet/minecraft/client/renderer/RenderType;)Lcom/mojang/blaze3d/vertex/VertexConsumer;"))
    private RenderType onetwentyone$pickTexture(RenderType vanilla) {
        return this.onetwentyone$map != null ? RenderType.text(this.onetwentyone$map.texture()) : vanilla;
    }
}
