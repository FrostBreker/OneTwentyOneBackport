package fr.frostbreker.onetwentyone.client.renderer;

import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.RenderState;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.client.renderer.vertex.VertexFormat;
import net.minecraft.entity.Entity;
import net.minecraft.util.ResourceLocation;

/** Wind: a translucent texture that slides over its model. The shader knows no light, so the colour carries it. */
public abstract class WindRenderType extends RenderType {
    private WindRenderType(String name, VertexFormat format, int mode, int size, boolean crumbling, boolean sort, Runnable setup, Runnable clear) {
        super(name, format, mode, size, crumbling, sort, setup, clear);
    }

    public static RenderType wind(ResourceLocation texture, float u) {
        return create("onetwentyone_breeze_wind", DefaultVertexFormats.NEW_ENTITY, 7, 256, false, true,
                RenderType.State.builder()
                        .setFogState(BLACK_FOG)
                        .setDiffuseLightingState(DIFFUSE_LIGHTING)
                        .setAlphaState(DEFAULT_ALPHA)
                        .setTextureState(new RenderState.TextureState(texture, false, false))
                        .setTexturingState(new RenderState.OffsetTexturingState(u, 0.0F))
                        .setTransparencyState(TRANSLUCENT_TRANSPARENCY)
                        .setCullState(NO_CULL)
                        .setLightmapState(LIGHTMAP)
                        .setOverlayState(NO_OVERLAY)
                        .createCompositeState(false));
    }

    public static float brightness(Entity entity, int packedLight) {
        int light = Math.max(LightTexture.block(packedLight), LightTexture.sky(packedLight) - entity.level.getSkyDarken());
        return entity.level.dimensionType().brightness(Math.max(0, light)) * 0.8F + 0.2F;
    }
}
